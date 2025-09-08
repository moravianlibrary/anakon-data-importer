package cz.trinera.anakon.data_importer;

import com.fasterxml.jackson.databind.ObjectMapper;
import cz.trinera.anakon.data_importer.es.ElasticHelper;
import cz.trinera.anakon.data_importer.marc21.Marc21BinaryFormatFileHandler;
import cz.trinera.anakon.data_importer.marc21.Marc21XmlFormatFileHandler;
import cz.trinera.anakon.data_importer.marc21.MarcFileSplitter;
import cz.trinera.anakon.data_importer.marc21.MarcTxtToMarcXmlConvertor;
import org.json.JSONArray;
import org.json.JSONObject;
import org.marc4j.marc.Record;

import java.io.*;
import java.time.Duration;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

import static cz.trinera.anakon.data_importer.FieldUtils.ShortenedField;

public class Main {

    private static final Logger logger = Logger.getLogger(Main.class.getName());
    private static final DateTimeFormatter datetimeIsoFormatter = DateTimeFormatter.ISO_INSTANT;

    //TODO: https://docs.google.com/document/d/1faO0YBquyI3e6vSPIgEhCwTRVOWyTnh02E4YlIhaCp4/edit?tab=t.0

    //TODO: move to config
    //static final String M21B_INPUT_FILE_DIR = new File(System.getProperty("user.home")).getAbsolutePath() + "/TrineraProjects/Anakon/data/input-data/binary/";
    static final String M21B_INPUT_FILE_DIR = new File(System.getProperty("user.home")).getAbsolutePath() + "/TrineraProjects/Anakon/data/input-data/MZK-2025-09-01/binary/";
    static final String M21T_INPUT_FILE_DIR = new File(System.getProperty("user.home")).getAbsolutePath() + "/TrineraProjects/Anakon/data/input-data/text/";
    //Prod
    //static final String M21B_INPUT_FILE_DIR = "/home/anakon/aleph-ingest-data/binary/";
    //static final String M21T_INPUT_FILE_DIR = "/home/anakon/aleph-ingest-data/text/";

    //static final int MAX_RECORDS_PER_FILE = 150123;//250000; //10000;
    static final int MAX_RECORDS_PER_FILE = Integer.MAX_VALUE;
    static final int PRINT_EVERY = 10000;
    static final boolean CLEAR_INDEX = false;
    static final boolean INDEX_RECORDS = true;
    static final int JUMP_OVER_FIRST_N_RECORDS = 0;//set to 0 in production


    private static long start = System.currentTimeMillis();

