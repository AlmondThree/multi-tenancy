package com.multitenancy.systems.services.migration;

import com.multitenancy.systems.config.DynamicRoutingDataSource;
import com.multitenancy.systems.dto.migrations.CreateDataSourcesRequest;
import com.multitenancy.systems.exceptions.BadRequestException;
import com.multitenancy.systems.subservices.database.DatabasesCredentials;
import com.multitenancy.systems.subservices.database.TenantProvisioningService;
import com.multitenancy.systems.util.format.DefaultResponseFormat;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;

@Service
public class MigrationServices {
    private static final Logger log = LogManager.getLogger(MigrationServices.class);
    private final TenantProvisioningService tenantProvisioningService;
    private final DatabasesCredentials databasesCredentials;

    public MigrationServices(
            TenantProvisioningService tenantProvisioningService,
            DatabasesCredentials databasesCredentials
    ) {
        this.tenantProvisioningService = tenantProvisioningService;
        this.databasesCredentials = databasesCredentials;
    }

    public void migrateDatabaseByServices(String serviceId) {
        tenantProvisioningService.provisionNewMigrationServices(serviceId);
    }

    public DefaultResponseFormat createDataSources(CreateDataSourcesRequest request) {

        try {
            Map<Object, Object> targetDataSources = new HashMap<>();

            DataSource ds = DataSourceBuilder.create()
                    .url((request.getIsJDBC()) ? "jdbc:postgresql://"+request.getHostname() : request.getHostname())
                    .username(request.getUsername())
                    .password(request.getPassword())
                    .build();
            targetDataSources.put(request.getAppName(), ds);

            DynamicRoutingDataSource routingDataSource = new DynamicRoutingDataSource();
            routingDataSource.setTargetDataSources(targetDataSources);

            databasesCredentials.sendDatabasesCredentialsAsync(request);

        } catch (Exception e) {
            throw new BadRequestException("Error create datasource: "+request.getAppName()+" || "+ e.getMessage()) ;
        }
        return new DefaultResponseFormat(
                true,
                "Success add datasource: "+ request.getAppName() + ". Processing send credentials DB to database"
        );
    };

    public DefaultResponseFormat updateDatasources(CreateDataSourcesRequest request, String id) {
        try {
            DataSource ds = DataSourceBuilder.create()
                    .url((request.getIsJDBC()) ? "jdbc:postgresql://"+request.getHostname() : request.getHostname())
                    .username(request.getUsername())
                    .password(request.getPassword())
                    .build();

            DynamicRoutingDataSource routingDataSource = new DynamicRoutingDataSource();
            routingDataSource.registerNewDataSourceLive(id, ds);

            databasesCredentials.updateDatabasesCredentialsAsync(request, id);

        } catch (Exception e) {
            throw new BadRequestException("Error create datasource: "+id+" || "+e.toString());
        }
        return new DefaultResponseFormat(
                true,
                "Success update datasource: "+ id + ". Processing update credentials DB to database"
        );
    }
}
