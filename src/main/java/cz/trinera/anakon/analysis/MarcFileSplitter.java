package cz.trinera.anakon.analysis;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class MarcFileSplitter {

    public void splitLargeMarcxmlFile(File inputFile, File outputDir, int maxRecordsPerFile) throws IOException {
        MarcXmlFormatParser parser = new MarcXmlFormatParser();
        splitLargeMarcFile(parser, inputFile, outputDir, maxRecordsPerFile);
    }

    public void splitLargeMarcBinaryFile(File inputFile, File outputDir, int maxRecordsPerFile) throws IOException {
        MarcBinaryFormatParser parser = new MarcBinaryFormatParser();
        splitLargeMarcFile(parser, inputFile, outputDir, maxRecordsPerFile);
    }

    private void splitLargeMarcFile(Marc21Parser parser, File inputFile, File outputDir, int maxRecordsPerFile) throws IOException {

        int startPosition = 0;
        int fileCounter = 1;
        boolean hasMoreRecords = true;

        while (hasMoreRecords) {
            // Parse a block of records
            List<org.marc4j.marc.Record> records = parser.parseFileAndReturnBlockOfRecords(inputFile, startPosition, startPosition + maxRecordsPerFile);

            if (records.isEmpty()) {
                hasMoreRecords = false; // No more records to process
                break;
            }

            // Write the records to an output file
            File outputFile = new File(outputDir, inputFile.getName() + "_" + fileCounter + ".m21");
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(outputFile))) {
                for (org.marc4j.marc.Record record : records) {
                    writer.write(record.toString()); // Adjust this if you need MARC XML or a specific format
                    writer.newLine();
                }
            }

            System.out.println("Created file: " + outputFile.getAbsolutePath() + " with " + records.size() + " records.");

            // Move to the next block
            startPosition += maxRecordsPerFile;
            fileCounter++;
        }

        System.out.println("Splitting complete. Total files created: " + (fileCounter - 1));
    }
}
