package com.api.gateway.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "audit_logs")
@Data
@NoArgsConstructor
public class AuditLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;       
    private String action;         
    private String url;            
    private int statusCode;        
    private LocalDateTime timestamp;

    public AuditLog(String username, String action, String url, int statusCode) {
        this.username = username;
        this.action = action;
        this.url = url;
        this.statusCode = statusCode;
        this.timestamp = LocalDateTime.now();
    }
}
