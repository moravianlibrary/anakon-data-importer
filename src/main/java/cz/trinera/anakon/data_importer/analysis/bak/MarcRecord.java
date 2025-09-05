package cz.trinera.anakon.data_importer.analysis.bak;

import java.util.HashMap;
import java.util.Map;

public class MarcRecord {

    String leader;
    //String field001;
    Map<String, String> controlFields = new HashMap<>();

    public void addControlField(String tag, String value) {
        controlFields.put(tag, value);
    }

    /*@Override
    public String toString() {
        return "MarcRecord{" +
                "leader='" + leader + '\'' +
                ", field001='" + field001 + '\'' +
                '}';
    }*/

    public String toString() {
        return "{" +
                "leader:'" + leader + '\'' +
                ", controlFields=" + controlFieldsToString() +
                '}';
    }

    private String controlFieldsToString() {
        StringBuilder result = new StringBuilder("{");
        int size = controlFields.size();
        int count = 0;
        for (String tag : controlFields.keySet()) {
            result.append(tag).append(":'").append(controlFields.get(tag) + "'");
            count++;
            if (count < size) {
                result.append(", ");
            }
        }
        result.append("}");
        return result.toString();
    }
}
