package cz.trinera.anakon.data_importer.marc21;

import org.marc4j.MarcException;
import org.marc4j.MarcReader;
import org.marc4j.MarcStreamReader;
import org.marc4j.MarcStreamWriter;
import org.marc4j.marc.Record;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

public class Marc21BinaryFormatFileHandler implements Marc21FileHandler {

    private static final Logger logger = Logger.getLogger(Marc21BinaryFormatFileHandler.class.getName());

    @Override
    public int countRecords(File file) throws FileNotFoundException {
        System.out.println("Counting records in file " + file.getName());
        InputStream input = new FileInputStream(file);
        MarcReader reader = new MarcStreamReader(input);
        int invalidRecordCounter = 0;
        int recordCounter = 0;
        while (reader.hasNext()) {
            try {
                reader.next();
            } catch (MarcException e) {
                invalidRecordCounter++;
                e.printStackTrace();
            }
            recordCounter++;
            if (recordCounter % 1000 == 0) {
                logger.info("Processed " + recordCounter + " records");
            }
        }
        logger.info("Counted " + recordCounter + " valid records, " + invalidRecordCounter + " invalid records, " + (recordCounter + invalidRecordCounter) + " records in total");
        return recordCounter;
    }

    @Override
    public List<org.marc4j.marc.Record> parseFileAndReturnBlockOfRecords(File file, int startPosition, int endPosition) throws IOException {
        logger.info("Parsing binary MARC file " + file.getName() + " for records from position " + startPosition + " to " + endPosition);

        InputStream input = null;
        try {
            List<org.marc4j.marc.Record> results = new ArrayList<>();
            input = new FileInputStream(file);
            MarcReader reader = new MarcStreamReader(input);
            int currentRecordIndex = 0;

            while (reader.hasNext() && currentRecordIndex < endPosition) {
                try {
                    org.marc4j.marc.Record record = reader.next();
                    if (currentRecordIndex >= startPosition) {
                        results.add(record);
                    }
                } catch (MarcException e) {
                    logger.warning("Error parsing record at position " + currentRecordIndex + ": " + e.getMessage());
                }
                currentRecordIndex++;
            }

            logger.info("Finished parsing file " + file.getName() + ", extracted " + results.size() + " records from position " + startPosition + " to " + endPosition);
            return results;
        } finally {
            if (input != null) {
                try {
                    input.close();
                } catch (Exception e) {
                    logger.warning("Error closing file input stream: " + e.getMessage());
                }
            }
        }
    }

    @Override
    public void writeRecordsToFile(List<Record> records, File outputFile) throws IOException {
        logger.info("Writing " + records.size() + " records to file " + outputFile.getName());
        MarcStreamWriter writer = null;
        try (OutputStream outputStream = new FileOutputStream(outputFile)) {
            writer = new MarcStreamWriter(outputStream, "UTF-8");
            for (org.marc4j.marc.Record record : records) {
                writer.write(record); // Write the record in binary MARC format
            }
        } catch (Exception e) {
            logger.severe("Error writing records to file " + outputFile.getName() + ": " + e.getMessage());
            throw e;
        } finally {
            if (writer != null) {
                try {
                    writer.close();
                } catch (Exception e) {
                    logger.warning("Error closing file writer: " + e.getMessage());
                }
            }
        }
        logger.info("Finished writing records to file " + outputFile.getName());
    }

    @Override
    public List<org.marc4j.marc.Record> parseFileAndReturnAtMostXRecords(File file, int maxRecords) throws FileNotFoundException {
        logger.info("Parsing file " + file.getName());
        List<org.marc4j.marc.Record> results = new ArrayList<>();
        InputStream input = new FileInputStream(file);
        MarcReader reader = new MarcStreamReader(input);

        int recordCounter = 0;
        while (reader.hasNext() && recordCounter < maxRecords) {
            try {
                org.marc4j.marc.Record record = reader.next();
                results.add(record);
                //MarcUtils.printMarcRecordAsXml(record);
                recordCounter++;
            } catch (MarcException e) {
                e.printStackTrace();
            }
        }
        return results;
    }


}
