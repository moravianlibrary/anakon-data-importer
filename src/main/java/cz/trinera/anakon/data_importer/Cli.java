package cz.trinera.anakon.data_importer;

import cz.trinera.anakon.data_importer.es.ElasticHelper;
import cz.trinera.anakon.data_importer.marc21.MarcFileSplitter;
import org.apache.commons.cli.*;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;

import static cz.trinera.anakon.data_importer.FileUtils.*;

public class Cli {

    private static final String OPT_ACTION = "action";
    private static final String OPT_CONFIG_FILE = "config_file";
    private static final String OPT_INPUT_FILE_OR_DIR = "input_file_or_dir";
    private static final String OUTPUT_DIR = "output_dir";
    private static final String OPT_DRY_RUN = "dry_run";
    private static final String OPT_LIBRARY_ID = "library_id";

    private static final String ACTION_HELP = "help";
    private static final String ACTION_SPLIT_M21B_FILE = "split_m21b_file";
    private static final String ACTION_PROCESS_M21B_FILE = "process_m21b_file";
    private static final String ACTION_PROCESS_M21B_FILES_IN_DIR = "process_m21b_files_in_dir";
    private static final String ACTION_INIT_ES_INDEX = "init_es_index";

    public static void main(String[] args) throws Exception {

        Options options = new Options();

        //Define mandatory 'action' option
        Option optAction = new Option("a", OPT_ACTION, true, "Action to perform: " + ACTION_SPLIT_M21B_FILE + ", or " + ACTION_PROCESS_M21B_FILES_IN_DIR);
        optAction.setRequired(true);
        options.addOption(optAction);

        // Define optional 'config file' option
        Option optConfig = new Option("c", OPT_CONFIG_FILE, true, "Configuration file (config.properties) for actions that access Elasticsearch: " + ACTION_PROCESS_M21B_FILE + ", " + ACTION_PROCESS_M21B_FILES_IN_DIR + ", " + ACTION_INIT_ES_INDEX);
        optConfig.setRequired(false);
        options.addOption(optConfig);

        // Define optional 'input file or dir' option
        Option optInputFileOrDir = new Option("i", OPT_INPUT_FILE_OR_DIR, true, "Input file (for actions " + ACTION_SPLIT_M21B_FILE + ", " + ACTION_PROCESS_M21B_FILE + ", " + ACTION_INIT_ES_INDEX + ") or input directory (for action " + ACTION_PROCESS_M21B_FILES_IN_DIR + ")");
        optInputFileOrDir.setRequired(false);
        options.addOption(optInputFileOrDir);

        // Define optional 'output dir' option
        Option optOutputDir = new Option("o", OUTPUT_DIR, true, "Output directory (for action " + ACTION_SPLIT_M21B_FILE + ")");
        optOutputDir.setRequired(false);
        options.addOption(optOutputDir);

        // Define optional 'dry run' option
        Option optDryRun = new Option("d", OPT_DRY_RUN, false, "Dry run mode (no actual changes to the data will be made)");
        optDryRun.setRequired(false);
        options.addOption(optDryRun);

        // Define optional 'library id' option
        Option optLibraryId = new Option("l", OPT_LIBRARY_ID, true, "Library ID (for actions " + ACTION_PROCESS_M21B_FILE + ", " + ACTION_PROCESS_M21B_FILES_IN_DIR + ")");
        optLibraryId.setRequired(false);
        options.addOption(optLibraryId);

        // Parse command line arguments
        CommandLineParser parser = new DefaultParser();
        HelpFormatter formatter = new HelpFormatter();
        CommandLine cmd;

        try {
            cmd = parser.parse(options, args);
        } catch (ParseException e) {
            System.out.println(e.getMessage());
            formatter.printHelp(buildCmdHelp(), options);
            System.exit(1);
            return;
        }

        boolean dryRun = cmd.hasOption(OPT_DRY_RUN);
        String action = cmd.getOptionValue(OPT_ACTION);
        switch (action) {
            case ACTION_HELP:
                formatter.printHelp(buildCmdHelp(), options);
                System.exit(0);
                break;
            case ACTION_SPLIT_M21B_FILE:
                if (!cmd.hasOption(OPT_INPUT_FILE_OR_DIR) || !cmd.hasOption(OUTPUT_DIR)) {
                    System.out.println("For action " + ACTION_SPLIT_M21B_FILE + ", both options " + OPT_INPUT_FILE_OR_DIR + " and " + OUTPUT_DIR + " are required.");
                    formatter.printHelp(buildCmdHelp(), options);
                    System.exit(1);
                }
                splitM21bFile(dryRun, cmd.getOptionValue(OPT_INPUT_FILE_OR_DIR), cmd.getOptionValue(OUTPUT_DIR));
                break;
            case ACTION_PROCESS_M21B_FILE:
                if (!cmd.hasOption(OPT_INPUT_FILE_OR_DIR)) {
                    System.out.println("For action " + ACTION_PROCESS_M21B_FILE + ", option " + OPT_INPUT_FILE_OR_DIR + " is required.");
                    formatter.printHelp(buildCmdHelp(), options);
                    System.exit(1);
                }
                if (!cmd.hasOption(OPT_LIBRARY_ID)) {
                    System.out.println("For action " + ACTION_PROCESS_M21B_FILE + ", option " + OPT_LIBRARY_ID + " is required.");
                    formatter.printHelp(buildCmdHelp(), options);
                    System.exit(1);
                }
                if (!cmd.hasOption(OPT_CONFIG_FILE)) {
                    System.out.println("For action " + ACTION_PROCESS_M21B_FILE + ", option " + OPT_CONFIG_FILE + " is required.");
                    formatter.printHelp(buildCmdHelp(), options);
                    System.exit(1);
                }
                processM21bFile(dryRun, cmd.getOptionValue(OPT_INPUT_FILE_OR_DIR), cmd.getOptionValue(OPT_LIBRARY_ID), cmd.getOptionValue(OPT_CONFIG_FILE));
                break;
            case ACTION_PROCESS_M21B_FILES_IN_DIR:
                if (!cmd.hasOption(OPT_INPUT_FILE_OR_DIR)) {
                    System.out.println("For action " + ACTION_PROCESS_M21B_FILES_IN_DIR + ", option " + OPT_INPUT_FILE_OR_DIR + " is required.");
                    formatter.printHelp(buildCmdHelp(), options);
                    System.exit(1);
                }
                if (!cmd.hasOption(OPT_LIBRARY_ID)) {
                    System.out.println("For action " + ACTION_PROCESS_M21B_FILES_IN_DIR + ", option " + OPT_LIBRARY_ID + " is required.");
                    formatter.printHelp(buildCmdHelp(), options);
                    System.exit(1);
                }
                if (!cmd.hasOption(OPT_CONFIG_FILE)) {
                    System.out.println("For action " + ACTION_PROCESS_M21B_FILES_IN_DIR + ", option " + OPT_CONFIG_FILE + " is required.");
                    formatter.printHelp(buildCmdHelp(), options);
                    System.exit(1);
                }
                processM21bFilesInDir(dryRun, cmd.getOptionValue(OPT_INPUT_FILE_OR_DIR), cmd.getOptionValue(OPT_LIBRARY_ID), cmd.getOptionValue(OPT_CONFIG_FILE));
                break;
            case ACTION_INIT_ES_INDEX:
                if (!cmd.hasOption(OPT_CONFIG_FILE)) {
                    System.out.println("For action " + ACTION_INIT_ES_INDEX + ", option " + OPT_CONFIG_FILE + " is required.");
                    formatter.printHelp(buildCmdHelp(), options);
                    System.exit(1);
                }
                if (!cmd.hasOption(OPT_INPUT_FILE_OR_DIR)) {
                    System.out.println("For action " + ACTION_INIT_ES_INDEX + ", option " + OPT_INPUT_FILE_OR_DIR + " (path to JSON mapping file) is required.");
                    formatter.printHelp(buildCmdHelp(), options);
                    System.exit(1);
                }
                initIndex(dryRun, cmd.getOptionValue(OPT_CONFIG_FILE), cmd.getOptionValue(OPT_INPUT_FILE_OR_DIR));
                break;
            default:
                System.out.println("Unknown action: " + action);
                formatter.printHelp(buildCmdHelp(), options);
                System.exit(1);
        }
    }

