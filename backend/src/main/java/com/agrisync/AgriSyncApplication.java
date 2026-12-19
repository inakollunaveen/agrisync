package com.agrisync;

import com.agrisync.config.DatabaseConnectionFailureLogger;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class AgriSyncApplication {
    public static void main(String[] args) {
        SpringApplication app = new SpringApplication(AgriSyncApplication.class);
        app.addListeners(new DatabaseConnectionFailureLogger());
        app.run(args);
    }
}
