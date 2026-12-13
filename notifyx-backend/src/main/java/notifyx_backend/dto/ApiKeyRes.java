package notifyx_backend.dto;

import java.time.LocalDateTime;

public class ApiKeyRes {
    private Long id;
    private String name;
    private String apiKey;
    private String keyPrefix;
    private boolean revoked;
    private LocalDateTime createdAt;

    public ApiKeyRes(Long id, String name, String apiKey, String keyPrefix, boolean revoked, LocalDateTime createdAt) {

        this.id = id;
        this.name = name;
        this.apiKey = apiKey;
        this.keyPrefix = keyPrefix;
        this.revoked = revoked;
        this.createdAt = createdAt;

    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public String getKeyPrefix() {
        return keyPrefix;
    }

    public void setKeyPrefix(String keyPrefix) {
        this.keyPrefix = keyPrefix;
    }

    public boolean isRevoked() {
        return revoked;
    }

    public void setRevoked(boolean revoked) {
        this.revoked = revoked;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
