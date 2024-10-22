package cz.trinera.anakon.analysis;

import cz.trinera.anakon.FileUtils;
import cz.trinera.anakon.es.ElasticHelper;
import org.json.JSONArray;
import org.json.JSONObject;
import org.marc4j.marc.Record;

import java.io.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

public class Main {

    private static final Logger logger = Logger.getLogger(Main.class.getName());

    static final String M21B_INPUT_FILE_DIR = "/Users/martin/TrineraProjects/Anakon/data/input-data/binary/";
    static final String M21T_INPUT_FILE_DIR = "/Users/martin/TrineraProjects/Anakon/data/input-data/text/";

    static final int MAX_RECORDS_PER_FILE = 10000;
    static final int PRINT_EVERY = 10000;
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
            //processM21bFile(es, "mzk04.m21", "mzk", "MZK04"); //   74 550 záznamů
            //processM21bFile(es, "mzk03.m21", "mzk", "MZK03"); //  212 138 záznamů
            //processM21bFile(es, "mzk01.m21", "mzk", "MZK01"); //1 664 486 záznamů (782 neplatných)
            //countM21bRecords("mzk01.m21");

            //countM21tRecords("kand.txt");
            //processM21tFile(es, "kand.txt", "kand", "KAND01"); // 29 457 záznamů (345 chybných)
            processM21tFile(es, "slavoj.txt", "slavoj"); // 51 736 záznamů (670 chybných)

            //TODO: format, kde je kazdy zaznam prefixovany ID
            /*
            processM21tFile(es, "celitebib.txt", "celitebib"); // ? záznamů (? chybných)
            processM21tFile(es, "cvgz.txt", "cvgz"); // ? záznamů (? chybných)
            processM21tFile(es, "knep.txt", "knep"); // ? záznamů (? chybných)
            processM21tFile(es, "mkboskovic.txt", "mkboskovic"); // ? záznamů (? chybných)
            processM21tFile(es, "mkcaslav.txt", "mkcaslav"); // ? záznamů (? chybných)
            processM21tFile(es, "mkcheb.txt", "mkcheb"); // ? záznamů (? chybných)
            processM21tFile(es, "mkjar.txt", "mkjar"); // ? záznamů (? chybných)
            processM21tFile(es, "mkkolin.txt", "mkkolin"); // ? záznamů (? chybných)
            processM21tFile(es, "mkmil.txt", "mkmil"); // ? záznamů (? chybných)
            processM21tFile(es, "mkmilovice.txt", "mkmilovice"); // ? záznamů (? chybných)
            processM21tFile(es, "mkml.txt", "mkml"); // ? záznamů (? chybných)
            processM21tFile(es, "mkmost.txt", "mkmost"); // ? záznamů (? chybných)
            processM21tFile(es, "mkmt.txt", "mkmt"); // ? záznamů (? chybných)
            processM21tFile(es, "mktrebic.txt", "mktrebic"); // ? záznamů (? chybných)
            processM21tFile(es, "mkvalmez.txt", "mkvalmez"); // ? záznamů (? chybných)
            processM21tFile(es, "mkzn.txt", "mkzn"); // ? záznamů (? chybných)
            processM21tFile(es, "stt.txt", "stt"); // ? záznamů (? chybných)
            */

            //TODO: namichane zaznamy (s prefixem, bez)
            //processM21tFile(es, "mkturnov.txt", "mkturnov"); // ? záznamů (? chybných)

            //TODO: co s tim, neco binarniho
            //svkpk.txt
            //vse.txt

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

    private static void countM21bRecords(String fileInDirName) throws FileNotFoundException {
        String filename = M21B_INPUT_FILE_DIR + fileInDirName;
        logger.info("Counting Marc21 records from binary file " + filename);
        Marc4jParser parser = new Marc4jParser();
        parser.countRecords(filename);
    }

    private static void countM21tRecords(String fileInDirName) throws FileNotFoundException {
        String filename = M21T_INPUT_FILE_DIR + fileInDirName;
        logger.info("Counting Marc21 records from text file " + filename);

        //read file line by line
        int recordCounter = 0;
        BufferedReader reader;

        try {
            reader = new BufferedReader(new FileReader(filename));
            String line = reader.readLine();
            while (line != null) {
                if (line.trim().startsWith("LDR")) {
                    recordCounter++;
                }
                line = reader.readLine();
                if (recordCounter % 1000 == 0) {
                    System.out.println("Processed " + recordCounter + " records");
                }
            }
            reader.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        System.out.println("Processed " + recordCounter + " records in total");
    }

    private static void processM21bFile(ElasticHelper es, String fileInDirName, String libraryId, String alephBase) throws IOException {
        System.out.println();
        String filename = M21B_INPUT_FILE_DIR + fileInDirName;
        System.out.println("Processing Marc21 records from binary file " + filename);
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

    private static void processM21tFile(ElasticHelper es, String fileInDirName, String libraryId) {
        String defaultAlephBase = libraryId.toUpperCase() + "01";
        processM21tFile(es, fileInDirName, libraryId, defaultAlephBase);
    }

    private static void processM21tFile(ElasticHelper es, String fileInDirName, String libraryId, String alephBase) {
        String txtFileName = M21T_INPUT_FILE_DIR + fileInDirName;
        logger.info("Processing Marc21 records from text file " + txtFileName);

        MarcTxtToMarcXmlConvertor convertor = new MarcTxtToMarcXmlConvertor();
        File txtFile = new File(txtFileName);
        File xmlFile = new File(txtFileName + ".xml");
        if (xmlFile.exists()) {
            xmlFile.delete();
        }
        if (!xmlFile.exists()) {
            convertor.convert(txtFile, xmlFile);
        }
        MarcXmlParser parser = new MarcXmlParser();
        try {
            int maxRecords = MAX_RECORDS_PER_FILE;
            List<org.marc4j.marc.Record> records = parser.parseFile(xmlFile, maxRecords);
            int counter = 0;
            logger.info("Records in total: " + records.size());
            for (org.marc4j.marc.Record record : records) {
                if (!INDEX_RECORDS) {
                    logger.info("INDEXING DISABLED: ignoring record #" + counter);
                } else if (counter < JUMP_OVER_FIRST_N_RECORDS) {
                    //System.out.println("Skipping record #" + counter);
                } else {
                    indexRecord(es, record, libraryId, alephBase);
                }
                counter++;
                if (counter % PRINT_EVERY == 0) {
                    logger.info("Processed " + counter + " records");
                    printElapsedTime();
                }
            }
            logger.info("Processed " + counter + " records");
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
        logger.info("Duration: " + formatted);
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