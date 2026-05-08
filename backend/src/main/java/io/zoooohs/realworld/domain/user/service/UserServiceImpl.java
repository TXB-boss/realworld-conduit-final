package io.zoooohs.realworld.domain.user.service;

import io.zoooohs.realworld.domain.user.dto.UserDto;
import io.zoooohs.realworld.domain.user.entity.UserEntity;
import io.zoooohs.realworld.domain.user.repository.UserRepository;
import io.zoooohs.realworld.exception.AppException;
import io.zoooohs.realworld.exception.ErrorMessages;
import io.zoooohs.realworld.security.AuthUserDetails;
import io.zoooohs.realworld.security.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    @Override
    @Transactional
    public UserDto.Response registration(UserDto.Registration registration) {
        UserDto.Registration.User user = registration.getUser();
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new AppException(HttpStatus.UNPROCESSABLE_ENTITY, ErrorMessages.EMAIL_ALREADY_EXISTS, "has already been taken");
        }
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new AppException(HttpStatus.UNPROCESSABLE_ENTITY, ErrorMessages.USERNAME_ALREADY_EXISTS, "has already been taken");
        }
        UserEntity userEntity = UserEntity.builder()
                .email(user.getEmail())
                .username(user.getUsername())
                .password(passwordEncoder.encode(user.getPassword()))
                .build();
        userEntity = userRepository.save(userEntity);
        String token = jwtUtils.generateToken(userEntity.getUsername(), userEntity.getId());
        return toResponse(userEntity, token);
    }

    @Override
    @Transactional(readOnly = true)
    public UserDto.Response login(UserDto.Login login) {
        UserDto.Login.User user = login.getUser();
        UserEntity userEntity = userRepository.findByEmail(user.getEmail())
                .orElseThrow(() -> new AppException(HttpStatus.UNPROCESSABLE_ENTITY, ErrorMessages.INVALID_CREDENTIALS, "is invalid"));
        if (!passwordEncoder.matches(user.getPassword(), userEntity.getPassword())) {
            throw new AppException(HttpStatus.UNPROCESSABLE_ENTITY, ErrorMessages.INVALID_CREDENTIALS, "is invalid");
        }
        String token = jwtUtils.generateToken(userEntity.getUsername(), userEntity.getId());
        return toResponse(userEntity, token);
    }

    @Override
    @Transactional(readOnly = true)
    public UserDto.Response currentUser(AuthUserDetails authUserDetails) {
        UserEntity userEntity = userRepository.findById(authUserDetails.getId())
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, ErrorMessages.USER_NOT_FOUND, "not found"));
        String token = jwtUtils.generateToken(userEntity.getUsername(), userEntity.getId());
        return toResponse(userEntity, token);
    }

    @Override
    @Transactional
    public UserDto.Response update(UserDto.Update update, AuthUserDetails authUserDetails) {
        UserEntity userEntity = userRepository.findById(authUserDetails.getId())
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, ErrorMessages.USER_NOT_FOUND, "not found"));
        UserDto.Update.User user = update.getUser();
        String password = user.getPassword() != null ? passwordEncoder.encode(user.getPassword()) : null;
        userEntity.update(user.getEmail(), user.getUsername(), password, user.getBio(), user.getImage());
        String token = jwtUtils.generateToken(userEntity.getUsername(), userEntity.getId());
        return toResponse(userEntity, token);
    }

    private UserDto.Response toResponse(UserEntity userEntity, String token) {
        return UserDto.Response.builder()
                .user(UserDto.Response.User.builder()
                        .email(userEntity.getEmail())
                        .token(token)
                        .username(userEntity.getUsername())
                        .bio(userEntity.getBio())
                        .image(userEntity.getImage() != null ? userEntity.getImage() : "/default-avatar.svg")
                        .build())
                .build();
    }
}
