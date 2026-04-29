package io.zoooohs.realworld.domain.user.controller;

import io.zoooohs.realworld.domain.user.dto.UserDto;
import io.zoooohs.realworld.domain.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping
@RequiredArgsConstructor
public class UsersController {
    private final UserService userService;

    @PostMapping("/users")
    public ResponseEntity<UserDto.Response> registration(@Valid @RequestBody UserDto.Registration registration) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.registration(registration));
    }

    @PostMapping("/users/login")
    public ResponseEntity<UserDto.Response> login(@Valid @RequestBody UserDto.Login login) {
        return ResponseEntity.ok(userService.login(login));
    }
}
