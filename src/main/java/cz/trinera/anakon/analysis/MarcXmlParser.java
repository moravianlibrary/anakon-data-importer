package cz.trinera.anakon.analysis;

import org.marc4j.MarcException;
import org.marc4j.MarcReader;
import org.marc4j.MarcXmlReader;
import org.marc4j.marc.Record;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

public class MarcXmlParser {

    private static final Logger logger = Logger.getLogger(MarcXmlParser.class.getName());

    public List<Record> parseFile(File filename, int maxRecords) throws FileNotFoundException {
        logger.info("Parsing file " + filename);
        List<Record> results = new ArrayList<>();
        InputStream input = new FileInputStream(filename);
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
        return results;
    }
}
