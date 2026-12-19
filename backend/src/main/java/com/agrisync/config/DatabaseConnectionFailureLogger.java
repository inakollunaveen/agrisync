package com.agrisync.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationFailedEvent;
import org.springframework.context.ApplicationListener;

import java.sql.SQLException;

public class DatabaseConnectionFailureLogger implements ApplicationListener<ApplicationFailedEvent> {
    private static final Logger log = LoggerFactory.getLogger(DatabaseConnectionFailureLogger.class);

    @Override
    public void onApplicationEvent(ApplicationFailedEvent event) {
        Throwable root = event.getException();
        while (root != null) {
            if (root instanceof SQLException || root.getClass().getName().contains("Flyway")) {
                log.error(
                        "AgriSync startup aborted: MySQL database or Flyway migration failed. "
                                + "Verify DB_URL, DB_USERNAME, DB_PASSWORD, network access, and MySQL 8 status. Cause: {}",
                        root.getMessage()
                );
                return;
            }
            root = root.getCause();
        }
    }
}