    public static void main(String[] args) throws IOException {

        /*if (true) {
            throw new RuntimeException("Temporarily disabled");
        }*/
        ZonedDateTime start = ZonedDateTime.now();
        System.out.println("Start time: " + start.format(datetimeIsoFormatter));
        ElasticHelper es = null;
        try {

            String homeDir = new File(System.getProperty("user.home")).getAbsolutePath();
            //TODO: config-dev.properties z domaciho compu
            //File configFile = new File(homeDir + "/TrineraProjects/Anakon/anakon-data-imporer/src/main/resources/config-sample.properties");
            File configFile = new File(homeDir + "/TrineraProjects/Anakon/anakon-data-importer/src/main/resources/local/config.properties");
            //File configFile = new File(homeDir + "/TrineraProjects/Anakon/anakon-data-importer/src/main/resources/config-dev.properties");
            //File configFile = new File(homeDir + "/TrineraProjects/Anakon/anakon-data-importer/src/main/resources/config-prod.properties");

            //production config
            //File configFile = new File("/home/anakon/aleph-ingest/config.properties");
            es = new ElasticHelper(configFile);
            if (CLEAR_INDEX) {
                es.clearIndex();
            }
            //import whole files (no splitting) - not feasible for large files
            //processM21bFile(es, "sbp01.m21", "mzk", "SBP01"); //
            //processM21tFile(es, "sbp01.m21", "sbp01"); // 99 602 záznamů (90 chybných)
            //processM21bFile(es, "mzk04.m21", "mzk", "MZK04"); //   74 550 záznamů
            //processM21bFile(es, "mzk03.m21", "mzk", "MZK03"); //  212 138 záznamů
            //processM21bFile(es, "mzk01.m21", "mzk", "MZK01"); //1 664 486 záznamů (782 neplatných)
            //processM21bFile(es, "mzk03all.iso", "mzk", "MZK03"); //  214 129 záznamů

            //split big files
            //splitM21bFile("mzk01.m21", 50000);
            //splitM21bFile("mzk03.m21", 50000);
            //splitM21bFile("mzk04.m21", 50000);

            /*countM21bRecords("mzk04.m21_1.m21");
            countM21bRecords("mzk04.m21_2.m21");
            */
            //countM21bRecords("mzk01.m21");
            //countM21tRecords("kand.txt");

            //import
            //MZK04
            /*
            processM21bFile(es, "mzk04.m21_1.m21", "mzk", "MZK04");
            processM21bFile(es, "mzk04.m21_2.m21", "mzk", "MZK04");
            */
            //MZK03
            /*
            processM21bFile(es, "mzk03.m21_1.m21", "mzk", "MZK03");
            processM21bFile(es, "mzk03.m21_2.m21", "mzk", "MZK03");
            processM21bFile(es, "mzk03.m21_3.m21", "mzk", "MZK03");
            processM21bFile(es, "mzk03.m21_4.m21", "mzk", "MZK03");
            processM21bFile(es, "mzk03.m21_5.m21", "mzk", "MZK03");
            */
            //MZK01
            /*
            processM21bFile(es, "mzk01.m21_1.m21", "mzk", "MZK01");
            processM21bFile(es, "mzk01.m21_2.m21", "mzk", "MZK01");
            processM21bFile(es, "mzk01.m21_3.m21", "mzk", "MZK01");
            processM21bFile(es, "mzk01.m21_4.m21", "mzk", "MZK01");
            processM21bFile(es, "mzk01.m21_5.m21", "mzk", "MZK01");
            processM21bFile(es, "mzk01.m21_6.m21", "mzk", "MZK01");
            processM21bFile(es, "mzk01.m21_7.m21", "mzk", "MZK01");
            processM21bFile(es, "mzk01.m21_8.m21", "mzk", "MZK01");
            processM21bFile(es, "mzk01.m21_9.m21", "mzk", "MZK01");
            processM21bFile(es, "mzk01.m21_10.m21", "mzk", "MZK01");
            processM21bFile(es, "mzk01.m21_11.m21", "mzk", "MZK01");
            processM21bFile(es, "mzk01.m21_12.m21", "mzk", "MZK01");
            processM21bFile(es, "mzk01.m21_13.m21", "mzk", "MZK01");
            processM21bFile(es, "mzk01.m21_14.m21", "mzk", "MZK01");
            processM21bFile(es, "mzk01.m21_15.m21", "mzk", "MZK01");
            processM21bFile(es, "mzk01.m21_16.m21", "mzk", "MZK01");
            processM21bFile(es, "mzk01.m21_17.m21", "mzk", "MZK01");
            processM21bFile(es, "mzk01.m21_18.m21", "mzk", "MZK01");
            processM21bFile(es, "mzk01.m21_19.m21", "mzk", "MZK01");
            processM21bFile(es, "mzk01.m21_20.m21", "mzk", "MZK01");
            processM21bFile(es, "mzk01.m21_21.m21", "mzk", "MZK01");
            processM21bFile(es, "mzk01.m21_22.m21", "mzk", "MZK01");
            processM21bFile(es, "mzk01.m21_23.m21", "mzk", "MZK01");
            processM21bFile(es, "mzk01.m21_24.m21", "mzk", "MZK01");
            processM21bFile(es, "mzk01.m21_25.m21", "mzk", "MZK01");
            processM21bFile(es, "mzk01.m21_26.m21", "mzk", "MZK01");
            processM21bFile(es, "mzk01.m21_27.m21", "mzk", "MZK01");
            processM21bFile(es, "mzk01.m21_28.m21", "mzk", "MZK01");
            processM21bFile(es, "mzk01.m21_29.m21", "mzk", "MZK01");
            processM21bFile(es, "mzk01.m21_30.m21", "mzk", "MZK01");
            processM21bFile(es, "mzk01.m21_31.m21", "mzk", "MZK01");
            processM21bFile(es, "mzk01.m21_32.m21", "mzk", "MZK01");
            processM21bFile(es, "mzk01.m21_33.m21", "mzk", "MZK01");
            processM21bFile(es, "mzk01.m21_34.m21", "mzk", "MZK01");
            */

            //smaller libraries
            /*
            processM21tFile(es, "kand.txt", "kand", "KAND01"); // 29 457 záznamů (345 chybných)
            processM21tFile(es, "mkbohumin.txt", "mkbohumin"); //  53 698 záznamů (889 chybných)
            processM21tFile(es, "mkbrec.txt", "mkbrec"); //  96 469 záznamů (177 chybných)
            processM21tFile(es, "mkchocen.txt", "mkchocen"); // 10 147 záznamů (1 651 chybných)
            processM21tFile(es, "mkchrudim.txt", "mkchrudim"); // 100 572 záznamů (9 chybných)
            processM21tFile(es, "mkdb.txt", "mkdb"); // 15 465 záznamů (2 chybných)
            processM21tFile(es, "mkdobra.txt", "mkdobra"); // 16 393 záznamů (23 chybných)
            processM21tFile(es, "mkhavirov.txt", "mkhavirov"); // 99 602 záznamů (90 chybných)
            processM21tFile(es, "mklit.txt", "mklit"); // 68 864 záznamů (583 chybných)
            processM21tFile(es, "mknp.txt", "mknp"); // 31 021 záznamů (1 chybných)
            processM21tFile(es, "mkstrak.txt", "mkstrak"); // 90 839 záznamů (41 chybných)
            processM21tFile(es, "rkka.txt", "rkka"); //  120 636 záznamů (58 chybných)
            processM21tFile(es, "slavoj.txt", "slavoj"); // 51 736 záznamů (670 chybných)
            processM21tFile(es, "queer.txt", "queer"); // 501 záznamů (1 chybných)
            */

            //TODO: format, kde je kazdy zaznam prefixovany ID
            /*
            processM21tFile(es, "archbib.txt", "archbib"); // ? záznamů (? chybných)
            processM21tFile(es, "auth.txt", "auth"); // ? záznamů (? chybných)
            processM21tFile(es, "bmc.txt", "bmc"); // ? záznamů (? chybných)
            processM21tFile(es, "cbvk.txt", "cbvk"); // ? záznamů (? chybných)
            processM21tFile(es, "celitebib.txt", "celitebib"); // ? záznamů (? chybných)
            processM21tFile(es, "cns.txt", "cns"); // ? záznamů (? chybných)
            processM21tFile(es, "cvgz.txt", "cvgz"); // ? záznamů (? chybných)
            processM21tFile(es, "czhistbib.txt", "czhistbib"); // ? záznamů (? chybných)
            processM21tFile(es, "czpb.txt", "czpb"); // ? záznamů (? chybných)
            processM21tFile(es, "divabib.txt", "divabib"); // ? záznamů (? chybných)
            processM21tFile(es, "envi.txt", "envi"); // ? záznamů (? chybných)
            processM21tFile(es, "geobiblin.txt", "geobiblin"); // ? záznamů (? chybných)
            processM21tFile(es, "geol.txt", "geol"); // ? záznamů (? chybných)
            processM21tFile(es, "kbbb.txt", "kbbb"); // ? záznamů (? chybných)
            processM21tFile(es, "kfbz.txt", "kfbz"); // ? záznamů (? chybných)
            processM21tFile(es, "kjdpb.txt", "kjdpb"); // ? záznamů (? chybných)
            processM21tFile(es, "kjm.txt", "kjm"); // ? záznamů (? chybných)
            processM21tFile(es, "kkdvy.txt", "kkdvy"); // ? záznamů (? chybných)
            processM21tFile(es, "kkkv.txt", "kkkv"); // ? záznamů (? chybných)
            processM21tFile(es, "kkl.txt", "kkl"); // ? záznamů (? chybných)
            processM21tFile(es, "kkpc.txt", "kkpc"); // ? záznamů (? chybných)
            processM21tFile(es, "kkvy.txt", "kkvy"); // ? záznamů (? chybných)
            processM21tFile(es, "kmol.txt", "kmol"); // ? záznamů (? chybných)
            processM21tFile(es, "knav.txt", "knav"); // ? záznamů (? chybných)
            processM21tFile(es, "knep.txt", "knep"); // ? záznamů (? chybných)
            processM21tFile(es, "knihbib.txt", "knihbib"); // ? záznamů (? chybných)
            processM21tFile(es, "knihkm.txt", "knihkm"); // ? záznamů (? chybných)
            processM21tFile(es, "knir.txt", "knir"); // ? záznamů (? chybných)
            processM21tFile(es, "kvkl.txt", "kvkl"); // ? záznamů (? chybných)
            processM21tFile(es, "mkben.txt", "mkben"); // ? záznamů (? chybných)
            processM21tFile(es, "mkboskovic.txt", "mkboskovic"); // ? záznamů (? chybných)
            processM21tFile(es, "mkcaslav.txt", "mkcaslav"); // ? záznamů (? chybných)
            processM21tFile(es, "mkcheb.txt", "mkcheb"); // ? záznamů (? chybných)
            processM21tFile(es, "mkchodov.txt", "mkchodov"); // ? záznamů (? chybných)
            processM21tFile(es, "mkchom.txt", "mkchom"); // ? záznamů (? chybných)
            processM21tFile(es, "mkck.txt", "mkck"); // ? záznamů (? chybných)
            processM21tFile(es, "mkcl.txt", "mkcl"); // ? záznamů (? chybných)
            processM21tFile(es, "mkfm.txt", "mkfm"); // ? záznamů (? chybných)
            processM21tFile(es, "mkfpr.txt", "mkfpr"); // ? záznamů (? chybných)
            processM21tFile(es, "mkhl.txt", "mkhl"); // ? záznamů (? chybných)
            processM21tFile(es, "mkhod.txt", "mkhod"); // ? záznamů (? chybných)
            processM21tFile(es, "mkhol.txt", "mkhol"); // ? záznamů (? chybných)
            processM21tFile(es, "mkjar.txt", "mkjar"); // ? záznamů (? chybných)
            processM21tFile(es, "mkjh.txt", "mkjh"); // ? záznamů (? chybných)
            processM21tFile(es, "mkjicin.txt", "mkjicin"); // ? záznamů (? chybných)
            processM21tFile(es, "mkjihlava.txt", "mkjihlava"); // ? záznamů (? chybných)
            processM21tFile(es, "mkkh.txt", "mkkh"); // ? záznamů (? chybných)
            processM21tFile(es, "mkkl.txt", "mkkl"); // ? záznamů (? chybných)
            processM21tFile(es, "mkklat.txt", "mkklat"); // ? záznamů (? chybných)
            processM21tFile(es, "mkklimkovice.txt", "mkklimkovice"); // ? záznamů (? chybných)
            processM21tFile(es, "mkkolin.txt", "mkkolin"); // ? záznamů (? chybných)
            processM21tFile(es, "mkmil.txt", "mkmil"); // ? záznamů (? chybných)
            processM21tFile(es, "mkmilovice.txt", "mkmilovice"); // ? záznamů (? chybných)
            processM21tFile(es, "mkml.txt", "mkml"); // ? záznamů (? chybných)
            processM21tFile(es, "mkmost.txt", "mkmost"); // ? záznamů (? chybných)
            processM21tFile(es, "mknbk.txt", "mknbk"); // ? záznamů (? chybných)
            processM21tFile(es, "mkneratovice.txt", "mkneratovice"); // ? záznamů (? chybných)
            processM21tFile(es, "mkor.txt", "mkor"); // ? záznamů (? chybných)
            processM21tFile(es, "mkostrov.txt", "mkostrov"); // ? záznamů (? chybných)
            processM21tFile(es, "mkpel.txt", "mkpel"); // ? záznamů (? chybných)
            processM21tFile(es, "mkpisek.txt", "mkpisek"); // ? záznamů (? chybných)
            processM21tFile(es, "mkplzen.txt", "mkplzen"); // ? záznamů (? chybných)
            processM21tFile(es, "mkpr.txt", "mkpr"); // ? záznamů (? chybných)
            processM21tFile(es, "mkricany.txt", "mkricany"); // ? záznamů (? chybných)
            processM21tFile(es, "mksem.txt", "mksem"); // ? záznamů (? chybných)
            processM21tFile(es, "mksvit.txt", "mksvit"); // ? záznamů (? chybných)
            processM21tFile(es, "mktnv.txt", "mktnv"); // ? záznamů (? chybných)
            processM21tFile(es, "mktrebic.txt", "mktrebic"); // ? záznamů (? chybných)
            processM21tFile(es, "mktri.txt", "mktri"); // ? záznamů (? chybných)
            processM21tFile(es, "mktrut.txt", "mktrut"); // ? záznamů (? chybných)
            processM21tFile(es, "mkuo.txt", "mkuo"); // ? záznamů (? chybných)
            processM21tFile(es, "mkvalmez.txt", "mkvalmez"); // ? záznamů (? chybných)
            processM21tFile(es, "mkzn.txt", "mkzn"); // ? záznamů (? chybných)
            processM21tFile(es, "muzibib.txt", "muzibib"); // ? záznamů (? chybných)
            processM21tFile(es, "mvk.txt", "mvk"); // ? záznamů (? chybných)
            processM21tFile(es, "nacr.txt", "nacr"); // ? záznamů (? chybných)
            processM21tFile(es, "nkp.txt", "nkp", "NKP002"); // ? záznamů (? chybných)
            processM21tFile(es, "nlk.txt", "nlk"); // ? záznamů (? chybných)
            processM21tFile(es, "npmk.txt", "npmk"); // ? záznamů (? chybných)
            processM21tFile(es, "ntk.txt", "ntk"); // ? záznamů (? chybných)
            processM21tFile(es, "okpb.txt", "okpb"); // ? záznamů (? chybných)
            processM21tFile(es, "pkjak.txt", "pkjak"); // ? záznamů (? chybných)
            processM21tFile(es, "slk.txt", "slk"); // ? záznamů (? chybných)
            processM21tFile(es, "stt.txt", "stt"); // ? záznamů (? chybných)
            processM21tFile(es, "svkhk.txt", "svkhk"); // ? záznamů (? chybných)
            processM21tFile(es, "svkkl.txt", "svkkl"); // ? záznamů (? chybných)
            processM21tFile(es, "tre.txt", "tre"); // ? záznamů (? chybných)
            processM21tFile(es, "upv.txt", "upv"); // ? záznamů (? chybných)
            */

            //TODO: namichane zaznamy (s prefixem, bez)
            //processM21tFile(es, "mkturnov.txt", "mkturnov"); // ? záznamů (? chybných)
            //processM21tFile(es, "mkmt.txt", "mkmt"); // ? záznamů (? chybných)

            //TODO: dokonce 1-2 identifikatory v prefixu
            //anl.txt

            //TODO: co s tim, neco binarniho
            //svkos.txt
            //svkpk.txt
            //uzei.txt
            //vkol.txt
            //vkta.txt
            //vse.txt

            //merge schemas
            File firstSchemaFile = new File("src/main/resources/schema/mzk_(1,3,4)_and_14_libs/anakon_test_schema.json");
            File secondSchemaFile = new File("src/main/resources/schema/mzk_2025_09_08/schema_from_es.json");

            HashMap<String, Object> firstSchema =
                    new ObjectMapper().readValue(firstSchemaFile, HashMap.class);
            HashMap<String, Object> secondSchema =
                    new ObjectMapper().readValue(secondSchemaFile, HashMap.class);

            HashMap<String, Object> mergedSchema = merge(firstSchema, secondSchema);
            ObjectMapper mapper = new ObjectMapper();
            mapper.writerWithDefaultPrettyPrinter().writeValue(new File("src/main/resources/schema/merged/merge.json"), mergedSchema);


            //File schemaIn = new File(homeDir + "/TrineraProjects/Anakon/anakon-data-importer/src/main/resources/schema/anakon_test_schema.json");
            //File schemaOut = new File(homeDir + "/TrineraProjects/Anakon/anakon-data-importer/src/main/resources/schema/anakon_test_schema_enhanced.json");
            //File schemaIn = new File(homeDir + "/TrineraProjects/Anakon/anakon-data-importer/src/main/resources/schema/mzk_(1,3,4)_and_14_libs/anakon_test_schema.json");
            //File schemaOut = new File(homeDir + "/TrineraProjects/Anakon/anakon-data-importer/src/main/resources/schema/mzk_(1,3,4)_and_14_libs/anakon_test_schema_enhanced.json");
            String schemaPath = "/TrineraProjects/Anakon/anakon-data-importer/src/main/resources/schema/";
            /*File schemaIn = new File(homeDir + schemaPath + "mzk_vsechno_a_14_libs/anakon_test_schema.json");
            File schemaOut = new File(homeDir + schemaPath + "mzk_vsechno_a_14_libs/anakon_test_schema_enhanced.json");*/
            File schemaIn = new File(homeDir + schemaPath + "mzk_2025_09_08/schema_from_es_final.json");
            File schemaOut = new File(homeDir + schemaPath + "mzk_2025_09_08/schema_from_es_final_enhanced.json");
            buildNewSchema(schemaIn, schemaOut);
            //initIndex(es, schemaOut);
        } finally {
            if (es != null) {
                es.close();
            }
            // Print the end time and the duration
            ZonedDateTime now = ZonedDateTime.now();
            System.out.println("End time: " + now.format(datetimeIsoFormatter));
            Duration duration = Duration.between(start, now);
            long hours = duration.toHours();
            long minutes = duration.toMinutesPart();
            long seconds = duration.toSecondsPart();
            System.out.println("Duration: " + hours + " hours, " + minutes + " minutes, " + seconds + " seconds");
        }
    }

