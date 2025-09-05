package cz.trinera.anakon.data_importer.analysis.bak;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Marc21ParserBak {

    public void parseFile(String fileName) throws IOException {
        byte[] fileBytes = Files.readAllBytes(Path.of(fileName)); //TODO: don't read whole file at once, read in chunks
        int position = 0;
        int recordCounter = 0;
        int maxRecordsProcessed = 10;
        List<MarcRecord> marcRecords = new ArrayList<>();

        while (position < fileBytes.length && recordCounter < maxRecordsProcessed) {
            // Read the Leader (first 24 characters of the record)
            String leader = new String(fileBytes, position, 24);
            int recordLength = Integer.parseInt(leader.substring(0, 5));

            // Process the record here
            String recordStr = new String(fileBytes, position, recordLength);
            System.out.println("Processing Record " + (++recordCounter));
            //System.out.println("record: " + recordStr);
            //System.out.println("record: " + record.substring(0, Math.min(200, record.length())) + "...");

            MarcRecord marcRecord = parseMarc21Record(recordStr, leader);
            if (marcRecord == null) {
                System.err.println("Error parsing record " + recordCounter);
            } else {
                marcRecords.add(marcRecord);
                // Move to the next record
                position += recordLength;
                //recordCounter++;
            }
        }
        System.out.println("Processed " + recordCounter + " records");
        for (MarcRecord marcRecord : marcRecords) {
            System.out.println(marcRecord);
        }
    }

    private MarcRecord parseMarc21Record(String recordStr, String leader) {
        MarcRecord result = new MarcRecord();
        result.leader = leader;

        int baseAddressOfData = Integer.parseInt(recordStr.substring(12, 17).trim()); // Extract base address from Leader
        int position = baseAddressOfData;
        int recordLength = recordStr.length();

        // Loop through the directory to get all fields and their positions
        while (position < recordLength) {
            // Ensure we have enough characters left to read a tag and indicators
            if (position + 5 > recordLength) {
                //that's fine, we're at the end of the record
                //System.err.println("Error: Not enough data to read tag and indicators.");
                break;
            }

            // Read the tag (first 3 characters)
            String tag = recordStr.substring(position, position + 3);
            position += 3;

            // Read the two indicators (next 2 characters)
            String indicators = recordStr.substring(position, position + 2);
            position += 2;

            // Find the end of the field (Field Terminator)
            int endPosition = recordStr.indexOf(0x1E, position);
            if (endPosition == -1) {
                System.err.println("Error: Field Terminator not found.");
                break;
            }

            // Extract the field data
            String fieldData = recordStr.substring(position, endPosition);
            position = endPosition + 1; // Move past the Field Terminator

            // Process the field data, which might contain subfields
            if (tag.startsWith("00")) {
                // Handle control fields (e.g., 001-009), which typically do not have subfields
                //System.out.println("Control Field: " + tag + " Data: " + fieldData);
                result.addControlField(tag, fieldData);
            } else {
                // Handle data fields (with subfields)
                if (tag.equals("245")) {
                    System.out.println(fieldData);
                }
                //     System.out.println("Data Field: " + tag + " Indicators: " + indicators);

                // Split the fieldData into subfields
                String[] subfields = fieldData.split("\u001F"); // Split by Subfield Indicator
                for (String subfield : subfields) {
                    if (!subfield.isEmpty()) {
                        char subfieldCode = subfield.charAt(0); // First character is the subfield code
                        String subfieldValue = subfield.substring(1); // The rest is the subfield data
                        //           System.out.println("Subfield: " + subfieldCode + " Data: " + subfieldValue);
                    }
                }
            }
        }

        return result;
    }
}
