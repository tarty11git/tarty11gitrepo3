package com.cth.sdm;

import com.cth.sdm.dto.AuthRequest;
import com.cth.sdm.dto.AuthResponse;
import com.cth.sdm.model.User;
import com.cth.sdm.repository.AuditTrailRepository;
import com.cth.sdm.repository.SystemConfigRepository;
import com.cth.sdm.repository.UserRepository;
import com.cth.sdm.service.AuthService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private SystemConfigRepository configRepository;

    @Mock
    private AuditTrailRepository auditTrailRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

    @Test
    public void testLocalLoginSuccess() {
        AuthRequest request = new AuthRequest();
        request.setUsername("admin");
        request.setPassword("admin123");
        request.setUseLdap(false);

        User user = User.builder()
                .username("admin")
                .password("encoded_pass")
                .fullName("System Admin")
                .roles(Set.of("ROLE_ADMIN"))
                .locked(false)
                .expired(false)
                .build();

        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("admin123", "encoded_pass")).thenReturn(true);

        AuthResponse response = authService.login(request);

        assertNotNull(response);
        assertEquals("admin", response.getUsername());
        assertFalse(response.getLdapAuthenticated());
    }
}
