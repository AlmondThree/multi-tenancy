package com.multitenancy.systems.dto.api.users;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RolesAssignRequest {
    private String userId;
    private String[] roleId;

    public RolesAssignRequest() {}

    public RolesAssignRequest(String userId, String[] roleId) {
        this.userId = userId;
        this.roleId = roleId;
    }
}
