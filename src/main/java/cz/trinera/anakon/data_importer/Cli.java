package cz.trinera.anakon.data_importer;

import cz.trinera.anakon.data_importer.marc21.MarcFileSplitter;
import org.apache.commons.cli.*;

import java.io.File;
import java.io.IOException;

public class Cli {

    private static final String OPT_ACTION = "action";
    private static final String OPT_CONFIG_FILE = "config_file";
    private static final String OPT_INPUT_FILE = "input_file";
    private static final String OUTPUT_DIR = "output_dir";

    private static final String ACTION_SPLIT_M21B_FILE = "split_m21b_file";
    private static final String ACTION_PROCESS_M21B_FILES = "process_m21b_files";

    public static void main(String[] args) throws Exception {

        Options options = new Options();

        //Define mandatory 'action' option
        Option optAction = new Option("a", OPT_ACTION, true, "Action to perform: " + ACTION_SPLIT_M21B_FILE + ", or " + ACTION_PROCESS_M21B_FILES);
        optAction.setRequired(true);
        options.addOption(optAction);

        // Define optional 'config' option
        Option optConfig = new Option("c", OPT_CONFIG_FILE, true, "Configuration file (config.properties)");
        optConfig.setRequired(false);
        options.addOption(optConfig);

        // Define optional 'input file' option
        Option optInputFile = new Option("i", OPT_INPUT_FILE, true, "Input file (for actions that require it)");
        optInputFile.setRequired(false);
        options.addOption(optInputFile);

        // Define optional 'output dir' option
        Option optOutputDir = new Option("o", OUTPUT_DIR, true, "Output directory (for actions that require it)");
        optOutputDir.setRequired(false);
        options.addOption(optOutputDir);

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
        String action = cmd.getOptionValue(OPT_ACTION);
        switch (action) {
            case ACTION_SPLIT_M21B_FILE:
                if (!cmd.hasOption(OPT_INPUT_FILE) || !cmd.hasOption(OUTPUT_DIR)) {
                    System.out.println("For action " + ACTION_SPLIT_M21B_FILE + ", both options " + OPT_INPUT_FILE + " and " + OUTPUT_DIR + " are required.");
                    formatter.printHelp(buildCmdHelp(), options);
                    System.exit(1);
                }
                String inputFilePath = cmd.getOptionValue(OPT_INPUT_FILE);
                String outputDirPath = cmd.getOptionValue(OUTPUT_DIR);
                splitM21bFile(inputFilePath, outputDirPath);
                break;
            case ACTION_PROCESS_M21B_FILES:
                System.out.println("Action: " + ACTION_PROCESS_M21B_FILES);
                //M21bFilesProcessor processor = new M21bFilesProcessor();
                //processor.processFiles();
                break;
            default:
                System.out.println("Unknown action: " + action);
                formatter.printHelp(buildCmdHelp(), options);
                System.exit(1);
        }


        //String configFilePath = cmd.getOptionValue(OPT_CONFIG_FILE);
        //System.out.println("Config file: " + configFilePath);

        //System.out.println("Initializing configuration...");
        //Config.init(new File(configFilePath));

    }

    private static void splitM21bFile(String inputFilePath, String outputDirPath) throws IOException {
        System.out.println("Splitting M21b file...");
        System.out.println("Input file: " + inputFilePath);
        System.out.println("Output directory: " + outputDirPath);
        int maxRecordsInOneFile = 50000;
        System.out.println("Max records in one file: " + maxRecordsInOneFile);

        File inputFile = new File(inputFilePath);
        if (!inputFile.exists()) {
            throw new RuntimeException("Input file does not exist: " + inputFile.getAbsolutePath());
        }
        if (!inputFile.canRead()) {
            throw new RuntimeException("Cannot read input file: " + inputFile.getAbsolutePath());
        }
        File dir = new File(outputDirPath);
        if (!dir.exists()) {
            throw new RuntimeException("Output directory does not exist: " + dir.getAbsolutePath());
        }
        if (!dir.isDirectory()) {
            throw new RuntimeException("Output directory is not a directory: " + dir.getAbsolutePath());
        }
        if (!dir.canWrite()) {
            throw new RuntimeException("Cannot write to output directory: " + dir.getAbsolutePath());
        }
        MarcFileSplitter splitter = new MarcFileSplitter();
        splitter.splitLargeMarcBinaryFile(inputFile, dir, maxRecordsInOneFile);
    }

    private static String buildCmdHelp() {
        return "java -jar anakon-data-importer-VERSION.jar";
        //TODO: popsat actions
    }

}
