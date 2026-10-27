package com.multitenancy.systems.subservices.users;

import com.multitenancy.systems.dto.api.users.RolesAssignRequest;
import com.multitenancy.systems.dto.api.users.RolesAssignResponse;
import com.multitenancy.systems.dto.api.users.Users;
import com.multitenancy.systems.dto.api.users.UsersCreateResponse;
import com.multitenancy.systems.exceptions.BadRequestException;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestTemplate;

public class UsersAPI {

    private final String urlAPI;

    private final String apiKey;

    public UsersAPI(String baseUrl, String apiKey) {
        this.urlAPI = baseUrl;
        this.apiKey = apiKey;
    };

    public UsersCreateResponse createUser(Users request) throws BadRequestException {
        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();

        headers.add("x-api-key", apiKey);
        headers.add("Content-Type", MediaType.APPLICATION_JSON_VALUE);
        HttpEntity<Users> entity = new HttpEntity<>(request, headers);

        return restTemplate.postForObject(
                urlAPI+"/users",
                entity,
                UsersCreateResponse.class
        );
    }

    public RolesAssignResponse assignRoles(RolesAssignRequest request) throws BadRequestException {

        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();

        headers.add("x-api-key", apiKey);
        headers.add("Content-Type", MediaType.APPLICATION_JSON_VALUE);
        HttpEntity<RolesAssignRequest> entity = new HttpEntity<>(request, headers);

        return restTemplate.postForObject(
                urlAPI+"/user/roles",
                entity,
                RolesAssignResponse.class
        );
    }

}
