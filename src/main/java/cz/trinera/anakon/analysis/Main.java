package cz.trinera.anakon.analysis;

public class Main {
    public static void main(String[] args) {
        //String filename = "/Users/martin/projects-test-data/anakon/mzk01.m21";
        //String filename = "/Users/martin/projects-test-data/anakon/mzk03.m21";
        String filename = "/Users/martin/projects-test-data/anakon/mzk04.m21";

        System.out.println("Analysing Marc21 record from file " + filename);
        //Marc21Parser parser = new Marc21Parser();
        //Marc21ParserBak parser = new Marc21ParserBak();
        Marc4jParser parser = new Marc4jParser();
        try {
            parser.parseFile(filename);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}