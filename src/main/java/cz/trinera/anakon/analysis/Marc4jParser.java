package cz.trinera.anakon.analysis;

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

public class Marc4jParser {
    public void parseFile(String filename) throws FileNotFoundException {
        System.out.println("Parsing file " + filename);

        InputStream input = new FileInputStream(filename);
        MarcReader reader = new MarcStreamReader(input);
        DOMResult result = new DOMResult();

        MarcXmlWriter writer = new MarcXmlWriter(result);
        writer.setConverter(new AnselToUnicode());

        int maxRecords = 1;
        int recordCounter = 0;

        while (reader.hasNext() && recordCounter < maxRecords) {
            org.marc4j.marc.Record record = (org.marc4j.marc.Record) reader.next();
            writer.write(record);
            recordCounter++;
        }
        writer.close();
        Document doc = (Document) result.getNode();
        String docXmlString = convertDocumentToXmlString(doc);
        System.out.println(docXmlString);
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
