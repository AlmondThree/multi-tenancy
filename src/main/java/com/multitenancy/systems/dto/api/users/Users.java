package com.multitenancy.systems.dto.api.users;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Users {
//    private String tenantId;

    private String username;

    private String password;

    private String[] roles;

    @JsonProperty("first_name")
    private String firstName;

    @JsonProperty("last_name")
    private String lastName;

    private String email;

    @JsonProperty("employee_id")
    private String employeeId;

    public Users(String username, String password, String[] roles, String firstName, String lastName, String email, String employeeId) {
        this.username = username;
        this.password = password;
        this.roles = roles;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.employeeId = employeeId;
    }
}