    private static void splitM21bFile(String filename, int maxRecordsInOneFile) throws IOException {
        MarcFileSplitter splitter = new MarcFileSplitter();
        File dir = new File(M21B_INPUT_FILE_DIR);
        File inputFile = new File(dir, filename);
        System.out.println("Splitting file " + inputFile.getAbsolutePath());
        splitter.splitLargeMarcBinaryFile(inputFile, dir, maxRecordsInOneFile);
    }

    private static void buildNewSchema(File schemaIn, File schemaOut) {
        //load JSON file from schemaIn
        JSONObject jsonObject = FileUtils.readJsonFromFile(schemaIn);
        //update JSON
        JSONObject properties = jsonObject.getJSONObject("mappings").getJSONObject("properties");
        properties.keySet().forEach(fieldKey -> {
            JSONObject field = properties.getJSONObject(fieldKey);
            //1. set datafields to nested
            if (fieldKey.startsWith("df_")) {
                field.put("type", "nested");
            }
            //2. remove .keyword version for field-properties (subfields) *_full
            if (field.has("properties")) {
                field.getJSONObject("properties").keySet().forEach(propertyKey -> {
                    JSONObject property = field.getJSONObject("properties").getJSONObject(propertyKey);
                    if (propertyKey.endsWith("_full")) {
                        property.remove("fields");
                    }
                });
            }
        });

        //write JSON to schemaOut
        FileUtils.writeJsonToFile(jsonObject, schemaOut, true);
    }

