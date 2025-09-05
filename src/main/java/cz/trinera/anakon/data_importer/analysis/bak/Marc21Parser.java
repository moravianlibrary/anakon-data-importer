package cz.trinera.anakon.data_importer.analysis.bak;

import java.io.BufferedInputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class Marc21Parser {

    private static final int BUFFER_SIZE = 1024 * 64; // 64 KB buffer size

    public void parseFile(String fileName) throws IOException {
        try (BufferedInputStream bis = new BufferedInputStream(new FileInputStream(fileName), BUFFER_SIZE)) {
            int recordCounter = 0;
            int maxRecordsProcessed = 10;
            List<MarcRecord> marcRecords = new ArrayList<>();
            byte[] buffer = new byte[BUFFER_SIZE];
            int bytesRead;
            StringBuilder currentRecord = new StringBuilder();

            while ((bytesRead = bis.read(buffer)) != -1 && recordCounter < maxRecordsProcessed) {
                // Convert the read bytes to a string
                String chunk = new String(buffer, 0, bytesRead, StandardCharsets.UTF_8);
                currentRecord.append(chunk);

                while (true) {
                    String recordStr = extractNextRecord(currentRecord);
                    if (recordStr == null) {
                        break; // No more complete records in the buffer
                    }

                    // Process the record here
                    String leader = recordStr.substring(0, 24);
                    System.out.println("Processing Record " + (++recordCounter));

                    MarcRecord marcRecord = parseMarc21Record(recordStr, leader);
                    if (marcRecord == null) {
                        System.err.println("Error parsing record " + recordCounter);
                    } else {
                        marcRecords.add(marcRecord);
                    }

                    if (recordCounter >= maxRecordsProcessed) {
                        break; // Stop after processing the maximum number of records
                    }
                }
            }

            System.out.println("Processed " + recordCounter + " records");
            /*for (MarcRecord marcRecord : marcRecords) {
                System.out.println(marcRecord);
            }*/
        }
    }

    private String extractNextRecord(StringBuilder currentRecord) {
        if (currentRecord.length() < 24) {
            return null; // Not enough data to read the Leader
        }

        String leader = currentRecord.substring(0, 24);

        // Validate that the first 5 characters of the leader are digits
        String recordLengthStr = leader.substring(0, 5).trim();
        int recordLength;
        try {
            recordLength = Integer.parseInt(recordLengthStr);
        } catch (NumberFormatException e) {
            System.err.println("Error: Invalid record length in leader: " + recordLengthStr);
            return null; // Skip this record and return null
        }

        if (currentRecord.length() < recordLength) {
            return null; // Not enough data to read the entire record
        }

        String recordStr = currentRecord.substring(0, recordLength);
        currentRecord.delete(0, recordLength); // Remove the processed record from the buffer

        return recordStr;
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
                /*if (tag.equals("245")) {
                    System.out.println(fieldData);
                }*/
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
