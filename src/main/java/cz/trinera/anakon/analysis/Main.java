package cz.trinera.anakon.analysis;

import cz.trinera.anakon.es.ElasticHelper;
import org.json.JSONObject;
import org.marc4j.marc.Record;

import java.io.File;
import java.io.IOException;
import java.util.List;

public class Main {
    public static void main(String[] args) throws IOException {
        ElasticHelper es = null;
        try {
            File configFile = new File("/Users/martin/IdeaProjects/anakon-analysis/src/main/resources/config-dev.properties");
            es = new ElasticHelper(configFile);
            boolean clearIndex = true;
            if (clearIndex) {
                es.clearIndex();
            }
            processFile(es, "mzk01.m21", "MZK01");
            processFile(es, "mzk03.m21", "MZK03");
            processFile(es, "mzk04.m21", "MZK04");
        } finally {
            if (es != null) {
                es.close();
            }
        }
    }

    private static void processFile(ElasticHelper es, String fileInDirName, String base) throws IOException {
        System.out.println();
        String filename = "/Users/martin/projects-test-data/anakon/" + fileInDirName;
        System.out.println("Analysing Marc21 record from file " + filename);
        //Marc21Parser parser = new Marc21Parser();
        //Marc21ParserBak parser = new Marc21ParserBak();
        Marc4jParser parser = new Marc4jParser();
        try {
            int maxRecords = 10;
            List<org.marc4j.marc.Record> records = parser.parseFile(filename, maxRecords);
            int counter = 0;
            System.out.println("Records in total: " + records.size());
            for (org.marc4j.marc.Record record : records) {
                indexRecord(es, record, base);
                counter++;
                if (counter % 100 == 0) {
                    System.out.println("Processed " + counter + " records");
                }
            }
            System.out.println("Processed " + counter + " records");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void indexRecord(ElasticHelper es, Record record, String base) {
        //System.out.println(record.toString());
        JSONObject indexDoc = new JSONObject();
        //base (MZK01, MZK03, MZK04)
        indexDoc.put("base", base);
        //leader
        String leader = record.getLeader().marshal();
        indexDoc.put("leader", leader);
        //control fields
        record.getControlFields().forEach(controlField -> {
            indexDoc.put("cf_" + controlField.getTag(), controlField.getData());
        });
        //data fields
        record.getDataFields().forEach(dataField -> {
            //System.out.println(dataField.toString());
            String tag = dataField.getTag();
            JSONObject df = new JSONObject();
            indexDoc.put("df_" + tag, df);
            dataField.getSubfields().forEach(subfield -> {
                char subfieldCode = subfield.getCode();
                String subfieldData = subfield.getData();
                df.put("" + subfieldCode, subfieldData);
            });
        });

        try {
            es.indexDoc(indexDoc);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}