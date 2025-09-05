package cz.trinera.anakon.data_importer;

import cz.trinera.anakon.data_importer.marc21.MarcFileSplitter;
import org.apache.commons.cli.*;

import java.io.File;
import java.io.IOException;

public class Cli {

    private static final String OPT_ACTION = "action";
    private static final String OPT_CONFIG_FILE = "config_file";
    private static final String OPT_INPUT_FILE_OR_DIR = "input_file_or_dir";
    private static final String OUTPUT_DIR = "output_dir";
    private static final String OPT_DRY_RUN = "dry_run";

    private static final String ACTION_SPLIT_M21B_FILE = "split_m21b_file";
    private static final String ACTION_PROCESS_M21B_FILE = "process_m21b_file";
    private static final String ACTION_PROCESS_M21B_FILES_IN_DIR = "process_m21b_files_in_dir";

    public static void main(String[] args) throws Exception {

        Options options = new Options();

        //Define mandatory 'action' option
        Option optAction = new Option("a", OPT_ACTION, true, "Action to perform: " + ACTION_SPLIT_M21B_FILE + ", or " + ACTION_PROCESS_M21B_FILES_IN_DIR);
        optAction.setRequired(true);
        options.addOption(optAction);

        // Define optional 'config' option
        Option optConfig = new Option("c", OPT_CONFIG_FILE, true, "Configuration file (config.properties)");
        optConfig.setRequired(false);
        options.addOption(optConfig);

        // Define optional 'input file or dir' option
        Option optInputFileOrDir = new Option("i", OPT_INPUT_FILE_OR_DIR, true, "Input file (for actions " + ACTION_SPLIT_M21B_FILE + ", " + ACTION_PROCESS_M21B_FILE + ") or input directory (for action " + ACTION_PROCESS_M21B_FILES_IN_DIR + ")");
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
            case ACTION_SPLIT_M21B_FILE:
                if (!cmd.hasOption(OPT_INPUT_FILE_OR_DIR) || !cmd.hasOption(OUTPUT_DIR)) {
                    System.out.println("For action " + ACTION_SPLIT_M21B_FILE + ", both options " + OPT_INPUT_FILE_OR_DIR + " and " + OUTPUT_DIR + " are required.");
                    formatter.printHelp(buildCmdHelp(), options);
                    System.exit(1);
                }
                splitM21bFile(cmd.getOptionValue(OPT_INPUT_FILE_OR_DIR), cmd.getOptionValue(OUTPUT_DIR), dryRun);
                break;
            case ACTION_PROCESS_M21B_FILE:
                //TODO: manadatory configuration
                if (!cmd.hasOption(OPT_INPUT_FILE_OR_DIR)) {
                    System.out.println("For action " + ACTION_PROCESS_M21B_FILE + ", option " + OPT_INPUT_FILE_OR_DIR + " is required.");
                    formatter.printHelp(buildCmdHelp(), options);
                    System.exit(1);
                }
                processM21bFile(cmd.getOptionValue(OPT_INPUT_FILE_OR_DIR), dryRun);
                break;
            case ACTION_PROCESS_M21B_FILES_IN_DIR:
                //TODO: manadatory configuration
                if (!cmd.hasOption(OPT_INPUT_FILE_OR_DIR)) {
                    System.out.println("For action " + ACTION_PROCESS_M21B_FILES_IN_DIR + ", option " + OPT_INPUT_FILE_OR_DIR + " is required.");
                    formatter.printHelp(buildCmdHelp(), options);
                    System.exit(1);
                }
                processM21bFilesInDir(cmd.getOptionValue(OPT_INPUT_FILE_OR_DIR), dryRun);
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

    private static String buildCmdHelp() {
        return "java -jar anakon-data-importer-VERSION.jar";
        //TODO: popsat actions
    }

    private static void splitM21bFile(String inputFilePath, String outputDirPath, boolean dryRun) throws IOException {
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
        if (dryRun) {
            System.out.println("Dry run mode - no actual file splitting will be performed.");
            return;
        }
        MarcFileSplitter splitter = new MarcFileSplitter();
        splitter.splitLargeMarcBinaryFile(inputFile, dir, maxRecordsInOneFile);
    }

    private static void processM21bFile(String inputFilePath, boolean dryRun) {
        System.out.println("Processing single M21b file...");
        System.out.println("Input file: " + inputFilePath);
        if (dryRun) {
            System.out.println("Dry run mode - no actual data processing will be performed.");
            return;
        }
        //TODO: implement
        System.out.println("NOT IMPLEMENTED YET");
    }

    private static void processM21bFilesInDir(String inputDirPath, boolean dryRun) {
        System.out.println("Processing M21b files in directory...");
        System.out.println("Input directory: " + inputDirPath);
        if (dryRun) {
            System.out.println("Dry run mode - no actual data processing will be performed.");
            return;
        }
        //TODO: implement
        System.out.println("NOT IMPLEMENTED YET");
    }

}
