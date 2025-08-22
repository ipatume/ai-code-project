package com.example.mvcdemo.security;

import com.example.mvcdemo.model.Permission;
import com.example.mvcdemo.model.Role;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.Set;
import java.util.stream.Collectors;

public class SecurityUtil {
    public static Set<SimpleGrantedAuthority> authoritiesForRole(Role role) {
        return role.getPermissions().stream()
                .map(p -> new SimpleGrantedAuthority(p.name()))
                .collect(Collectors.toSet());
    }

    public static String[] asArray(Set<SimpleGrantedAuthority> authorities) {
        return authorities.stream().map(SimpleGrantedAuthority::getAuthority).toArray(String[]::new);
    }
}