    private static String buildCmdHelp() {
        return "java -jar anakon-data-importer-VERSION.jar";
    }

    private static void splitM21bFile(boolean dryRun, String inputFilePath, String outputDirPath) throws IOException {
        System.out.println("Splitting M21b file...");
        System.out.println("Input file: " + inputFilePath);
        System.out.println("Output directory: " + outputDirPath);
        int maxRecordsInOneFile = 50000;
        System.out.println("Max records in one file: " + maxRecordsInOneFile);
        File inputFile = new File(inputFilePath);
        checkExistingReadableFile(inputFile);
        File outputDir = new File(outputDirPath);
        checkExistingWritableDir(outputDir);
        if (dryRun) {
            System.out.println("Dry run mode - no actual file splitting will be performed.");
            return;
        }
        MarcFileSplitter splitter = new MarcFileSplitter();
        splitter.splitLargeMarcBinaryFile(inputFile, outputDir, maxRecordsInOneFile);
    }

    private static void processM21bFile(boolean dryRun, String inputFilePath, String libraryId, String configFilePath) throws IOException {
        System.out.println("Processing single M21b file...");
        System.out.println("Library ID: " + libraryId);
        System.out.println("Config file: " + configFilePath);
        System.out.println("Input file: " + inputFilePath);
        //input file
        File inputFile = new File(inputFilePath);
        checkExistingReadableFile(inputFile);
        if (!inputFile.getName().matches("^[A-Za-z0-9_\\-]+\\.m21$")) {
            throw new RuntimeException("Input file name must be in the format {ALEPH_BASE}.m21, e.g. mzk01.m21");
        }
        String base = inputFile.getName().split("\\.")[0].toUpperCase();
        //config file
        File configFile = new File(configFilePath);
        checkExistingReadableFile(configFile);
        ElasticHelper es = new ElasticHelper(configFile);
        try {
            MarcIndexer indexer = new MarcIndexer(es);
            if (!dryRun) {
                indexer.processM21bFile(inputFile, libraryId, base);
            } else {
                System.out.println("Dry run mode - no actual data processing will be performed.");
            }
        } finally {
            es.close();
        }
    }

