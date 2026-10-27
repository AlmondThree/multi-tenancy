package com.multitenancy.systems.dto.migrations;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateDataSourcesRequest {
    private String appName;
    private String dbType;
    private String dbName;
    private String hostname;
    private String port;
    private String username;
    private String password;
    private Boolean isSupabase;
    private Boolean isJDBC;
}
