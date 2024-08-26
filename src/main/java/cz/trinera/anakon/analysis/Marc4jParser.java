package cz.trinera.anakon.analysis;

import org.marc4j.MarcException;
import org.marc4j.MarcReader;
import org.marc4j.MarcStreamReader;
import org.marc4j.marc.Record;
import org.w3c.dom.Document;

import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.List;

public class Marc4jParser {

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
                System.out.println("Processed " + recordCounter + " records");
            }
        }
        System.out.println("Processed " + recordCounter + " records, " + invalidRecordCounter + " invalid records");
        return recordCounter;
    }

    public List<org.marc4j.marc.Record> parseFile(String filename, int maxRecords) throws FileNotFoundException {

        List<org.marc4j.marc.Record> results = new ArrayList<>();
        //System.out.println("Parsing file " + filename);

        InputStream input = new FileInputStream(filename);
        MarcReader reader = new MarcStreamReader(input);
        //DOMResult result = new DOMResult();

        //MarcXmlWriter writer = new MarcXmlWriter(result);
        //writer.setConverter(new AnselToUnicode());

        int recordCounter = 0;

        while (reader.hasNext() && recordCounter < maxRecords) {
            try {
                org.marc4j.marc.Record record = reader.next();
                results.add(record);
                //writer.write(record);
                recordCounter++;
            } catch (MarcException e) {
                e.printStackTrace();
            }
        }
        //writer.close();
        //Document doc = (Document) result.getNode();
        //String docXmlString = convertDocumentToXmlString(doc);
        //System.out.println(docXmlString);
        return results;
    }

    private MarcRecord marc4jToMarcRecord(Record record) {
        System.out.println(record.toString());
        return new MarcRecord();
    }

    /*private String toString(Document document) throws TransformerException {
        TransformerFactory transformerFactory = TransformerFactory.newInstance();
        Transformer transformer = transformerFactory.newTransformer();
        StringWriter stringWriter = new StringWriter();
        transformer.transform(new DOMSource(document), new StreamResult(stringWriter));
        return stringWriter.toString();
    }*/

    public static String convertDocumentToXmlString(Document doc) {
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
