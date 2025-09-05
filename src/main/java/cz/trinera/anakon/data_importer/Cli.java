package cz.trinera.anakon.data_importer;

import org.apache.commons.cli.*;

import java.io.File;

public class Cli {

    private static final String OPT_ACTION = "action";
    private static final String OPT_CONFIG_FILE = "config_file";

    public static void main(String[] args) throws Exception {

        Options options = new Options();

        // Define mandatory 'config' option
        Option optConfig = new Option("c", OPT_CONFIG_FILE, true, "Configuration file (config.properties)");
        optConfig.setRequired(true);
        options.addOption(optConfig);

        // Parse command line arguments
        CommandLineParser parser = new DefaultParser();
        HelpFormatter formatter = new HelpFormatter();
        CommandLine cmd;

        try {
            cmd = parser.parse(options, args);
        } catch (ParseException e) {
            System.out.println(e.getMessage());
            formatter.printHelp("java -jar anakon-data-importer-VERSION.jar", options);
            System.exit(1);
            return;
        }

        String configFilePath = cmd.getOptionValue(OPT_CONFIG_FILE);
        System.out.println("Config file: " + configFilePath);

        //System.out.println("Initializing configuration...");
        //Config.init(new File(configFilePath));

        //run();

    }

}
