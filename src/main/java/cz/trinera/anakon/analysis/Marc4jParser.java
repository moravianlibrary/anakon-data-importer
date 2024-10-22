package cz.trinera.anakon.analysis;

import org.marc4j.MarcException;
import org.marc4j.MarcReader;
import org.marc4j.MarcStreamReader;
import org.marc4j.MarcXmlWriter;
import org.marc4j.converter.impl.AnselToUnicode;
import org.w3c.dom.Document;

import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMResult;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

public class Marc4jParser {

    private static final Logger logger = Logger.getLogger(Marc4jParser.class.getName());

    public int countRecords(String filename) throws FileNotFoundException {
        InputStream input = new FileInputStream(filename);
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
        logger.info("Processed " + recordCounter + " records, " + invalidRecordCounter + " invalid records");
        return recordCounter;
    }

    public List<org.marc4j.marc.Record> parseFile(String filename, int maxRecords) throws FileNotFoundException {
        logger.info("Parsing file " + filename);
        List<org.marc4j.marc.Record> results = new ArrayList<>();
        InputStream input = new FileInputStream(filename);
        MarcReader reader = new MarcStreamReader(input);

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

    private void printMarcRecordAsXml(org.marc4j.marc.Record record) {
        //write to DOM
        DOMResult domResult = new DOMResult();
        MarcXmlWriter writer = new MarcXmlWriter(domResult);
        writer.setConverter(new AnselToUnicode()); //TODO: use better convertor
        writer.write(record);
        writer.close();

        //write DOM to STDOUT
        Document doc = (Document) domResult.getNode();
        String docXmlString = convertDocumentToXmlString(doc);
        System.out.println(docXmlString);
    }

    public String convertDocumentToXmlString(Document doc) {
        try {
            // Create a TransformerFactory instance
            TransformerFactory tf = TransformerFactory.newInstance();
            // Create a Transformer instance
            Transformer transformer = tf.newTransformer();

            // Set output properties to control the format of the output XML
            transformer.setOutputProperty(javax.xml.transform.OutputKeys.INDENT, "yes");
            transformer.setOutputProperty(javax.xml.transform.OutputKeys.OMIT_XML_DECLARATION, "no");
            transformer.setOutputProperty(javax.xml.transform.OutputKeys.METHOD, "xml");
            transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "4");

            // Create a StringWriter to hold the XML string
            StringWriter writer = new StringWriter();

            // Transform the Document into a string
            transformer.transform(new DOMSource(doc), new StreamResult(writer));

            // Return the XML string
            return writer.getBuffer().toString();
        } catch (TransformerException e) {
            e.printStackTrace();
            return null;
        }
    }
}
