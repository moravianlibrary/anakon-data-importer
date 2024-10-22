package cz.trinera.anakon.analysis;

import java.io.*;

public class MarcXmlParser {

    public void convertMarcTxtFileToMarcXmlFile(File inFile, File outFile) {
        try (BufferedReader reader = new BufferedReader(new FileReader(inFile));
             BufferedWriter writer = new BufferedWriter(new FileWriter(outFile))) {

            //TODO: fix

            writer.write("<collection xmlns=\"http://www.loc.gov/MARC21/slim\">\n");

            String line;
            boolean inRecord = false;

            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.startsWith("LDR")) {
                    if (inRecord) {
                        writer.write("  </record>\n");
                    }
                    writer.write("  <record>\n");
                    inRecord = true;
                }

                // Extract and format each field
                if (inRecord) {
                    if (line.matches("\\d{3}.*")) {
                        String tag = line.substring(0, 3).trim();
                        String data = line.substring(5)
                                .replace("$$", "<subfield code=\"")
                                .replace("$$", "</subfield><subfield code=\"")
                                .replace("$$", "\">") + "</subfield>";
                        writer.write("    <datafield tag=\"" + tag + "\">\n      " + data + "\n    </datafield>\n");
                    }
                }
            }

            if (inRecord) {
                writer.write("  </record>\n");
            }

            writer.write("</collection>");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
