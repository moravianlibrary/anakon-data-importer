package cz.trinera.anakon.data_importer.marc21;

import org.marc4j.MarcException;
import org.marc4j.MarcReader;
import org.marc4j.MarcXmlReader;
import org.marc4j.marc.Record;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

public class Marc21XmlFormatFileHandler implements Marc21FileHandler {

    private static final Logger logger = Logger.getLogger(Marc21XmlFormatFileHandler.class.getName());

    @Override
    public int countRecords(File file) throws FileNotFoundException {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    /**
     * Parses the given file and returns a list of correct records from the file, at most maxRecords records
     *
     * @param file
     * @param maxRecords maximum number of records to be returned from the file, erroneous records are not counted
     * @return list of records from the file, at most maxRecords records, but possibly less if the file contains less correct records altogether
     * @throws FileNotFoundException
     */
    @Override
    public List<Record> parseFileAndReturnAtMostXRecords(File file, int maxRecords) throws FileNotFoundException {
        logger.info("Parsing file " + file);
        InputStream input = null;
        try {
            List<Record> results = new ArrayList<>();
            input = new FileInputStream(file);
            MarcReader reader = new MarcXmlReader(input);
            int recordCounter = 0;
            while (reader.hasNext() && recordCounter < maxRecords) {
                try {
                    org.marc4j.marc.Record record = reader.next();
                    results.add(record);
                    //printMarcRecordAsXml(record);
                    recordCounter++;
                } catch (MarcException e) {
                    e.printStackTrace();
                }
            }
            logger.info("Finished parsing file " + file.getName() + ", extracted " + results.size() + " records");
            return results;
        } finally {
            if (input != null) {
                try {
                    input.close();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }

    /**
     * Parses the given file and returns a list of records from the file, at most endPosition - startPosition records
     *
     * @param file
     * @param startPosition position of the first record in the file to be parsed
     * @param endPosition   position of the last record in the file to be parsed
     * @return list of records from the file, at most endPosition - startPosition records, but possibly less if the file contains erroneous records
     * @throws FileNotFoundException
     */
    @Override
    public List<Record> parseFileAndReturnBlockOfRecords(File file, int startPosition, int endPosition) throws IOException {
        logger.info("Parsing file " + file + " for records from position " + startPosition + " to " + endPosition);

        if (!file.exists() || !file.canRead()) {
            throw new FileNotFoundException("Cannot read file: " + file.getAbsolutePath());
        }
        if (startPosition < 0 || endPosition <= startPosition) {
            throw new IllegalArgumentException("Invalid range: startPosition must be >= 0 and endPosition > startPosition");
        }

        try (InputStream input = new FileInputStream(file)) {
            List<Record> results = new ArrayList<>();
            MarcReader reader = new MarcXmlReader(input);
            int currentRecordIndex = 0;

            while (reader.hasNext() && currentRecordIndex < endPosition) {
                try {
                    org.marc4j.marc.Record record = reader.next();
                    if (currentRecordIndex >= startPosition) {
                        results.add(record);
                    }
                } catch (MarcException e) {
                    //ignore erroneous record and continue with the next one
                    logger.warning("Error parsing record at position " + currentRecordIndex + ": " + e.getMessage());
                    //e.printStackTrace();
                }
                currentRecordIndex++;
            }

            logger.info("Finished parsing file " + file.getName() + ", extracted " + results.size() + " records from position " + startPosition + " to " + endPosition);
            return results;
        } catch (IOException e) {
            logger.severe("Error reading file: " + e.getMessage());
            throw e;
        }
    }

    @Override
    public void writeRecordsToFile(List<Record> records, File outputFile) throws IOException {
        throw new UnsupportedOperationException("Not implemented yet");
        /*logger.info("Writing " + records.size() + " records to file " + outputFile);
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(outputFile))) {
            for (org.marc4j.marc.Record record : records) {
                writer.write(record.toString()); // Adjust this if you need MARC XML or a specific format
                writer.newLine();
            }
        }*/
    }
}
