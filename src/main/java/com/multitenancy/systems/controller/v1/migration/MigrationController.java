package com.multitenancy.systems.controller.v1.migration;

import com.multitenancy.systems.dto.migrations.CreateDataSourcesRequest;
import com.multitenancy.systems.dto.migrations.MigrateServicesRequest;
import com.multitenancy.systems.exceptions.BadRequestException;
import com.multitenancy.systems.services.migration.MigrationServices;
import com.multitenancy.systems.util.format.DefaultResponseFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/v1/migration")
public class MigrationController {
    private final MigrationServices migrationServices;

    public MigrationController(MigrationServices migrationServices) {
        this.migrationServices = migrationServices;
    }

    @PostMapping("/service/databases")
    public ResponseEntity<Object> migrateServices(@RequestBody MigrateServicesRequest payload) throws BadRequestException {
        migrationServices.migrateDatabaseByServices(payload.getServiceId());
        return new ResponseEntity<>(
                Optional.ofNullable(null),
                HttpStatus.NO_CONTENT
        );
    }

    @PostMapping("/datasources")
    public ResponseEntity<DefaultResponseFormat> createNewDatasoruces(@RequestBody CreateDataSourcesRequest payload) throws BadRequestException {
        DefaultResponseFormat response = migrationServices.createDataSources(payload);

        return new ResponseEntity<>(
                response,
                HttpStatus.OK
        );
    }

    @PutMapping("/datasources/{id}")
    public ResponseEntity<DefaultResponseFormat> updateDatasoruces(@RequestBody CreateDataSourcesRequest payload, @PathVariable String id) throws BadRequestException {

        DefaultResponseFormat response = migrationServices.updateDatasources(payload, id);

        return new ResponseEntity<>(
                response,
                HttpStatus.OK
        );
    }
}
