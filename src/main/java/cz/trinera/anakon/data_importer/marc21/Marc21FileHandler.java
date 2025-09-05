package cz.trinera.anakon.data_importer.marc21;

import org.marc4j.marc.Record;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;

public interface Marc21FileHandler {

    public abstract int countRecords(File file) throws FileNotFoundException;

    public abstract List<Record> parseFileAndReturnAtMostXRecords(File file, int maxRecords) throws FileNotFoundException;

    public List<Record> parseFileAndReturnBlockOfRecords(File file, int startPosition, int endPosition) throws IOException;

    public void writeRecordsToFile(List<Record> records, File outputFile) throws IOException;
}
