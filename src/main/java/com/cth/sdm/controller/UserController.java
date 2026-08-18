package com.cth.sdm.controller;

import com.cth.sdm.model.User;
import com.cth.sdm.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
@Tag(name = "User Maintenance API", description = "Endpoints for user creation, locking, unlocking, and password resets")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    @Operation(summary = "Get list of all users")
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @PostMapping
    @Operation(summary = "Create new user account")
    public ResponseEntity<User> createUser(@RequestBody User user, @RequestParam(defaultValue = "admin") String adminUsername) {
        return ResponseEntity.ok(userService.createUser(user, adminUsername));
    }

    @PutMapping("/{id}/lock")
    @Operation(summary = "Lock user account")
    public ResponseEntity<User> lockUser(@PathVariable Long id, @RequestParam(defaultValue = "admin") String adminUsername) {
        return ResponseEntity.ok(userService.setLockStatus(id, true, adminUsername));
    }

    @PutMapping("/{id}/unlock")
    @Operation(summary = "Unlock user account")
    public ResponseEntity<User> unlockUser(@PathVariable Long id, @RequestParam(defaultValue = "admin") String adminUsername) {
        return ResponseEntity.ok(userService.setLockStatus(id, false, adminUsername));
    }

    @PutMapping("/{id}/reset-password")
    @Operation(summary = "Reset user password")
    public ResponseEntity<User> resetPassword(@PathVariable Long id, @RequestBody Map<String, String> body, @RequestParam(defaultValue = "admin") String adminUsername) {
        String newPassword = body.get("newPassword");
        return ResponseEntity.ok(userService.resetPassword(id, newPassword, adminUsername));
    }
}
