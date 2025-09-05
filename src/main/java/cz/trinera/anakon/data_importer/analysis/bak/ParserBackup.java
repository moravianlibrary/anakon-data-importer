package cz.trinera.anakon.data_importer.analysis.bak;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

public class ParserBackup {
    /**
     * Reads File line by line and prints it to the console
     */
    public void parse(String filename) throws IOException {
        System.out.println("Parsing Marc21 record");
        int lineLimit = 1;
        AtomicInteger lineCounter = new AtomicInteger(0);
        try (Stream<String> lines = Files.lines(Paths.get(filename))) {
            lines.limit(lineLimit)
                    .forEach(line ->
                            parseLine(line, lineCounter.incrementAndGet())
                    );

            //System.out.println("lines total: " + lineCounter.get());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void parseLine(String line, int lineNumber) {
        System.out.println("parsing line " + lineNumber + ":");
        System.out.println(line.substring(0, Math.min(200, line.length())) + "...");

        int position = 0;
        int leaderLength = 24;
        String leader = line.substring(position, leaderLength);
        System.out.println("leader: '" + leader + "'");

        //position += leaderLength;

        // Get the base address of the data fields from the Leader
        int baseAddressOfData = Integer.parseInt(leader.substring(12, 17));

        // Now, read the Directory until you reach the Field Terminator
        int directoryStart = 24;
        int directoryEnd = baseAddressOfData; // The base address tells you where the data fields start
        String directory = line.substring(directoryStart, directoryEnd);

        int numberOfEntries = directory.length() / 12;
        System.out.println("found " + numberOfEntries + " directory entries");

        for (int i = 0; i < numberOfEntries; i++) {
            String entry = directory.substring(i * 12, (i + 1) * 12);
            //System.out.println("directory entry: " + entry);
        }

        // The next character after the Directory should be the Field Terminator (0x1E)
        // Now start reading the data fields
        String dataFields = line.substring(baseAddressOfData);
        System.out.println("data fields: " + dataFields.substring(0, Math.min(200, dataFields.length())) + "...");

        processDataFields(line, baseAddressOfData);

    }

    private void processDataFields(String record, int baseAddressOfData) {
        int position = baseAddressOfData;
        int recordLength = record.length();

        int maxFieldDataProcessed = 5;  // Limit the number of fields to process
        int fieldDataCounter = 0;       // Counter to track the number of processed fields

        while (position < recordLength && fieldDataCounter < maxFieldDataProcessed) {
            // Read the tag (first 3 characters)
            String tag = record.substring(position, position + 3);
            position += 3;

            // Read the two indicators (next 2 characters)
            String indicators = record.substring(position, position + 2);
            position += 2;

            // Find the end of the field (Field Terminator)
            int endPosition = record.indexOf(0x1E, position);
            if (endPosition == -1) {
                // Handle error: Field Terminator not found
                break;
            }

            // Extract the field data
            String fieldData = record.substring(position, endPosition);
            position = endPosition + 1; // Move past the Field Terminator

            // Process the field data, which might contain subfields
            if (tag.startsWith("00")) {
                // Handle control fields (e.g., 001-009), which typically do not have subfields
                System.out.println("Control Field: " + tag + " Data: " + fieldData);
            } else {
                // Handle data fields (with subfields)
                System.out.println("Data Field: " + tag + " Indicators: " + indicators);

                // Split the fieldData into subfields
                String[] subfields = fieldData.split("\u001F"); // Split by Subfield Indicator
                for (String subfield : subfields) {
                    if (!subfield.isEmpty()) {
                        char subfieldCode = subfield.charAt(0); // First character is the subfield code
                        String subfieldValue = subfield.substring(1); // The rest is the subfield data
                        System.out.println("Subfield: " + subfieldCode + " Data: " + subfieldValue);
                    }
                }
            }

            fieldDataCounter++; // Increment the field data counter
        }
    }

}