    private static void processM21bFilesInDir(boolean dryRun, String inputDirPath, String libraryId, String configFilePath) throws IOException {
        System.out.println("Processing M21b files in directory...");
        System.out.println("Library ID: " + libraryId);
        System.out.println("Input directory: " + inputDirPath);
        //config file
        File configFile = new File(configFilePath);
        checkExistingReadableFile(configFile);
        ElasticHelper es = new ElasticHelper(configFile);
        //input dir
        File inputDir = new File(inputDirPath);
        checkExistingReadableDir(inputDir);
        File[] files = inputDir.listFiles((dir, name) -> name.matches("^[A-Za-z0-9_\\-]+\\.[A-Za-z0-9_\\-]+\\.m21$"));
        if (files == null || files.length == 0) {
            throw new RuntimeException("No M21b files found in directory: " + inputDirPath);
        }
        try {
            MarcIndexer indexer = new MarcIndexer(es);
            for (File file : files) {
                String alephBase = file.getName().split("\\.")[0].toUpperCase();
                if (!dryRun) {
                    indexer.processM21bFile(file, libraryId, alephBase);
                } else {
                    System.out.println("Dry run mode - no actual data processing will be performed.");
                }
            }
        } finally {
            es.close();
        }
    }

    private static void initIndex(boolean dryRun, String configFilePath, String schemaFilePath) throws IOException {
        System.out.println("Initializing Elasticsearch index...");
        System.out.println("Config file: " + configFilePath);
        System.out.println("Schema file: " + schemaFilePath);
        //config file
        File configFile = new File(configFilePath);
        checkExistingReadableFile(configFile);
        ElasticHelper es = new ElasticHelper(configFile);
        System.out.println("Elasticsearch index: " + es.getIndexName());
        //schema file
        File schemaFile = new File(schemaFilePath);
        checkExistingReadableFile(schemaFile);
        try {
            if (!dryRun) {
                try {
                    es.deleteIndex();
                } catch (IOException e) {
                    System.out.println("Index not found, skipping deletion");
                }
                JSONObject schema = FileUtils.readJsonFromFile(schemaFile);
                JSONObject settings = new JSONObject();
                settings.put("index.mapping.nested_fields.limit", 10000);
                settings.put("index.mapping.total_fields.limit", 10000);
                settings.put("index.max_result_window", 50000);
                schema.put("settings", settings);
                es.initIndex(schema);
            } else {
                System.out.println("Dry run mode - no actual index initialization will be performed.");
            }
        } finally {
            es.close();
        }
    }

}
