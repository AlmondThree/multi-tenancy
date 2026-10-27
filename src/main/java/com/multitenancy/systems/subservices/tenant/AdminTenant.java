package com.multitenancy.systems.subservices.tenant;

import com.multitenancy.systems.dto.api.users.RolesAssignRequest;
import com.multitenancy.systems.dto.api.users.RolesAssignResponse;
import com.multitenancy.systems.dto.api.users.Users;
import com.multitenancy.systems.dto.api.users.UsersCreateResponse;
import com.multitenancy.systems.logging.TransactionLogListener;
import com.multitenancy.systems.subservices.users.UsersAPI;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class AdminTenant {
    private static final Logger log = LoggerFactory.getLogger(TransactionLogListener.class);

    @Value("${ADMIN_TENANT_ID}")
    private String adminTenantId;

    @Value("${URL_GET_CREDENTIALS}")
    private String urlAPI;

    @Value("${API_KEY_AUTH}")
    private String apiKey;

    @Async
    public void CreateAdminTenant(String tenantId, String username, String password, String email) {

        String[] dataRoles = new String[] {adminTenantId};

        Users dataUser = new Users(
//                tenantId,
                username,
                password,
                dataRoles,
                tenantId,
                "Admin",
                email,
                "-"
        );

        UsersAPI usersAPI = new UsersAPI(urlAPI, apiKey);

        UsersCreateResponse response = usersAPI.createUser(dataUser);

        if (response.getStatus()) {
            RolesAssignRequest rolesAssign = new RolesAssignRequest(
                    response.getId(),
                    dataRoles
            );

            RolesAssignResponse sendRequestAssignRoles = usersAPI.assignRoles(rolesAssign);

            log.info(String.format(
                    "Status Assign role to: %s | %s is %s",
                    username,
                    response.getId(),
                    sendRequestAssignRoles.getStatus()
            ));
        } else {
            log.info(String.format(
                    "Error create user : %s | %s",
                    username,
                    response.getMessage()
            ));
        }
    }
}
