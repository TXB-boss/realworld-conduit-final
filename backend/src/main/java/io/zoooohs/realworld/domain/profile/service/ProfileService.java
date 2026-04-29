package io.zoooohs.realworld.domain.profile.service;

import io.zoooohs.realworld.domain.profile.dto.ProfileDto;
import io.zoooohs.realworld.security.AuthUserDetails;

public interface ProfileService {
    ProfileDto.Response getProfile(String username, AuthUserDetails authUserDetails);
    ProfileDto.Response follow(String username, AuthUserDetails authUserDetails);
    ProfileDto.Response unfollow(String username, AuthUserDetails authUserDetails);
}
