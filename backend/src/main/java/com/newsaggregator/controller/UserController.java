package com.newsaggregator.controller;

import com.newsaggregator.model.User;
import com.newsaggregator.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "User management")
public class UserController {

    private final UserRepository userRepository;

    @PostMapping
    @Operation(summary = "Create User")
    public User createUser(@RequestBody User user) {
        return userRepository.save(user);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get User Profile")
    public User getUser(@PathVariable Long id) {
        return userRepository.findById(id).orElseThrow(() -> new RuntimeException("User not found"));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update User Profile")
    public User updateUser(@PathVariable Long id, @RequestBody User userUpdates) {
        User user = userRepository.findById(id).orElseThrow(() -> new RuntimeException("User not found"));

        if (userUpdates.getName() != null)
            user.setName(userUpdates.getName());
        if (userUpdates.getPhoneNumber() != null)
            user.setPhoneNumber(userUpdates.getPhoneNumber());
        if (userUpdates.getDateOfBirth() != null)
            user.setDateOfBirth(userUpdates.getDateOfBirth());
        if (userUpdates.getPreferredCategories() != null)
            user.setPreferredCategories(userUpdates.getPreferredCategories());

        return userRepository.save(user);
    }
}
