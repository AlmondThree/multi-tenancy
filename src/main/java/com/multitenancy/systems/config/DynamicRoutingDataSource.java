package com.multitenancy.systems.config;

import com.multitenancy.systems.context.tenant.TenantContext;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource;

import javax.sql.DataSource;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class DynamicRoutingDataSource extends AbstractRoutingDataSource {
    private Map<Object, Object> currentTargetDataSources = new ConcurrentHashMap<>();

    @Override
    public void setTargetDataSources(Map<Object, Object> targetDataSources) {
        super.setTargetDataSources(targetDataSources);
        this.currentTargetDataSources = new ConcurrentHashMap<>(targetDataSources);
    }

    @Override
    protected Object determineCurrentLookupKey() {
        String targetDb = TenantContext.getTargetDb();
        return (targetDb != null) ? targetDb : "default";
    }

    @Override
    public Map<Object, DataSource> getResolvedDataSources() {
        return super.getResolvedDataSources();
    }

    public synchronized void registerNewDataSourceLive(String engineName, DataSource newDataSource) {
        Object oldDataSource = this.currentTargetDataSources.put(engineName, newDataSource);

        super.setTargetDataSources(this.currentTargetDataSources);
        super.afterPropertiesSet(); // Re-initialize map internal Spring

        if (oldDataSource != null) {
            if (oldDataSource instanceof HikariDataSource hikari) {
                hikari.close();
            }
            else if (oldDataSource instanceof AutoCloseable) {
                try {
                    ((AutoCloseable) oldDataSource).close();
                } catch (Exception e) {
                    logger.info("Error close connection: " + e);
                }
            }
        }
    }
}
