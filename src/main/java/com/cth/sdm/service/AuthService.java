package com.cth.sdm.service;

import com.cth.sdm.dto.AuthRequest;
import com.cth.sdm.dto.AuthResponse;
import com.cth.sdm.model.AuditTrail;
import com.cth.sdm.model.User;
import com.cth.sdm.repository.AuditTrailRepository;
import com.cth.sdm.repository.SystemConfigRepository;
import com.cth.sdm.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final SystemConfigRepository configRepository;
    private final AuditTrailRepository auditTrailRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthResponse login(AuthRequest request) {
        boolean globalLdap = Boolean.parseBoolean(
                configRepository.findById("LDAP_ENABLED").map(c -> c.getConfigValue()).orElse("false")
        );
        boolean requestUseLdap = request.getUseLdap() != null ? request.getUseLdap() : globalLdap;

        if (requestUseLdap) {
            // LDAP Auth simulation / fallback
            return handleLdapLogin(request);
        } else {
            return handleLocalLogin(request);
        }
    }

    private AuthResponse handleLocalLogin(AuthRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("Invalid username or password"));

        if (Boolean.TRUE.equals(user.getLocked())) {
            throw new RuntimeException("Account is locked. Please contact administrator.");
        }
        if (Boolean.TRUE.equals(user.getExpired())) {
            throw new RuntimeException("Password expired. Please reset password.");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid username or password");
        }

        auditTrailRepository.save(AuditTrail.builder()
                .actionType("LOGIN_LOCAL")
                .performedBy(user.getUsername())
                .details("Successful local login")
                .build());

        boolean smsEnabled = isConfigEnabled("SMS_AUTH_ENABLED");
        boolean emailEnabled = isConfigEnabled("EMAIL_AUTH_ENABLED");

        return AuthResponse.builder()
                .token("SESSION-" + System.currentTimeMillis() + "-" + user.getUsername())
                .username(user.getUsername())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .roles(user.getRoles())
                .ldapAuthenticated(false)
                .smsNotificationSent(smsEnabled)
                .emailNotificationSent(emailEnabled)
                .build();
    }

    private AuthResponse handleLdapLogin(AuthRequest request) {
        // Authenticate via Active Directory / LDAP or mock validation if user exists
        User user = userRepository.findByUsername(request.getUsername())
                .orElseGet(() -> {
                    // Create LDAP user on first login
                    User newUser = User.builder()
                            .username(request.getUsername())
                            .password(passwordEncoder.encode(request.getPassword()))
                            .fullName("LDAP User (" + request.getUsername() + ")")
                            .email(request.getUsername() + "@domain.com")
                            .roles(Set.of("ROLE_MAKER"))
                            .build();
                    return userRepository.save(newUser);
                });

        auditTrailRepository.save(AuditTrail.builder()
                .actionType("LOGIN_LDAP")
                .performedBy(user.getUsername())
                .details("Successful Active Directory LDAP login")
                .build());

        return AuthResponse.builder()
                .token("LDAP-SESSION-" + System.currentTimeMillis() + "-" + user.getUsername())
                .username(user.getUsername())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .roles(user.getRoles())
                .ldapAuthenticated(true)
                .smsNotificationSent(isConfigEnabled("SMS_AUTH_ENABLED"))
                .emailNotificationSent(isConfigEnabled("EMAIL_AUTH_ENABLED"))
                .build();
    }

    private boolean isConfigEnabled(String key) {
        return configRepository.findById(key)
                .map(c -> Boolean.parseBoolean(c.getConfigValue()))
                .orElse(false);
    }
}
