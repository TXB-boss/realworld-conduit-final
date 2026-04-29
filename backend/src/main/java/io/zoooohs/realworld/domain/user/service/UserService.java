package io.zoooohs.realworld.domain.user.service;

import io.zoooohs.realworld.domain.user.dto.UserDto;
import io.zoooohs.realworld.security.AuthUserDetails;

public interface UserService {
    UserDto.Response registration(UserDto.Registration registration);
    UserDto.Response login(UserDto.Login login);
    UserDto.Response currentUser(AuthUserDetails authUserDetails);
    UserDto.Response update(UserDto.Update update, AuthUserDetails authUserDetails);
}
