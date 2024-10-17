package cz.trinera.anakon.analysis;

import cz.trinera.anakon.FileUtils;
import cz.trinera.anakon.es.ElasticHelper;
import org.json.JSONArray;
import org.json.JSONObject;
import org.marc4j.marc.Record;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Main {

    static final String FILE_DIR = "/Users/martin/projects-test-data/anakon/";
    static final int MAX_RECORDS_PER_FILE = 5;
    static final int PRINT_EVERY = 1000;
    static final boolean CLEAR_INDEX = false;
    static final boolean INDEX_RECORDS = true;
    static final int JUMP_OVER_FIRST_N_RECORDS = 0;//set to 0 in production

    private static long start = System.currentTimeMillis();

    public static void main(String[] args) throws IOException {
        ElasticHelper es = null;
        try {
            File configFile = new File("/Users/martin/IdeaProjects/anakon-analysis/src/main/resources/config-dev.properties");
            //File configFile = new File("/Users/martin/IdeaProjects/anakon-analysis/src/main/resources/config-prod.properties");
            es = new ElasticHelper(configFile);
            if (CLEAR_INDEX) {
                es.clearIndex();
            }
            processFile(es, "mzk04.m21", "MZK", "MZK04"); //   74 550 záznamů
            //processFile(es, "mzk03.m21", "MZK", "MZK03"); //  212 138 záznamů
            //processFile(es, "mzk01.m21", "MZK", "MZK01"); //1 664 486 záznamů (782 neplatných)
            //countRecords("mzk01.m21");

            File schemaIn = new File("/Users/martin/IdeaProjects/anakon-analysis/src/main/resources/schema/anakon_test_schema.json");
            File schemaOut = new File("/Users/martin/IdeaProjects/anakon-analysis/src/main/resources/schema/anakon_test_schema_enhanced.json");
            //buildNewSchema(schemaIn, schemaOut);
            //initIndex(es, schemaOut);
        } finally {
            if (es != null) {
                es.close();
            }
        }
    }

    private static void buildNewSchema(File schemaIn, File schemaOut) {
        //load JSON file from schemaIn
        JSONObject jsonObject = FileUtils.readJsonFromFile(schemaIn);
        //update JSON
        JSONObject properties = jsonObject.getJSONObject("mappings").getJSONObject("properties");
        properties.keySet().forEach(key -> {
            JSONObject field = properties.getJSONObject(key);
            //1. set datafields to nested
            if (key.startsWith("df_")) {
                field.put("type", "nested");
            }
        });
        //write JSON to schemaOut
        FileUtils.writeJsonToFile(jsonObject, schemaOut);
    }

    private static void initIndex(ElasticHelper es, File schemaFile) throws IOException {
        try {
            es.deleteIndex();
        } catch (IOException e) {
            System.out.println("Index not found, skipping deletion");
        }
        JSONObject schema = FileUtils.readJsonFromFile(schemaFile);
        JSONObject settings = new JSONObject();
        settings.put("index.mapping.nested_fields.limit", 200);
        schema.put("settings", settings);
        es.initIndex(schema);
    }

    private static void countRecords(String fileInDirName) throws FileNotFoundException {
        String filename = FILE_DIR + fileInDirName;
        System.out.println("Counting Marc21 records from file " + filename);
        Marc4jParser parser = new Marc4jParser();
        parser.countRecords(filename);
    }

    private static void processFile(ElasticHelper es, String fileInDirName, String libraryId, String alephBase) throws IOException {
        System.out.println();
        String filename = FILE_DIR + fileInDirName;
        System.out.println("Processing Marc21 records from file " + filename);
        //Marc21Parser parser = new Marc21Parser();
        //Marc21ParserBak parser = new Marc21ParserBak();
        Marc4jParser parser = new Marc4jParser();
        try {
            //System.out.println("Records in file: " + parser.countRecords(filename));
            int maxRecords = MAX_RECORDS_PER_FILE;
            List<org.marc4j.marc.Record> records = parser.parseFile(filename, maxRecords);
            int counter = 0;
            System.out.println("Records in total: " + records.size());
            for (org.marc4j.marc.Record record : records) {
                if (!INDEX_RECORDS) {
                    System.out.println("INDEXING DISABLED: ignoring record #" + counter);
                } else if (counter < JUMP_OVER_FIRST_N_RECORDS) {
                    //System.out.println("Skipping record #" + counter);
                } else {
                    indexRecord(es, record, libraryId, alephBase);
                }
                counter++;
                if (counter % PRINT_EVERY == 0) {
                    System.out.println("Processed " + counter + " records");
                    printElapsedTime();
                }
            }
            System.out.println("Processed " + counter + " records");
            printElapsedTime();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void printElapsedTime() {
        long finish = System.currentTimeMillis();
        long timeElapsed = finish - start;

        // Calculate the hours, minutes, and seconds
        long hours = timeElapsed / (1000 * 60 * 60);
        long minutes = (timeElapsed / (1000 * 60)) % 60;
        long seconds = (timeElapsed / 1000) % 60;

        // Format the output as "HH:mm:ss"
        String formatted = String.format("%02d:%02d:%02d", hours, minutes, seconds);
        System.out.println("Duration: " + formatted);
    }

    private static void indexRecord(ElasticHelper es, Record record, String libraryId, String alephBase) {
        //System.out.println(record.toString());
        JSONObject indexDoc = new JSONObject();
        //library id (MZK, NKP, KFBZ, ...)
        indexDoc.put("library", libraryId);
        //ALEPH base (MZK01, MZK03, MZK04)
        indexDoc.put("base", alephBase);
        //leader
        String leader = record.getLeader().marshal();
        indexDoc.put("leader", leader);
        //control fields
        record.getControlFields().forEach(controlField -> {
            indexDoc.put("cf_" + controlField.getTag(), normalize(controlField.getData()));
        });
        //data fields
        Map<String, JSONArray> dataFieldsByTag = new HashMap<>();
        record.getDataFields().forEach(dataField -> {
            String tag = dataField.getTag();
            JSONArray dfValues = dataFieldsByTag.get(tag);
            if (dfValues == null) {
                dfValues = new JSONArray();
                dataFieldsByTag.put(tag, dfValues);
            }
            JSONObject dfValue = new JSONObject();
            dataField.getSubfields().forEach(subfield -> {
                char subfieldCode = subfield.getCode();
                if (!Character.isAlphabetic(subfieldCode) && !Character.isDigit(subfieldCode)) {
                    System.err.println("Invalid subfield code: '" + subfieldCode + "'" + " for tag " + tag + ", ignoring");
                    System.err.println("Record: " + record.toString());
                    return;
                }
                String subfieldData = subfield.getData();
                dfValue.put("" + subfieldCode, normalize(subfieldData));
            });
            char indicator1 = dataField.getIndicator1();
            if (indicator1 != ' ') {
                dfValue.put("ind_1", "_" + normalize(indicator1));
            }
            char indicator2 = dataField.getIndicator2();
            if (indicator2 != ' ') {
                dfValue.put("ind_2", "_" + normalize(indicator2));
            }
            dfValues.put(dfValue);
        });
        dataFieldsByTag.forEach((tag, values) -> {
            indexDoc.put("df_" + tag, values);
        });
        //indicators

        try {
           /* String cf001 = indexDoc.getString("cf_001");
            if ("000000117".equals(cf001)) {
                System.out.println(indexDoc.toString(2));
            }*/
            //System.out.println(cf001);
            //System.out.println(indexDoc.toString(2));
            es.indexDoc(indexDoc);
        } catch (IOException e) {
            if (indexDoc != null) {
                System.out.println(indexDoc.toString(2));
            }
            //} catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }

    private static String normalize(String data) {
        return FieldUtils.shortenFieldOver256(data);
    }

    private static char normalize(char data) {
        return data;
    }

}