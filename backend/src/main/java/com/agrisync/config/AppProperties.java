package com.agrisync.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "agrisync")
public class AppProperties {
    private final Jwt jwt = new Jwt();
    private final Ors ors = new Ors();
    private final Cors cors = new Cors();
    private final Admin admin = new Admin();
    private final Optimization optimization = new Optimization();

    public Jwt getJwt() { return jwt; }
    public Ors getOrs() { return ors; }
    public Cors getCors() { return cors; }
    public Admin getAdmin() { return admin; }
    public Optimization getOptimization() { return optimization; }

    public static class Jwt {
        private String secret = "change_me_min_32_chars_local_fallback_secret_key";
        private long expirationMs = 86400000L;

        public String getSecret() { return secret; }
        public void setSecret(String secret) { this.secret = secret; }
        public long getExpirationMs() { return expirationMs; }
        public void setExpirationMs(long expirationMs) { this.expirationMs = expirationMs; }
    }

    public static class Ors {
        private String apiKey = "your_openrouteservice_key";
        private String baseUrl = "https://api.openrouteservice.org";
        private int timeoutMs = 8000;

        public String getApiKey() { return apiKey; }
        public void setApiKey(String apiKey) { this.apiKey = apiKey; }
        public String getBaseUrl() { return baseUrl; }
        public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }
        public int getTimeoutMs() { return timeoutMs; }
        public void setTimeoutMs(int timeoutMs) { this.timeoutMs = timeoutMs; }
    }

    public static class Cors {
        private String allowedOrigins = "http://localhost:5173";

        public String getAllowedOrigins() { return allowedOrigins; }
        public void setAllowedOrigins(String allowedOrigins) { this.allowedOrigins = allowedOrigins; }
    }

    public static class Admin {
        private String bootstrapEmail = "";
        private String bootstrapPassword = "";

        public String getBootstrapEmail() { return bootstrapEmail; }
        public void setBootstrapEmail(String bootstrapEmail) { this.bootstrapEmail = bootstrapEmail; }
        public String getBootstrapPassword() { return bootstrapPassword; }
        public void setBootstrapPassword(String bootstrapPassword) { this.bootstrapPassword = bootstrapPassword; }
    }

    public static class Optimization {
        private double maxNearbyDistanceKm = 30.0;
        private int bookingExpiryHours = 24;
        private String expiryCheckCron = "0 */15 * * * *";

        public double getMaxNearbyDistanceKm() { return maxNearbyDistanceKm; }
        public void setMaxNearbyDistanceKm(double maxNearbyDistanceKm) { this.maxNearbyDistanceKm = maxNearbyDistanceKm; }
        public int getBookingExpiryHours() { return bookingExpiryHours; }
        public void setBookingExpiryHours(int bookingExpiryHours) { this.bookingExpiryHours = bookingExpiryHours; }
        public String getExpiryCheckCron() { return expiryCheckCron; }
        public void setExpiryCheckCron(String expiryCheckCron) { this.expiryCheckCron = expiryCheckCron; }
    }
}
