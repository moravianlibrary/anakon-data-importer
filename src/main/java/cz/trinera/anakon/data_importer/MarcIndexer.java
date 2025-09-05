package cz.trinera.anakon.data_importer;

import cz.trinera.anakon.data_importer.es.ElasticHelper;
import cz.trinera.anakon.data_importer.marc21.Marc21BinaryFormatFileHandler;
import org.json.JSONArray;
import org.json.JSONObject;
import org.marc4j.marc.Record;

import java.io.File;
import java.io.IOException;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

public class MarcIndexer {

    private static final DateTimeFormatter datetimeIsoFormatter = DateTimeFormatter.ISO_INSTANT;
    static final int MAX_RECORDS_PER_FILE = Integer.MAX_VALUE;
    static final int PRINT_EVERY = 10000;
    static final boolean PROCESS_RECORDS_FOR_INDEXING = true;
    static final boolean INDEX_RECORDS = true;
    static final int JUMP_OVER_FIRST_N_RECORDS = 0;//set to 0 in production

    private Long start;

    private final ElasticHelper es;

    public MarcIndexer(ElasticHelper es) {
        this.es = es;
    }

    public void processM21bFile(File file, String libraryId, String alephBase) {
        System.out.println("Processing M21b file: " + file.getName() + ", library: " + libraryId + ", base: " + alephBase);

        Marc21BinaryFormatFileHandler parser = new Marc21BinaryFormatFileHandler();
        try {
            //System.out.println("Records in file: " + parser.countRecords(filename));
            int maxRecords = MAX_RECORDS_PER_FILE;
            List<Record> records = parser.parseFileAndReturnAtMostXRecords(file, maxRecords);
            int counter = 0;
            System.out.println("Records in total: " + records.size());
            for (org.marc4j.marc.Record record : records) {
                if (!PROCESS_RECORDS_FOR_INDEXING) {
                    System.out.println("PROCESING RECORDS FOR INDEXING DISABLED: ignoring record #" + counter);
                    System.out.println(record.toString());
                } else if (counter < JUMP_OVER_FIRST_N_RECORDS) {
                    //System.out.println("Skipping record #" + counter);
                } else {
                    indexRecord(record, libraryId, alephBase, file.getName());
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

    private void printElapsedTime() {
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

    private void indexRecord(Record record, String libraryId, String alephBase, String srcFileName) {
        if (start == null) {
            start = System.currentTimeMillis();
        }
        //System.out.println(record.toString());
        JSONObject indexDoc = new JSONObject();
        //library id (MZK, NKP, KFBZ, ...)
        indexDoc.put("library", libraryId);
        //ALEPH base (MZK01, MZK03, MZK04)
        indexDoc.put("base", alephBase);
        //import input file
        indexDoc.put("_import_src_file", srcFileName);
        //import timestamp
        indexDoc.put("_import_timestamp", ZonedDateTime.now().format(datetimeIsoFormatter));
        //leader
        String leader = record.getLeader().marshal();
        indexDoc.put("leader", leader);
        String id = null; //unique id for each record
        //control fields
        AtomicReference<String> controlField001 = new AtomicReference<>();
        record.getControlFields().forEach(controlField -> {
            FieldUtils.ShortenedField shortened = shorten(controlField.getData());
            if (shortened != null) {
                indexDoc.put("cf_" + controlField.getTag(), shortened.getShortened());
                if (shortened.wasShortened()) {
                    indexDoc.put("cf_" + controlField.getTag() + "_full", shortened.getOriginal());
                }
            }
            if ("001".equals(controlField.getTag())) {
                controlField001.set(controlField.getData());
            }
        });
        if (controlField001.get() != null) { //mzk:MZK01:000000117
            id = libraryId + ":" + alephBase + ":" + controlField001.get();
            //System.out.println("Indexing record id: " + id);
            indexDoc.put("id", id);
        } else {
            System.err.println("Record without control field 001, cannot create unique id");
        }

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
                FieldUtils.ShortenedField shortened = shorten(subfieldData);
                if (shortened != null) {
                    dfValue.put("" + subfieldCode, shortened.getShortened());
                    if (shortened.wasShortened()) {
                        dfValue.put("" + subfieldCode + "_full", shortened.getOriginal());
                    }
                }
            });
            char indicator1 = dataField.getIndicator1();
            if (indicator1 != ' ') {
                dfValue.put("ind_1", "_" + indicator1);
            }
            char indicator2 = dataField.getIndicator2();
            if (indicator2 != ' ') {
                dfValue.put("ind_2", "_" + indicator2);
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
            if (INDEX_RECORDS) {
                es.indexDoc(indexDoc);
            }
        } catch (IOException e) {
            if (indexDoc != null) {
                System.out.println("Error indexing record:");
                System.out.println(indexDoc.toString(2));
            }
            //} catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }

    private static FieldUtils.ShortenedField shorten(String data) {
        return FieldUtils.shortenFieldOver256(data);
    }
}
