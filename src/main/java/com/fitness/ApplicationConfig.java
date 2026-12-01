package com.fitness;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class ApplicationConfig {
    private final String environment;
    private final int maxParticipants;
    private final String secretToken;

    public ApplicationConfig(String configPath) {
        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream(configPath)) {
            props.load(fis);
        } catch (IOException e) {
            throw new RuntimeException("Не удалось загрузить конфигурацию из " + configPath, e);
        }

        this.environment = props.getProperty("app.environment");
        if (environment == null || environment.trim().isEmpty()) {
            throw new IllegalArgumentException("Не задан обязательный параметр: app.environment");
        }

        String maxStr = props.getProperty("app.maxParticipants");
        if (maxStr == null) {
            throw new IllegalArgumentException("Не задан обязательный параметр: app.maxParticipants");
        }
        try {
            this.maxParticipants = Integer.parseInt(maxStr);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Параметр app.maxParticipants должен быть числом, получено: " + maxStr);
        }

        String sysSecret = System.getProperty("app.secretToken");
        if (sysSecret != null && !sysSecret.isEmpty()) {
            this.secretToken = sysSecret;
        } else {
            this.secretToken = props.getProperty("app.secretToken", "default-token");
        }
    }

    public String getEnvironment() {
        return environment;
    }

    public int getMaxParticipants() {
        return maxParticipants;
    }

    public String getSecretToken() {
        return secretToken;
    }
}

