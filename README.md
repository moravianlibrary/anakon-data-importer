# Anakon Data Importer

Anakon DTD Importer is a Java-based application for harvesting Aleph's export in Marc21 formats and importing them into Elasticsearch used by Anakon.
It requires a Java 11 runtime environment and is built using Gradle.


## Run
To run the project, you can use the following command:

```shell
./gradlew run --args="COMAND_LINE_ARGUMENTS"

#Splitting M21B file into separate records in binary format
./gradlew run --args="--action split_m21b_file --input_file_or_dir /path/to/mzk04.m21 --output_dir /path/to/splitted/data/dir"

#Importing records from single binary file into Elasticsearch
./gradlew run --args="--action process_m21b_file --library_id mzk --input_file_or_dir /path/to/mzk04.m21 --config_file ./config.properties"

#Importing records from directory with binary files into Elasticsearch
./gradlew run --args="--action process_m21b_files_in_dir --library_id mzk --input_file_or_dir /path/to/splitted/data/dir --config_file ./config.properties"

#Initialize Elasticsearch index (including schema from JSON schema file)
./gradlew run --args="--action init_es_index --input_file_or_dir ./schema.json --config_file ./config.properties"

#Print help
./gradlew run --args="--action help"

```

## Build & Run
### Building the Project
To build the project, you can use the following command:
```shell
./gradlew clean build
```

### Running from the built JAR
After building the project, you can run the generated JAR file using the following command:
```shell
java -jar build/libs/anakon-data-importer-VERSION.jar --action <action>
```
Replace `VERSION` with the actual version number of the built JAR file. And include action and other paramethers. For example:

```
➜  anakon-data-importer git:(main) ✗ java -jar build/libs/anakon-data-importer-1.3.0.jar --action help
usage: java -jar anakon-data-importer-VERSION.jar
 -a,--action <arg>              Action to perform: split_m21b_file, or
                                process_m21b_files_in_dir
 -c,--config_file <arg>         Configuration file (config.properties) for
                                actions that access Elasticsearch:
                                process_m21b_file,
                                process_m21b_files_in_dir, init_es_index
 -d,--dry_run                   Dry run mode (no actual changes to the
                                data will be made)
 -i,--input_file_or_dir <arg>   Input file (for actions split_m21b_file,
                                process_m21b_file, init_es_index) or input
                                directory (for action
                                process_m21b_files_in_dir)
 -l,--library_id <arg>          Library ID (for actions process_m21b_file,
                                process_m21b_files_in_dir)
 -o,--output_dir <arg>          Output directory (for action
                                split_m21b_file)


```
