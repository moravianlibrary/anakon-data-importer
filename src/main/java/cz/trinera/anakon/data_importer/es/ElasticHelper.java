package cz.trinera.anakon.data_importer.es;

import org.apache.http.HttpHost;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.client.CredentialsProvider;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.apache.http.util.EntityUtils;
import org.elasticsearch.client.Request;
import org.elasticsearch.client.Response;
import org.elasticsearch.client.ResponseException;
import org.elasticsearch.client.RestClient;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Logger;

public class ElasticHelper {

    Logger logger = Logger.getLogger(ElasticHelper.class.getName());

    private final String indexName;
    private final EsConfig esConfig;
    private final CredentialsProvider credentialsProvider;
    private final RestClient restClient;

    public ElasticHelper(File esConfig) throws IOException {
        this.esConfig = new EsConfig(esConfig);
        this.indexName = this.esConfig.getIndex();
        this.credentialsProvider = new BasicCredentialsProvider();
        this.credentialsProvider.setCredentials(AuthScope.ANY, new UsernamePasswordCredentials(this.esConfig.getLogin(), this.esConfig.getPassword()));
        this.restClient = buildRestClient(this.esConfig, this.credentialsProvider);
    }


    private static RestClient buildRestClient(EsConfig esConfig, CredentialsProvider credentialsProvider) throws IOException {
        //String fingerprint = "<certificate fingerprint>";
/*
        SSLContext sslContext = TransportUtils.sslContextFromCaFingerprint(fingerprint);

        BasicCredentialsProvider credsProv = new BasicCredentialsProvider();
        credsProv.setCredentials(
                AuthScope.ANY, new UsernamePasswordCredentials(login, password)
        );*/
        //TODO: enable this for elastic 8
       /* //String fingerprint = "01:23:45:67:89:AB:CD:EF:01:23:45:67:89:AB:CD:EF:01:23:45:67";
        String fingerprint = "86a362d9d9f60838d123e30d7691c14788b92024a6faac0826942b437ae4e9e1";
        //byte[] certFingerprint = hexStringToByteArray(fingerprint.replace(":", ""));
        byte[] certFingerprint = hexStringToByteArray(fingerprint.toUpperCase());

        try {
            X509TrustManager trustManager = new FingerprintBasedTrustManager(certFingerprint);
            SSLContext sslContext = SSLContext.getInstance("TLS");
            sslContext.init(null, new TrustManager[]{trustManager}, null);

            return RestClient.builder(new HttpHost(esConfig.getDomain(), esConfig.getPort(), esConfig.getProtocol()))
                    .setHttpClientConfigCallback(httpClientBuilder -> httpClientBuilder
                            .setDefaultCredentialsProvider(credentialsProvider)
                            .setSSLContext(sslContext)
                    )
                    .build();
        } catch (NoSuchAlgorithmException | KeyManagementException e) {
            throw new IOException(e);
        }*/

        return RestClient.builder(new HttpHost(esConfig.getDomain(), esConfig.getPort(), esConfig.getProtocol())).setHttpClientConfigCallback(httpClientBuilder -> httpClientBuilder.setDefaultCredentialsProvider(credentialsProvider)).build();


    }


