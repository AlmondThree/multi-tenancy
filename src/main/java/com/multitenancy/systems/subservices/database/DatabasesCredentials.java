package com.multitenancy.systems.subservices.database;

import com.multitenancy.systems.dto.api.credentialsdb.CredentialsDB;
import com.multitenancy.systems.dto.api.credentialsdb.ListCredentialsResponse;
import com.multitenancy.systems.dto.api.credentialsdb.ResponseTenantCredentialsDB;
import com.multitenancy.systems.dto.migrations.CreateDataSourcesRequest;
import com.multitenancy.systems.exceptions.BadRequestException;
import com.multitenancy.systems.logging.TransactionLogListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Objects;

@Service
public class DatabasesCredentials {
    private static final Logger log = LoggerFactory.getLogger(TransactionLogListener.class);

    @Value("${URL_GET_CREDENTIALS}")
    private String urlAPI;

    @Value("${API_KEY_AUTH}")
    private String apiKey;

    public DatabasesCredentials() {}

    public ListCredentialsResponse getDatabasesCredentials(String appName) {

        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();

        ListCredentialsResponse response = new ListCredentialsResponse();

        headers.add("x-api-key", apiKey);
        headers.add("Content-Type", MediaType.APPLICATION_JSON_VALUE);
        HttpEntity<String> entity = new HttpEntity<>(appName, headers);

        try {
            HttpEntity<ListCredentialsResponse> responseAPI = restTemplate.exchange(
                    urlAPI+"/database/credentials/list?isActive=true&appName="+appName,
                    HttpMethod.GET,
                    entity,
                    ListCredentialsResponse.class
            );

            response.setStatus(responseAPI.getBody().getStatus());
            response.setMessage(responseAPI.getBody().getMessage());
            response.setData(responseAPI.getBody().getData());
        } catch (Exception e) {
            throw new BadRequestException("Error call API: "+ e.getMessage());
        }
        return response;
    }

    @Async
    public void sendDatabasesCredentialsAsync(CreateDataSourcesRequest data) {

        data.setIsJDBC(null);

        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();

        headers.add("x-api-key", apiKey);
        headers.add("Content-Type", MediaType.APPLICATION_JSON_VALUE);
        HttpEntity<CreateDataSourcesRequest> entity = new HttpEntity<>(data, headers);

        try {
            ResponseTenantCredentialsDB response = restTemplate.postForObject(
                    urlAPI+"/database/credentials",
                    entity,
                    ResponseTenantCredentialsDB.class
            );

            if (response.getStatus()) {
                log.info("Success push data to DB Credentials API: "+data.getAppName());
            } else {
                log.error("Error send data: "+response.getMessage());
            }
        } catch (Exception error) {
            throw new RuntimeException("Error push data to Database Credentials API: " + data.getAppName() + " || " + error.getMessage());
        }

    }

    @Async
    public void updateDatabasesCredentialsAsync(CreateDataSourcesRequest data, String id) {

        data.setAppName(null);
        data.setIsJDBC(null);

        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();

        headers.add("x-api-key", apiKey);
        headers.add("Content-Type", MediaType.APPLICATION_JSON_VALUE);
        HttpEntity<CreateDataSourcesRequest> entity = new HttpEntity<>(data, headers);

        try {

            HttpEntity<ResponseTenantCredentialsDB> response = restTemplate.exchange(
                    urlAPI+"/database/credentials/"+id,
                    HttpMethod.PUT,
                    entity,
                    ResponseTenantCredentialsDB.class
            );

            if (Objects.requireNonNull(response.getBody()).getStatus()) {
                log.info("Success push data to DB Credentials API: "+data.getDbName());
                log.info(response.getBody().getMessage());
            } else {
                log.error("Error send data: "+response.getBody().getMessage());
            }
        } catch (Exception error) {
            throw new RuntimeException("Error push data to Database Credentials API: " + data.getAppName() + " || " + error.getMessage());
        }

    }
}
