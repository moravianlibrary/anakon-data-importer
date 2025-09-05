package cz.trinera.anakon.data_importer.marc21;

import org.marc4j.MarcXmlWriter;
import org.marc4j.converter.impl.AnselToUnicode;
import org.marc4j.marc.Record;
import org.w3c.dom.Document;

import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMResult;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.StringWriter;

public class MarcUtils {

    public static void printMarcRecordAsXml(Record record) {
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
