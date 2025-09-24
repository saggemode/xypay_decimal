package com.xypay.account.service;

import com.xypay.account.entity.User;
import com.xypay.account.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.debug("Loading user details for username: {}", username);
        
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with username: " + username));

        if (!user.isActive()) {
            log.warn("Inactive user attempted to authenticate: {}", username);
            throw new UsernameNotFoundException("User account is inactive: " + username);
        }

        return new CustomUserPrincipal(user);
    }

    public static class CustomUserPrincipal extends org.springframework.security.core.userdetails.User {
        private final User user;

        public CustomUserPrincipal(User user) {
            super(user.getUsername(), 
                  user.getPassword(), 
                  user.isActive(),
                  true, // accountNonExpired
                  true, // credentialsNonExpired
                  !user.isLocked(), // accountNonLocked
                  getAuthorities(user.getRoles()));
            this.user = user;
        }

        public User getUser() {
            return user;
        }

        public String getUserId() {
            return user.getId();
        }

        public String getEmail() {
            return user.getEmail();
        }

        public String getFullName() {
            return user.getFullName();
        }

        public String getDepartment() {
            return user.getDepartment();
        }

        public String getBranchCode() {
            return user.getBranchCode();
        }

        private static Collection<? extends GrantedAuthority> getAuthorities(List<String> roles) {
            if (roles == null || roles.isEmpty()) {
                return Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER"));
            }

            return roles.stream()
                    .map(role -> new SimpleGrantedAuthority("ROLE_" + role.toUpperCase()))
                    .collect(Collectors.toList());
        }
    }
}