    private static void initIndex(ElasticHelper es, File schemaFile) throws IOException {
        try {
            es.deleteIndex();
        } catch (IOException e) {
            System.out.println("Index not found, skipping deletion");
        }
        JSONObject schema = FileUtils.readJsonFromFile(schemaFile);
        JSONObject settings = new JSONObject();
        settings.put("index.mapping.nested_fields.limit", 5000);
        settings.put("index.mapping.total_fields.limit", 5000);
        schema.put("settings", settings);
        es.initIndex(schema);
    }

    private static void countM21bRecords(String fileInDirName) throws FileNotFoundException {
        File file = new File(M21B_INPUT_FILE_DIR + fileInDirName);
        logger.info("Counting Marc21 records from binary file " + file.getName());
        Marc21BinaryFormatFileHandler parser = new Marc21BinaryFormatFileHandler();
        parser.countRecords(file);
    }

    private static void countM21tRecords(String fileInDirName) throws FileNotFoundException {
        String filename = M21T_INPUT_FILE_DIR + fileInDirName;
        logger.info("Counting Marc21 records from text file " + filename);

        //read file line by line
        int recordCounter = 0;
        BufferedReader reader;

        try {
            reader = new BufferedReader(new FileReader(filename));
            String line = reader.readLine();
            while (line != null) {
                if (line.trim().startsWith("LDR")) {
                    recordCounter++;
                }
                line = reader.readLine();
                if (recordCounter % 1000 == 0) {
                    System.out.println("Processed " + recordCounter + " records");
                }
            }
            reader.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        System.out.println("Processed " + recordCounter + " records in total");
    }

    private static void processM21bFile(ElasticHelper es, String fileInDirName, String libraryId, String alephBase) throws IOException {
        System.out.println();
        File file = new File(M21B_INPUT_FILE_DIR + fileInDirName);
        System.out.println("Processing Marc21 records from binary file " + fileInDirName);
        //Marc21Parser parser = new Marc21Parser();
        //Marc21ParserBak parser = new Marc21ParserBak();
        Marc21BinaryFormatFileHandler parser = new Marc21BinaryFormatFileHandler();
        try {
            //System.out.println("Records in file: " + parser.countRecords(filename));
            int maxRecords = MAX_RECORDS_PER_FILE;
            List<org.marc4j.marc.Record> records = parser.parseFileAndReturnAtMostXRecords(file, maxRecords);
            int counter = 0;
            System.out.println("Records in total: " + records.size());
            for (org.marc4j.marc.Record record : records) {
                if (!INDEX_RECORDS) {
                    System.out.println("INDEXING DISABLED: ignoring record #" + counter);
                    System.out.println(record.toString());
                } else if (counter < JUMP_OVER_FIRST_N_RECORDS) {
                    //System.out.println("Skipping record #" + counter);
                } else {
                    indexRecord(es, record, libraryId, alephBase, file.getName());
                }
                counter++;
                if (counter % PRINT_EVERY == 0) {
                    System.out.println("Processed " + counter + " records");
                    printElapsedTime();
                }
            }
            System.out.println("Processed " + counter + " records");
            printElapsedTime();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void processM21tFile(ElasticHelper es, String fileInDirName, String libraryId) {
        String defaultAlephBase = libraryId.toUpperCase() + "01";
        processM21tFile(es, fileInDirName, libraryId, defaultAlephBase);
    }

    private static void processM21tFile(ElasticHelper es, String fileInDirName, String libraryId, String alephBase) {
        String txtFileName = M21T_INPUT_FILE_DIR + fileInDirName;
        logger.info("Processing Marc21 records from text file " + txtFileName);

        MarcTxtToMarcXmlConvertor convertor = new MarcTxtToMarcXmlConvertor();
        File txtFile = new File(txtFileName);
        File xmlFile = new File(txtFileName + ".xml");
        /*if (xmlFile.exists()) {
            xmlFile.delete();
        }*/
        if (!xmlFile.exists()) {
            convertor.convert(txtFile, xmlFile);
        }
        Marc21XmlFormatFileHandler parser = new Marc21XmlFormatFileHandler();
        try {
            int maxRecords = MAX_RECORDS_PER_FILE;
            List<org.marc4j.marc.Record> records = parser.parseFileAndReturnAtMostXRecords(xmlFile, maxRecords);
            int counter = 0;
            logger.info("Records in total: " + records.size());
            for (org.marc4j.marc.Record record : records) {
                if (!INDEX_RECORDS) {
                    logger.info("INDEXING DISABLED: ignoring record #" + counter);
                } else if (counter < JUMP_OVER_FIRST_N_RECORDS) {
                    //System.out.println("Skipping record #" + counter);
                } else {
                    indexRecord(es, record, libraryId, alephBase, fileInDirName);
                }
                counter++;
                if (counter % PRINT_EVERY == 0) {
                    logger.info("Processed " + counter + " records");
                    printElapsedTime();
                }
            }
            logger.info("Processed " + counter + " records");
            printElapsedTime();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void printElapsedTime() {
        long finish = System.currentTimeMillis();
        long timeElapsed = finish - start;

        // Calculate the hours, minutes, and seconds
        long hours = timeElapsed / (1000 * 60 * 60);
        long minutes = (timeElapsed / (1000 * 60)) % 60;
        long seconds = (timeElapsed / 1000) % 60;

        // Format the output as "HH:mm:ss"
        String formatted = String.format("%02d:%02d:%02d", hours, minutes, seconds);
        logger.info("Duration: " + formatted);
    }

    private static void indexRecord(ElasticHelper es, Record record, String libraryId, String alephBase, String srcFileName) {
        //System.out.println(record.toString());
        JSONObject indexDoc = new JSONObject();
        //library id (MZK, NKP, KFBZ, ...)
        indexDoc.put("library", libraryId);
        //ALEPH base (MZK01, MZK03, MZK04)
        indexDoc.put("base", alephBase);
        //import input file
        indexDoc.put("_import_src_file", srcFileName);
        //import timestamp
        indexDoc.put("_import_timestamp", ZonedDateTime.now().format(datetimeIsoFormatter));
        //leader
        String leader = record.getLeader().marshal();
        indexDoc.put("leader", leader);
        //control fields
        record.getControlFields().forEach(controlField -> {
            ShortenedField shortened = shorten(controlField.getData());
            if (shortened != null) {
                indexDoc.put("cf_" + controlField.getTag(), shortened.getShortened());
                if (shortened.wasShortened()) {
                    indexDoc.put("cf_" + controlField.getTag() + "_full", shortened.getOriginal());
                }
            }
        });
        //data fields
        Map<String, JSONArray> dataFieldsByTag = new HashMap<>();
        record.getDataFields().forEach(dataField -> {
            String tag = dataField.getTag();
            JSONArray dfValues = dataFieldsByTag.get(tag);
            if (dfValues == null) {
                dfValues = new JSONArray();
                dataFieldsByTag.put(tag, dfValues);
            }
            JSONObject dfValue = new JSONObject();
            dataField.getSubfields().forEach(subfield -> {
                char subfieldCode = subfield.getCode();
                if (!Character.isAlphabetic(subfieldCode) && !Character.isDigit(subfieldCode)) {
                    System.err.println("Invalid subfield code: '" + subfieldCode + "'" + " for tag " + tag + ", ignoring");
                    System.err.println("Record: " + record.toString());
                    return;
                }
                String subfieldData = subfield.getData();
                ShortenedField shortened = shorten(subfieldData);
                if (shortened != null) {
                    dfValue.put("" + subfieldCode, shortened.getShortened());
                    if (shortened.wasShortened()) {
                        dfValue.put("" + subfieldCode + "_full", shortened.getOriginal());
                    }
                }
            });
            char indicator1 = dataField.getIndicator1();
            if (indicator1 != ' ') {
                dfValue.put("ind_1", "_" + indicator1);
            }
            char indicator2 = dataField.getIndicator2();
            if (indicator2 != ' ') {
                dfValue.put("ind_2", "_" + indicator2);
            }
            dfValues.put(dfValue);
        });
        dataFieldsByTag.forEach((tag, values) -> {
            indexDoc.put("df_" + tag, values);
        });
        //indicators

        try {
           /* String cf001 = indexDoc.getString("cf_001");
            if ("000000117".equals(cf001)) {
                System.out.println(indexDoc.toString(2));
            }*/
            //System.out.println(cf001);
            //System.out.println(indexDoc.toString(2));
            es.indexDoc(indexDoc);
        } catch (IOException e) {
            if (indexDoc != null) {
                System.out.println("Error indexing record:");
                System.out.println(indexDoc.toString(2));
            }
            //} catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }

    private static ShortenedField shorten(String data) {
        return FieldUtils.shortenFieldOver256(data);
    }

    private static HashMap<String, Object> merge(HashMap<String, Object> map1, HashMap<String, Object> map2) {
        HashMap<String, Object> merged = new HashMap<>(map1);
        for (String key : map2.keySet()) {
            if (!merged.containsKey(key)) {
                merged.put(key, map2.get(key));
            } else if (!map2.get(key).equals(merged.get(key))) {
                if (merged.get(key) instanceof HashMap) {
                    merged.replace(key, merge((HashMap<String, Object>) merged.get(key), (HashMap<String, Object>) map2.get(key)));
                }
            }
        }
        return merged;
    }
}