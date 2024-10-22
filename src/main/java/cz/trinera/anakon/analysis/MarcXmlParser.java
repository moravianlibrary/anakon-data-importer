package cz.trinera.anakon.analysis;

import java.io.*;

public class MarcXmlParser {

    public void convertMarcTxtFileToMarcXmlFile(File inFile, File outFile) {
        try (BufferedReader reader = new BufferedReader(new FileReader(inFile));
             BufferedWriter writer = new BufferedWriter(new FileWriter(outFile))) {

            //TODO: fix
            writer.write("<collection" +
                    " xmlns=\"http://www.loc.gov/MARC21/slim\"" +
                    " xmlns:marc=\"http://www.loc.gov/MARC21/slim\"" +
                    " xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\"" +
                    " xsi:schemaLocation=\"http://www.loc.gov/MARC21/slim http://www.loc.gov/standards/marcxml/schema/MARC21slim.xsd\"" +
                    ">\n");
            String line;
            int recordCounter = 0;
            int maxRecords = 2;
            boolean inRecord = false;

            while ((line = reader.readLine()) != null && recordCounter < maxRecords) {
                line = line.trim();
                if (line.startsWith("LDR")) {
                    if (inRecord) { //finish record
                        recordCounter++;
                        if (recordCounter < maxRecords) {
                            writer.write("  </record>\n");
                        }
                    }
                    //start new record
                    if (recordCounter < maxRecords) {
                        writer.write("  <record>\n");
                        inRecord = true;
                    }
                }

                if (inRecord && recordCounter < maxRecords) {
                    if (line.startsWith("LDR")) {
                        writer.write("    <leader>" + extracSimpleLineValue(line.substring("LDR   ".length())) + "</leader>\n");
                    } else if (line.matches("00\\d{1}\\s{3}.*")) {//controlfields, for example '001   ')
                        String tag = line.substring(0, 3).trim();
                        writer.write("    <controlfield tag=\"" + tag + "\">");
                        writer.write(extracSimpleLineValue(line.substring(6)) + "</controlfield>\n");
                    }
                }


                // Extract and format each field
               /* if (inRecord) {
                    if (line.startsWith("LDR")) {
                        writer.write("    <leader>" + extractLineValue(line.substring("LDR   ".length())) + "</leader>\n");
                    else if (line.matches("00[A-Z0-9]{1}\\\\s{3}.*")) {//controlfields, for example '001   '

                    } *//*else if (line.matches("\\d{3}.*")) {
                        String tag = line.substring(0, 3).trim();
                        String data = line.substring(5)
                                .replace("$$", "<subfield code=\"")
                                .replace("$$", "</subfield><subfield code=\"")
                                .replace("$$", "\">") + "</subfield>";
                        writer.write("    <datafield tag=\"" + tag + "\">\n      " + data + "\n    </datafield>\n");
                    }*//*
                    //value like '910   L', or 'OAI   L', i.e. three letters or numbers followed by 3 spaces and a letter L
                    else if (line.matches("[a-zA-Z0-9]{3}\\\\s{3}.*")) {// '996   ' or 'OAI   '
                        //do nothing
                    } else {
                        throw new RuntimeException("Invalid line: " + line);
                    }

                }*/
            }

            if (inRecord) {
                recordCounter++;
                writer.write("  </record>\n");
            }

            writer.write("</collection>");

            System.out.println("Records processed: " + recordCounter);
        } catch (
                IOException e) {
            e.printStackTrace();
        }
    }

    private String extracSimpleLineValue(String substring) {
        if (!substring.startsWith("L")) {
            throw new RuntimeException("Invalid line value: " + substring);
        }
        if (substring.length() < 2) {
            return "";
        } else {
            return substring.substring(2);
        }
    }

}
