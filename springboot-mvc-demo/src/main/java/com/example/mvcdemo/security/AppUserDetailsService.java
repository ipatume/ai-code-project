package com.example.mvcdemo.security;

import com.example.mvcdemo.model.AppUser;
import com.example.mvcdemo.repo.AppUserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class AppUserDetailsService implements UserDetailsService {

    private final AppUserRepository repo;

    public AppUserDetailsService(AppUserRepository repo) {
        this.repo = repo;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        AppUser u = repo.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException("User not found"));
        var authorities = SecurityUtil.authoritiesForRole(u.getRole());
        return User.withUsername(u.getUsername())
                .password(u.getPasswordHash())
                .authorities(authorities.toArray(new SimpleGrantedAuthority[0]))
                .accountLocked(u.isLocked())
                .disabled(!u.isEnabled())
                .build();
    }
}
