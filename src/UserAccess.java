package src;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Representa um evento de acesso de um usuário no sistema.
 * Esta classe será serializada para JSON ao ser enviada para o Kafka.
 */
public class UserAccess {

    private String id;
    private String userId;
    private String timestamp; // String é frequentemente preferível para serialização JSON simples
    private String ipAddress;
    private String action; // Ex: "LOGIN", "PAGE_VIEW", "LOGOUT"

    // Construtor vazio é necessário para bibliotecas de serialização (como Jackson/Gson)
    public UserAccess() {
    }

    public UserAccess(String userId, String ipAddress, String action) {
        this.id = UUID.randomUUID().toString();
        this.userId = userId;
        this.timestamp = LocalDateTime.now().toString();
        this.ipAddress = ipAddress;
        this.action = action;
    }

    // Getters e Setters

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    @Override
    public String toString() {
        return "UserAccess{" +
                "id='" + id + '\'' +
                ", userId='" + userId + '\'' +
                ", timestamp='" + timestamp + '\'' +
                ", ipAddress='" + ipAddress + '\'' +
                ", action='" + action + '\'' +
                '}';
    }
}