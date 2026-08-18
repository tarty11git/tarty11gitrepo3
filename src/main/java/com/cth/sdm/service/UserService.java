package com.cth.sdm.service;

import com.cth.sdm.model.AuditTrail;
import com.cth.sdm.model.User;
import com.cth.sdm.repository.AuditTrailRepository;
import com.cth.sdm.repository.SystemConfigRepository;
import com.cth.sdm.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final SystemConfigRepository configRepository;
    private final AuditTrailRepository auditTrailRepository;
    private final PasswordEncoder passwordEncoder;

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User createUser(User user, String adminUsername) {
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new RuntimeException("Username already exists");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        if (user.getRoles() == null || user.getRoles().isEmpty()) {
            user.setRoles(Set.of("ROLE_MAKER"));
        }
        User saved = userRepository.save(user);

        boolean smsEnabled = isConfigEnabled("SMS_AUTH_ENABLED");
        boolean emailEnabled = isConfigEnabled("EMAIL_AUTH_ENABLED");

        auditTrailRepository.save(AuditTrail.builder()
                .actionType("USER_CREATE")
                .performedBy(adminUsername)
                .details("Created user: " + user.getUsername() + " (SMS 2FA: " + smsEnabled + ", Email 2FA: " + emailEnabled + ")")
                .build());

        return saved;
    }

    public User setLockStatus(Long userId, boolean locked, String adminUsername) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setLocked(locked);
        User updated = userRepository.save(user);

        auditTrailRepository.save(AuditTrail.builder()
                .actionType(locked ? "USER_LOCK" : "USER_UNLOCK")
                .performedBy(adminUsername)
                .details((locked ? "Locked" : "Unlocked") + " user: " + user.getUsername())
                .build());

        return updated;
    }

    public User resetPassword(Long userId, String newPassword, String adminUsername) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setExpired(false);
        User updated = userRepository.save(user);

        auditTrailRepository.save(AuditTrail.builder()
                .actionType("PASSWORD_RESET")
                .performedBy(adminUsername)
                .details("Reset password for user: " + user.getUsername())
                .build());

        return updated;
    }

    private boolean isConfigEnabled(String key) {
        return configRepository.findById(key)
                .map(c -> Boolean.parseBoolean(c.getConfigValue()))
                .orElse(false);
    }
}
