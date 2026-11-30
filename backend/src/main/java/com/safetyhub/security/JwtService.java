package com.safetyhub.security;

import java.time.Instant;
import java.util.Date;
import java.util.List;

import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import com.safetyhub.exception.ApiException;
import com.safetyhub.exception.ErrorCode;
import com.safetyhub.config.SafetyHubProperties;
import com.safetyhub.pojo.entity.UserEntity;
import com.safetyhub.mapper.UserMapper;

@Service
public class JwtService {
    public static final String COOKIE = "safetyhub_token";

    private final SafetyHubProperties properties;
    private final UserMapper userMapper;
    private byte[] secret;

    public JwtService(SafetyHubProperties properties, UserMapper userMapper) {
        this.properties = properties;
        this.userMapper = userMapper;
    }

    @PostConstruct
    void checkSecret() {
        secret = properties.getJwt().getSecret().getBytes(java.nio.charset.StandardCharsets.UTF_8);
        if (secret.length < 32) {
            throw new IllegalStateException("safetyhub.jwt.secret 至少需要 32 字节");
        }
    }

    public String issue(UserEntity user) {
        try {
            Instant now = Instant.now();
            JWTClaimsSet claims = new JWTClaimsSet.Builder()
                    .subject(String.valueOf(user.getId()))
                    .claim("ver", user.getTokenVersion())
                    .issueTime(Date.from(now))
                    .expirationTime(Date.from(now.plus(properties.getJwt().getTtl())))
                    .build();
            SignedJWT jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claims);
            jwt.sign(new MACSigner(secret));
            return jwt.serialize();
        } catch (ApiException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new ApiException(ErrorCode.INTERNAL_ERROR, "无法创建登录凭证");
        }
    }

    public UsernamePasswordAuthenticationToken authenticate(String token) {
        try {
            SignedJWT jwt = SignedJWT.parse(token);
            if (!jwt.verify(new MACVerifier(secret))) {
                throw new ApiException(ErrorCode.UNAUTHORIZED, "登录已失效");
            }
            Date expiration = jwt.getJWTClaimsSet().getExpirationTime();
            if (expiration == null || expiration.before(new Date())) {
                throw new ApiException(ErrorCode.UNAUTHORIZED, "登录已失效");
            }
            long userId = Long.parseLong(jwt.getJWTClaimsSet().getSubject());
            int version = jwt.getJWTClaimsSet().getIntegerClaim("ver");
            UserEntity user = userMapper.selectById(userId);
            if (user == null || !Boolean.TRUE.equals(user.getEnabled()) || user.getTokenVersion() == null
                    || user.getTokenVersion() != version) {
                throw new ApiException(ErrorCode.UNAUTHORIZED, "登录已失效");
            }
            AuthUser principal = new AuthUser(user.getId(), user.getUsername(), user.getDisplayName(), user.getRole());
            return new UsernamePasswordAuthenticationToken(principal, null,
                    List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name())));
        } catch (ApiException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new ApiException(ErrorCode.UNAUTHORIZED, "登录已失效");
        }
    }

    public void writeCookie(HttpServletResponse response, String token) {
        ResponseCookie cookie = ResponseCookie.from(COOKIE, token)
                .httpOnly(true)
                .secure(properties.getJwt().isSecureCookie())
                .sameSite("Strict")
                .path("/")
                .maxAge(properties.getJwt().getTtl())
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

    public void clearCookie(HttpServletResponse response) {
        ResponseCookie cookie = ResponseCookie.from(COOKIE, "")
                .httpOnly(true)
                .secure(properties.getJwt().isSecureCookie())
                .sameSite("Strict")
                .path("/")
                .maxAge(0)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }
}
