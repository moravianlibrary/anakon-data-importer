package cz.trinera.anakon.data_importer.es;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class EsConfig {

    private final String protocol;
    private final String domain;
    private final int port;
    private final String login;
    private final String password;

    private final String index;

    public EsConfig(File propertiesFile) throws IOException {
        InputStream input = new FileInputStream(propertiesFile);
        Properties prop = new Properties();
        prop.load(input);
        this.protocol = prop.getProperty("es.protocol");
        this.domain = prop.getProperty("es.domain");
        this.port = Integer.valueOf(prop.getProperty("es.port"));
        this.login = prop.getProperty("es.login");
        this.password = prop.getProperty("es.password");
        this.index = prop.getProperty("es.index");
    }

    String getProtocol() {
        return this.protocol;
    }

    String getDomain() {
        return this.domain;
    }

    int getPort() {
        return this.port;
    }

    String getIndex() {
        return index;
    }

    String getLogin() {
        return this.login;
    }

    String getPassword() {
        return this.password;
    }

}
