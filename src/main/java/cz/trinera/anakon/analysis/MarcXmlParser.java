package cz.trinera.anakon.analysis;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

public class MarcXmlParser {

    private static final Integer MAX_RECORDS_TO_PROCESS = null;
    private static final Integer PRINT_PROGRESS_EVERY = 100;

    Logger logger = Logger.getLogger(MarcXmlParser.class.getName());

    public void convertMarcTxtFileToMarcXmlFile(File inFile, File outFile) {
        logger.info("Converting file: " + inFile.getAbsolutePath() + " to: " + outFile.getAbsolutePath());

        try (BufferedReader reader = new BufferedReader(new FileReader(inFile));
             BufferedWriter writer = new BufferedWriter(new FileWriter(outFile))) {

            writer.write("<collection" +
                    " xmlns=\"http://www.loc.gov/MARC21/slim\"" +
                    " xmlns:marc=\"http://www.loc.gov/MARC21/slim\"" +
                    " xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\"" +
                    " xsi:schemaLocation=\"http://www.loc.gov/MARC21/slim http://www.loc.gov/standards/marcxml/schema/MARC21slim.xsd\"" +
                    ">\n");
            String line;
            int recordCounter = 0;
            boolean inRecord = false;

            while ((line = reader.readLine()) != null && shouldContinue(recordCounter)) {
                line = line.trim();
                if (line.startsWith("LDR")) { //new record
                    if (inRecord) { //finish record
                        recordCounter++;
                        if (shouldContinue(recordCounter)) {
                            writer.write("  </record>\n");
                        }
                    }
                    //start new record
                    if (shouldContinue(recordCounter)) {
                        writer.write("  <record>\n");
                        inRecord = true;
                    }
                    if (recordCounter % PRINT_PROGRESS_EVERY == 0) {
                        logger.info("Records processed: " + recordCounter);
                    }
                }

                if (!line.isEmpty() && inRecord && shouldContinue(recordCounter)) {
                    if (line.startsWith("LDR")) {
                        writer.write("    <leader>" + extracSimpleLineValue(line.substring("LDR   ".length())) + "</leader>\n");
                    } else if (line.matches("00\\d{1}\\s{3}.*")) {//controlfields, for example '001   ')
                        String tag = line.substring(0, 3).trim();
                        writer.write("    <controlfield tag=\"" + tag + "\">");
                        writer.write(extracSimpleLineValue(line.substring(6)) + "</controlfield>\n");
                    } else {
                        DataField dataField = extractDatafield(line);
                        writer.write("    <datafield tag=\"" + dataField.tag + "\" ind1=\"" + dataField.ind1 + "\" ind2=\"" + dataField.ind2 + "\">\n");
                        for (SubField subField : dataField.subfields) {
                            writer.write("      <subfield code=\"" + subField.code + "\">" + subField.value + "</subfield>\n");
                        }
                        writer.write("    </datafield>\n");
                    }
                }
            }
            if (inRecord) {//close last record
                writer.write("  </record>\n");
            }
            writer.write("</collection>");
            logger.info("Records processed: " + recordCounter);
        } catch (
                IOException e) {
            e.printStackTrace();
        }
    }

    private boolean shouldContinue(int recordCounter) {
        return MAX_RECORDS_TO_PROCESS == null || recordCounter < MAX_RECORDS_TO_PROCESS;
    }

    private String extracSimpleLineValue(String value) {
        if (!value.startsWith("L")) {
            throw new RuntimeException("Invalid line value: " + value);
        }
        if (value.length() < 2) {
            return "";
        } else {
            return value.substring(2);
        }
    }

    private DataField extractDatafield(String value) {
        DataField dataField = new DataField();
        //System.out.printf("Extracting datafield from: %s%n", value);
        dataField.tag = value.substring(0, 3).trim();
        dataField.ind1 = value.charAt(3);
        dataField.ind2 = value.charAt(4);
        String dataRaw = value.substring(5);
        if (!dataRaw.startsWith(" L ")) {
            throw new RuntimeException("Invalid datafield: " + value);
        }
        dataField.subfields = extractSubfields(dataRaw.substring(3));
        return dataField;
    }

    private List<SubField> extractSubfields(String substring) {
        List<SubField> results = new ArrayList<>();
        //process values like '$$aPraha :$$bGrada,$$c2018'
        String[] parts = substring.split("\\$\\$");
        for (String part : parts) {
            if (!part.isEmpty()) {
                SubField subField = new SubField();
                subField.code = part.charAt(0);
                subField.value = part.substring(1);
                results.add(subField);
            }
        }
        return results;
    }

    private static class DataField {
        String tag;
        char ind1;
        char ind2;
        List<SubField> subfields;
    }

    private static class SubField {
        char code;
        String value;
    }

}
