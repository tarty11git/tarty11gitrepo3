package com.cth.sdm.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {
    private String token;
    private String username;
    private String fullName;
    private String email;
    private Set<String> roles;
    private Boolean ldapAuthenticated;
    private Boolean smsNotificationSent;
    private Boolean emailNotificationSent;
}
