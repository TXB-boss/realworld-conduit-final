package io.zoooohs.realworld.security;

import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UserDetailsServiceImpl {
    public AuthUserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return AuthUserDetails.builder()
                .username(username)
                .build();
    }
}
