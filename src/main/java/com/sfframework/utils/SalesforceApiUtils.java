package com.sfframework.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sfframework.config.ConfigManager;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;
import java.util.Map;

public class SalesforceApiUtils {

    private static final Logger log = LogManager.getLogger(SalesforceApiUtils.class);
    private static final ObjectMapper mapper = new ObjectMapper();
    private static final ThreadLocal<String> accessTokenLocal = new ThreadLocal<>();
    private static final ThreadLocal<String> instanceUrlLocal = new ThreadLocal<>();

    private SalesforceApiUtils() {}

    public static String getAccessToken() {
        String token = accessTokenLocal.get();
        if (token != null) return token;

        // OAuth2 username-password flow — credentials never logged
        Response response = RestAssured.given()
                .contentType("application/x-www-form-urlencoded")
                .formParam("grant_type", "password")
                .formParam("client_id", ConfigManager.getRequiredProperty("sf.client.id"))
                .formParam("client_secret", ConfigManager.getRequiredProperty("sf.client.secret"))
                .formParam("username", ConfigManager.getSfUsername())
                .formParam("password", ConfigManager.getSfPassword() + ConfigManager.getSfSecurityToken())
                .post(ConfigManager.getSfLoginUrl() + "/services/oauth2/token");

        if (response.statusCode() != 200) {
            throw new RuntimeException("Salesforce OAuth2 token request failed. Status: " + response.statusCode());
        }

        String newToken = response.jsonPath().getString("access_token");
        String instanceUrl = response.jsonPath().getString("instance_url");
        accessTokenLocal.set(newToken);
        instanceUrlLocal.set(instanceUrl);
        log.info("Salesforce access token obtained for org: {}", instanceUrl);
        return newToken;
    }

    public static String getInstanceUrl() {
        getAccessToken();
        return instanceUrlLocal.get();
    }

    @SuppressWarnings("unchecked")
    public static List<Map<String, Object>> queryRecords(String soqlQuery) {
        log.info("Executing SOQL: {}", soqlQuery);
        Response response = apiGet("/services/data/" + ConfigManager.getSfApiVersion()
                + "/query?q=" + soqlQuery.replace(" ", "+"));
        return response.jsonPath().getList("records");
    }

    public static String createRecord(String objectApiName, Map<String, Object> fields) {
        log.info("Creating {} record with {} fields", objectApiName, fields.size());
        Response response = apiPost("/services/data/" + ConfigManager.getSfApiVersion()
                + "/sobjects/" + objectApiName, fields);
        if (response.statusCode() != 201) {
            throw new RuntimeException("Failed to create " + objectApiName + ". Response: " + response.body().asString());
        }
        String recordId = response.jsonPath().getString("id");
        log.info("Created {} record: {}", objectApiName, recordId);
        return recordId;
    }

    public static void updateRecord(String objectApiName, String recordId, Map<String, Object> fields) {
        log.info("Updating {} record: {}", objectApiName, recordId);
        Response response = RestAssured.given()
                .header("Authorization", "Bearer " + getAccessToken())
                .header("Content-Type", "application/json")
                .body(fields)
                .patch(getInstanceUrl() + "/services/data/" + ConfigManager.getSfApiVersion()
                        + "/sobjects/" + objectApiName + "/" + recordId);
        if (response.statusCode() != 204) {
            throw new RuntimeException("Failed to update " + objectApiName + "/" + recordId
                    + ". Response: " + response.body().asString());
        }
    }

    public static void deleteRecord(String objectApiName, String recordId) {
        log.info("Deleting {} record: {}", objectApiName, recordId);
        Response response = RestAssured.given()
                .header("Authorization", "Bearer " + getAccessToken())
                .delete(getInstanceUrl() + "/services/data/" + ConfigManager.getSfApiVersion()
                        + "/sobjects/" + objectApiName + "/" + recordId);
        if (response.statusCode() != 204) {
            log.warn("Delete may have failed for {}/{}. Status: {}", objectApiName, recordId, response.statusCode());
        }
    }

    @SuppressWarnings("unchecked")
    public static Map<String, Object> getRecord(String objectApiName, String recordId, String fields) {
        Response response = apiGet("/services/data/" + ConfigManager.getSfApiVersion()
                + "/sobjects/" + objectApiName + "/" + recordId + "?fields=" + fields);
        return response.jsonPath().getMap("$");
    }

    public static Response runFlow(String flowApiName, Map<String, Object> inputVariables) {
        Map<String, Object> body = Map.of(
                "inputs", List.of(inputVariables)
        );
        return apiPost("/services/data/" + ConfigManager.getSfApiVersion()
                + "/actions/custom/flow/" + flowApiName, body);
    }

    private static Response apiGet(String path) {
        return RestAssured.given()
                .header("Authorization", "Bearer " + getAccessToken())
                .get(getInstanceUrl() + path);
    }

    private static Response apiPost(String path, Object body) {
        return RestAssured.given()
                .header("Authorization", "Bearer " + getAccessToken())
                .header("Content-Type", "application/json")
                .body(body)
                .post(getInstanceUrl() + path);
    }
}
