package com.multitenancy.systems.dto.api.credentialsdb;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CredentialsDB {
    private String id;
    private String appName;
    private String dbName;
    private String dbType;
    private String jdbcUrl;
    private String username;
    private String password;
    private Boolean isActive;

    public CredentialsDB(){}

    public CredentialsDB(String id, String appName, String dbName, String dbType, String jdbcUrl, String username, String password, Boolean isActive) {
        this.id = id;
        this.appName = appName;
        this.dbName = dbName;
        this.dbType = dbType;
        this.jdbcUrl = jdbcUrl;
        this.username = username;
        this.password = password;
        this.isActive = isActive;
    }
}
