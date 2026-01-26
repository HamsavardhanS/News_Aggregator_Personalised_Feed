package com.newsaggregator.controller;

import com.newsaggregator.dto.UserPreferenceResponseDTO;
import com.newsaggregator.service.UserPreferenceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "User Preferences", description = "Manage customized feed settings")
public class UserPreferenceController {

    private final UserPreferenceService preferenceService;

    @GetMapping("/{userId}/preferences")
    @Operation(summary = "Get Preferences")
    public UserPreferenceResponseDTO getPreferences(@PathVariable Long userId) {
        return preferenceService.getPreferences(userId);
    }

    @PutMapping("/{userId}/preferences")
    @Operation(summary = "Update Preferences")
    public UserPreferenceResponseDTO updatePreferences(@PathVariable Long userId,
            @RequestBody UserPreferenceResponseDTO dto) {
        return preferenceService.updatePreferences(userId, dto);
    }
}
