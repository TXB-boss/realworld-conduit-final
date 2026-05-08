package io.zoooohs.realworld.domain.profile.service;

import io.zoooohs.realworld.domain.profile.dto.ProfileDto;
import io.zoooohs.realworld.domain.profile.entity.FollowEntity;
import io.zoooohs.realworld.domain.profile.repository.FollowRepository;
import io.zoooohs.realworld.domain.user.entity.UserEntity;
import io.zoooohs.realworld.domain.user.repository.UserRepository;
import io.zoooohs.realworld.exception.AppException;
import io.zoooohs.realworld.exception.ErrorMessages;
import io.zoooohs.realworld.security.AuthUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProfileServiceImpl implements ProfileService {
    private final UserRepository userRepository;
    private final FollowRepository followRepository;

    @Override
    @Transactional(readOnly = true)
    public ProfileDto.Response getProfile(String username, AuthUserDetails authUserDetails) {
        UserEntity user = userRepository.findByUsername(username)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, ErrorMessages.USER_NOT_FOUND, "not found"));
        
        boolean following = false;
        if (authUserDetails != null) {
            UserEntity currentUser = userRepository.findById(authUserDetails.getId()).orElse(null);
            if (currentUser != null) {
                following = followRepository.existsByFollowerAndFollowee(currentUser, user);
            }
        }
        
        return toResponse(user, following);
    }

    @Override
    @Transactional
    public ProfileDto.Response follow(String username, AuthUserDetails authUserDetails) {
        UserEntity userToFollow = userRepository.findByUsername(username)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, ErrorMessages.USER_NOT_FOUND, "not found"));
        UserEntity currentUser = userRepository.findById(authUserDetails.getId())
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, ErrorMessages.USER_NOT_FOUND, "not found"));
        
        if (!followRepository.existsByFollowerAndFollowee(currentUser, userToFollow)) {
            FollowEntity follow = FollowEntity.builder()
                    .follower(currentUser)
                    .followee(userToFollow)
                    .build();
            followRepository.save(follow);
        }
        
        return toResponse(userToFollow, true);
    }

    @Override
    @Transactional
    public ProfileDto.Response unfollow(String username, AuthUserDetails authUserDetails) {
        UserEntity userToUnfollow = userRepository.findByUsername(username)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, ErrorMessages.USER_NOT_FOUND, "not found"));
        UserEntity currentUser = userRepository.findById(authUserDetails.getId())
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, ErrorMessages.USER_NOT_FOUND, "not found"));
        
        followRepository.findByFollowerAndFollowee(currentUser, userToUnfollow)
                .ifPresent(followRepository::delete);
        
        return toResponse(userToUnfollow, false);
    }

    private ProfileDto.Response toResponse(UserEntity user, boolean following) {
        return ProfileDto.Response.builder()
                .profile(ProfileDto.Profile.builder()
                        .username(user.getUsername())
                        .bio(user.getBio())
                        .image(user.getImage() != null ? user.getImage() : "/default-avatar.svg")
                        .following(following)
                        .build())
                .build();
    }
}
