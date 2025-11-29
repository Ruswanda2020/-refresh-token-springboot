package com.ondev.spring_security_refresh_token.controllers;

import com.ondev.spring_security_refresh_token.services.UserService;
import com.ondev.spring_security_refresh_token.utils.JwtUtil;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class TokenController {

    private final JwtUtil jwtUtil;
    private final UserService userService;

    public TokenController(JwtUtil jwtUtil, UserService userService) {
        this.jwtUtil = jwtUtil;
        this.userService = userService;
    }

    @PostMapping("/token/refresh")
    public ResponseEntity<?> refreshToken(HttpServletRequest request, HttpServletResponse response) {
        Cookie[] cookies = request.getCookies();
        String refreshToken = null;
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("refresh_token".equals(cookie.getName())) {
                    refreshToken = cookie.getValue();
                    break;
                }
            }
        }

        if (refreshToken != null) {
            try {
                String username = jwtUtil.getUsernameFromToken(refreshToken);
                UserDetails userDetails = userService.loadUserByUsername(username);
                if (jwtUtil.validateToken(refreshToken, userDetails)) {
                    String newAccessToken = jwtUtil.generateToken(userDetails);

                    Cookie accessTokenCookie = new Cookie("access_token", newAccessToken);
                    accessTokenCookie.setHttpOnly(true);
                    accessTokenCookie.setPath("/");
                    response.addCookie(accessTokenCookie);

                    return ResponseEntity.ok(Map.of("accessToken", newAccessToken));
                }
            } catch (Exception e) {
                // Invalid token
            }
        }

        return ResponseEntity.badRequest().body("Invalid refresh token");
    }
}