package com.api.gateway.dto;

import java.util.Set;

import lombok.Data;

@Data
public class ResgisterRequest {
    private String username;
    private String password;
    private Set<String> roles;
}
