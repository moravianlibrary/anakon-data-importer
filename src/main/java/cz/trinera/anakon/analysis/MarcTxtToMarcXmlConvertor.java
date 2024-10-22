package cz.trinera.anakon.analysis;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;
import java.util.zip.DataFormatException;

public class MarcTxtToMarcXmlConvertor {

    private static final Logger logger = Logger.getLogger(MarcTxtToMarcXmlConvertor.class.getName());

    private static final Integer MAX_RECORDS_TO_PROCESS = null;
    private static final Integer PRINT_PROGRESS_EVERY = 100;

    public void convert(File inFile, File outFile) {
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
            int recordsOkCount = 0;
            int recordsErrorCount = 0;
            StringBuilder recordBuilder = null;

            while ((line = reader.readLine()) != null && shouldContinue(recordsOkCount, recordsErrorCount)) {
                line = line.trim();
                if (line.startsWith("LDR")) {
                    //finish previous record
                    if (recordBuilder != null) {
                        recordBuilder.append(" </record>\n");
                        writer.write(recordBuilder.toString());
                        recordBuilder = null;
                        recordsOkCount++;
                    }
                    //start new record
                    if (shouldContinue(recordsOkCount, recordsErrorCount)) {
                        recordBuilder = new StringBuilder();
                        recordBuilder.append("  <record>\n");
                    }
                    if ((recordsOkCount + recordsErrorCount) % PRINT_PROGRESS_EVERY == 0) {
                        logger.info("Records processed: " + (recordsOkCount + recordsErrorCount) + ", parsed: " + recordsOkCount + ", errors: " + recordsErrorCount);
                    }
                }
                try {
                    if (!line.isEmpty() && shouldContinue(recordsOkCount, recordsErrorCount) && recordBuilder != null) {
                        if (line.startsWith("LDR")) {
                            recordBuilder.append("    <leader>" + extractLeaderFromLine(line.substring("LDR   ".length())) + "</leader>\n");
                        } else if (line.matches("00\\d{1}\\s{3}.*")) {//controlfields, for example '001   ')
                            String tag = line.substring(0, 3).trim();
                            recordBuilder.append("    <controlfield tag=\"" + tag + "\">");
                            recordBuilder.append(extractControlfieldFromLine(line.substring(6)) + "</controlfield>\n");
                        } else {
                            DataField dataField = extractDatafield(line);
                            recordBuilder.append("    <datafield tag=\"" + dataField.tag + "\" ind1=\"" + dataField.ind1 + "\" ind2=\"" + dataField.ind2 + "\">\n");
                            for (SubField subField : dataField.subfields) {
                                recordBuilder.append("      <subfield code=\"" + subField.code + "\">" + subField.value + "</subfield>\n");
                            }
                            recordBuilder.append("    </datafield>\n");
                        }
                    }
                } catch (DataFormatException e) {
                    logger.warning("Error processing line: " + line + " - " + e.getMessage());
                    recordBuilder = null;
                    recordsErrorCount++;
                }
            }
            //finish previous record
            if (recordBuilder != null) {
                recordBuilder.append(" </record>\n");
                writer.write(recordBuilder.toString());
                recordBuilder = null;
                recordsOkCount++;
            }

            writer.write("</collection>");
            logger.info("Records processed: " + (recordsOkCount + recordsErrorCount) + ", parsed: " + recordsOkCount + ", errors: " + recordsErrorCount);
        } catch (
                IOException e) {
            e.printStackTrace();
        }
    }

    private boolean shouldContinue(int recordsOkCount, int recordsErrorCount) {
        int recordsFinishedCount = recordsOkCount + recordsErrorCount;
        return MAX_RECORDS_TO_PROCESS == null || recordsFinishedCount < MAX_RECORDS_TO_PROCESS;
    }

    private String extractControlfieldFromLine(String value) throws DataFormatException {
        if (!value.startsWith("L")) {
            throw new DataFormatException("Invalid line value: " + value);
        }
        if (value.length() < 2) {
            return "";
        } else {
            return santizeStringForXml(value.substring(2));
        }
    }

    private String extractLeaderFromLine(String value) throws DataFormatException {
        if (!value.startsWith("L")) {
            throw new DataFormatException("Invalid line value: " + value);
        }
        String leader = value.substring(2); //remove 'L '
        if (leader.length() != 24) {
            throw new DataFormatException("Invalid leader length: " + value);
        }
        return leader;
    }

    private DataField extractDatafield(String value) throws DataFormatException {
        if (value.length() < 5) {
            throw new DataFormatException("Invalid datafield (too short): " + value);
        }
        DataField dataField = new DataField();
        dataField.tag = value.substring(0, 3).trim();
        dataField.ind1 = value.charAt(3);
        dataField.ind2 = value.charAt(4);
        String dataRaw = value.substring(5);
        if (!dataRaw.startsWith(" L ")) {
            throw new DataFormatException("Invalid datafield: " + value);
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
                subField.value = santizeStringForXml(part.substring(1));
                results.add(subField);
            }
        }
        return results;
    }

    private String santizeStringForXml(String string) {
        return string.replaceAll("&", "&amp;")
                .replaceAll("<", "&lt;")
                .replaceAll(">", "&gt;")
                .replaceAll("\"", "&quot;")
                .replaceAll("'", "&apos;");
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