    // helper method to convert a hexadecimal string to a byte array
    public static byte[] hexStringToByteArray(String hex) {
        int len = hex.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) ((Character.digit(hex.charAt(i), 16) << 4)
                    + Character.digit(hex.charAt(i + 1), 16));
        }
        return data;
    }

    public void close() {
        try {
            logger.info("Closing ElasticHelper");
            restClient.close();
            logger.info("ElasticHelper closed");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void indexDoc(JSONObject json) throws IOException {
        Request request = new Request("POST", "/" + indexName + "/_doc/");
        //request.addParameter("pretty", "true");
        request.setJsonEntity(json.toString());
        Response response = restClient.performRequest(request);
        //String responseBody = EntityUtils.toString(response.getEntity());
        //System.out.println("response: " + responseBody);
    }

    public int deleteDocsByHitDate(String date, String institutionCode) throws IOException {
        boolean timeZoneGmt = true;
        String esQueryJson = String.format("{'query': {" + "'bool':{" + "'filter' : [" + "{'term': {'institution_code.keyword': '%s'}}," + (timeZoneGmt ? "{'range': {'hit_date': {'gte': '%s', 'lte': '%s'}}}" : "{'range': {'hit_date': {'gte': '%s', 'lte': '%s', 'time_zone': '+01:00' }}}") + "]" + "}" + "}}", institutionCode, date, date);
        JSONObject bodyJson = new JSONObject(esQueryJson);
        Request request = new Request("POST", "/" + indexName + "/_delete_by_query/");
        //request.addParameter("pretty", "true");
        request.setJsonEntity(bodyJson.toString());
        Response response = restClient.performRequest(request);
        String responseBody = EntityUtils.toString(response.getEntity());
        JSONObject responseJson = new JSONObject(responseBody);
        int deleted = responseJson.getInt("deleted");
        return deleted;
    }

    public int deleteDocsByFieldValue(String fieldName, String fieldValue) throws IOException {
        String esQueryJson = String.format("{'query': {'term': {'%s.keyword': {'value': '%s'}}}}", fieldName, fieldValue);
        JSONObject bodyJson = new JSONObject(esQueryJson);
        Request request = new Request("POST", "/" + indexName + "/_delete_by_query/");
        //request.addParameter("pretty", "true");
        request.setJsonEntity(bodyJson.toString());
        Response response = restClient.performRequest(request);
        String responseBody = EntityUtils.toString(response.getEntity());
        JSONObject responseJson = new JSONObject(responseBody);
        int deleted = responseJson.getInt("deleted");
        return deleted;
    }

    public void printInformation() throws IOException {
        //na tohle nestaci read-only user
        //System.out.println("Stav Elasticsearch:");
        //System.out.println(EntityUtils.toString(restClient.performRequest(new Request("GET", "/")).getEntity()));

        logger.info("Počet záznamů podle instituce:");
        String esQueryJson = "{" + "  'aggs': {" + "    'by-institution': {" + "      'terms': {" + "        'field': 'institution_code.keyword'" + "      }" + "    }" + "  }," + "  'size': 0" + "}";
        JSONObject bodyJson = new JSONObject(esQueryJson);
        Request request = new Request("POST", "/" + indexName + "/_search/");
        request.setJsonEntity(bodyJson.toString());
        Response response = restClient.performRequest(request);
        String responseBody = EntityUtils.toString(response.getEntity());
        JSONObject responseJson = new JSONObject(responseBody);
        AtomicInteger total = new AtomicInteger();
        JSONArray buckets = responseJson.getJSONObject("aggregations").getJSONObject("by-institution").getJSONArray("buckets");
        buckets.forEach(bucket -> {
            String institutionCode = ((JSONObject) bucket).getString("key");
            int count = ((JSONObject) bucket).getInt("doc_count");
            total.addAndGet(count);
            logger.info(String.format("%s: %,d", institutionCode, count));
        });
        logger.info(String.format("celkem: %,d", total.get()));
    }

    public JSONObject search(JSONObject queryJson) throws IOException {
        Request request = null;
        if (queryJson != null) {
            request = new Request("POST", "/" + indexName + "/_search/");
            request.setJsonEntity(queryJson.toString());
            request.addParameter("pretty", "true");
        } else {
            request = new Request("GET", "/" + indexName + "/_search/");
        }
        Response response = restClient.performRequest(request);
        String responseBody = EntityUtils.toString(response.getEntity());
        JSONObject responseJson = new JSONObject(responseBody);
        return responseJson;
        //mozna radsi vracet JSONArray?
    }

    public int clearIndex() throws IOException {
        String esQueryJson = "{'query':{'match_all': {}}}";
        JSONObject bodyJson = new JSONObject(esQueryJson);
        Request request = new Request("POST", "/" + indexName + "/_delete_by_query/");
        request.addParameter("pretty", "true");
        request.setJsonEntity(bodyJson.toString());
        Response response = restClient.performRequest(request);
        String responseBody = EntityUtils.toString(response.getEntity());
        JSONObject responseJson = new JSONObject(responseBody);
        int deleted = responseJson.getInt("deleted");
        return deleted;
    }

    public void initIndex(JSONObject schema) throws IOException {
        JSONObject bodyJson = schema;
        Request request = new Request("PUT", "/" + indexName);
        request.setJsonEntity(bodyJson.toString());
        Response response = restClient.performRequest(request);
        String responseBody = EntityUtils.toString(response.getEntity());
        JSONObject responseJson = new JSONObject(responseBody);
        System.out.println(responseJson);
    }

    public void deleteIndex() throws IOException {
        logger.info("deleting index " + indexName);
        try {
            Request request = new Request("DELETE", "/" + indexName);
            Response response = restClient.performRequest(request);
            String responseBody = EntityUtils.toString(response.getEntity());
            JSONObject responseJson = new JSONObject(responseBody);
            System.out.println(responseJson);
        } catch (ResponseException e) {
            System.out.println(e.getResponse());
        }
    }

    public int clearIndex(String digLibCode) throws IOException {
        String esQueryJson = "{'query':{'match': {" + "'src_dig_lib_code': {" + "'query': '" + digLibCode + "'" + "}" + "}}}";
        JSONObject bodyJson = new JSONObject(esQueryJson);
        Request request = new Request("POST", "/" + indexName + "/_delete_by_query/");
        request.addParameter("pretty", "true");
        request.setJsonEntity(bodyJson.toString());
        Response response = restClient.performRequest(request);
        String responseBody = EntityUtils.toString(response.getEntity());
        JSONObject responseJson = new JSONObject(responseBody);
        int deleted = responseJson.getInt("deleted");
        return deleted;
    }

    public String getIndexName() {
        return indexName;
    }

}
