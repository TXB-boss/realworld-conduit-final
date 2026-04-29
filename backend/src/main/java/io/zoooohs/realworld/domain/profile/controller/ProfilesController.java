package io.zoooohs.realworld.domain.profile.controller;

import io.zoooohs.realworld.domain.profile.dto.ProfileDto;
import io.zoooohs.realworld.domain.profile.service.ProfileService;
import io.zoooohs.realworld.security.AuthUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping
@RequiredArgsConstructor
public class ProfilesController {
    private final ProfileService profileService;

    @GetMapping("/profiles/{username}")
    public ResponseEntity<ProfileDto.Response> getProfile(
            @PathVariable String username,
            @AuthenticationPrincipal AuthUserDetails authUserDetails) {
        return ResponseEntity.ok(profileService.getProfile(username, authUserDetails));
    }

    @PostMapping("/profiles/{username}/follow")
    public ResponseEntity<ProfileDto.Response> follow(
            @PathVariable String username,
            @AuthenticationPrincipal AuthUserDetails authUserDetails) {
        return ResponseEntity.ok(profileService.follow(username, authUserDetails));
    }

    @DeleteMapping("/profiles/{username}/follow")
    public ResponseEntity<ProfileDto.Response> unfollow(
            @PathVariable String username,
            @AuthenticationPrincipal AuthUserDetails authUserDetails) {
        return ResponseEntity.ok(profileService.unfollow(username, authUserDetails));
    }
}
