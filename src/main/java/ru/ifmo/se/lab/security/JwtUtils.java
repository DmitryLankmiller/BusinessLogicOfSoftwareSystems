package ru.ifmo.se.lab.security;

import java.util.Date;
import java.util.List;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import ru.ifmo.se.lab.model.AppRole;

@Component
@Slf4j
public class JwtUtils {
    @Value("${ru.ifmo.se.app.jwt-secret}")
    private String jwtSecret;

    @Value("${ru.ifmo.se.app.jwt-expiration-ms}")
    private int jwtExpirationMs;

    private SecretKey key;
    private JwtParser jwtParser;

    @PostConstruct
    public void init() {
        byte[] bytes = Decoders.BASE64.decode(jwtSecret);
        this.key = Keys.hmacShaKeyFor(bytes);
        this.jwtParser = Jwts.parser()
                .verifyWith(key)
                .build();
    }

    public String generateJwtToken(Authentication authentication) {

        UserDetailsImpl userPrincipal = (UserDetailsImpl) authentication.getPrincipal();

        return Jwts.builder()
                .subject((userPrincipal.getUsername()))
                .claim("id", userPrincipal.getId())
                .claim("login", userPrincipal.getUsername())
                .claim("email", userPrincipal.getEmail())
                .claim("role", userPrincipal.getAuthorities().stream().findFirst()
                        .orElseThrow(() -> new IllegalStateException("Authenticated user has no role"))
                        .getAuthority())
                .issuedAt(new Date())
                .expiration(new Date((new Date()).getTime() + jwtExpirationMs))
                .signWith(key)
                .compact();
    }

    public UsernamePasswordAuthenticationToken getAuthentication(String authToken) {
        try {
            var claims = jwtParser.parseSignedClaims(authToken).getPayload();
            long id = claims.get("id", Number.class).longValue();
            String login = claims.get("login", String.class);
            String email = claims.get("email", String.class);
            String role = claims.get("role", String.class);
            AppRole.valueOf(role);

            UserDetailsImpl principal = new UserDetailsImpl(
                    id,
                    login,
                    email,
                    null,
                    List.of(new SimpleGrantedAuthority(role)));
            return new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
        } catch (MalformedJwtException e) {
            log.error("Invalid JWT token: {}", e.getMessage());
        } catch (ExpiredJwtException e) {
            log.error("JWT token is expired: {}", e.getMessage());
        } catch (UnsupportedJwtException e) {
            log.error("JWT token is unsupported: {}", e.getMessage());
        } catch (IllegalArgumentException e) {
            log.error("JWT claims string is empty: {}", e.getMessage());
        }

        return null;
    }
}
