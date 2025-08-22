package com.example.mvcdemo.controller;

import com.example.mvcdemo.model.AppUser;
import com.example.mvcdemo.model.Role;
import com.example.mvcdemo.repo.AppUserRepository;
import com.example.mvcdemo.security.JwtUtil;
import com.example.mvcdemo.security.SecurityUtil;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationManager am;
    private final JwtUtil jwt;
    private final AppUserRepository users;
    private final PasswordEncoder encoder;

    public AuthController(AuthenticationManager am, JwtUtil jwt, AppUserRepository users, PasswordEncoder encoder) {
        this.am = am;
        this.jwt = jwt;
        this.users = users;
        this.encoder = encoder;
    }

    public static class LoginForm {
        @NotBlank public String username;
        @NotBlank public String password;
    }

    @PostMapping(value="/login", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public ResponseEntity<?> loginForm(LoginForm form) {
        return handleLogin(form.username, form.password, true);
    }

    @PostMapping(value="/login", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> loginJson(@RequestBody LoginForm form) {
        return handleLogin(form.username, form.password, false);
    }

    private ResponseEntity<?> handleLogin(String username, String password, boolean redirect) {
        AppUser u = users.findByUsername(username).orElse(null);
        if (u == null) {
            // fake timing
            throw new BadCredentialsException("Bad credentials");
        }
        if (u.isLocked()) {
            return ResponseEntity.status(423).body(Map.of("message", "User is locked"));
        }

        try {
            Authentication auth = am.authenticate(new UsernamePasswordAuthenticationToken(username, password));

            // reset fails
            u.setFailedLoginCount(0);
            users.save(u);

            var authorities = auth.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList();
            String token = jwt.generate(username, new HashMap<>() {{
                put("role", u.getRole().name());
                put("authorities", authorities);
            }});

            ResponseCookie cookie = ResponseCookie.from("ACCESS_TOKEN", token)
                    .httpOnly(true).secure(false).sameSite("Lax").path("/").maxAge(60*60*2).build();

            if (redirect) {
                return org.springframework.http.ResponseEntity.status(org.springframework.http.HttpStatus.SEE_OTHER).header(org.springframework.http.HttpHeaders.LOCATION, "/dashboard")
                        .header("Set-Cookie", cookie.toString())
                        .build();
            } else {
                return ResponseEntity.ok()
                        .header("Set-Cookie", cookie.toString())
                        .body(Map.of("token", token, "role", u.getRole().name(), "authorities", authorities));
            }
        } catch (BadCredentialsException ex) {
            // increment fail count
            if (u != null) {
                int fails = u.getFailedLoginCount() + 1;
                u.setFailedLoginCount(fails);
                if (fails >= 5) {
                    u.setLocked(true);
                }
                users.save(u);
            }
            throw ex;
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout() {
        ResponseCookie cookie = ResponseCookie.from("ACCESS_TOKEN", "")
                .httpOnly(true).secure(false).sameSite("Lax").path("/").maxAge(0).build();
        return org.springframework.http.ResponseEntity.status(org.springframework.http.HttpStatus.SEE_OTHER).header(org.springframework.http.HttpHeaders.LOCATION, "/login")
                .header("Set-Cookie", cookie.toString())
                .build();
    }
}
