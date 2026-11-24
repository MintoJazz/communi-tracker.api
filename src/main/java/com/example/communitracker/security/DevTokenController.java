package com.example.communitracker.security;

import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * Emissor de tokens APENAS para demonstração local (perfil "dev").
 * Em produção, o token viria de um provedor OIDC (ex.: Keycloak), nunca da própria API.
 */
@RestController
@RequestMapping("/dev/token")
@Profile("dev")
public class DevTokenController {

    private final JwtEncoder encoder;

    public DevTokenController(JwtEncoder encoder) {
        this.encoder = encoder;
    }

    public record TokenRequest(String subject, List<String> roles) {}

    @PostMapping
    public ResponseEntity<Map<String, String>> issue(@RequestBody TokenRequest request) {
        var now = Instant.now();
        var claims = JwtClaimsSet.builder()
            .issuer("communitracker-dev")
            .subject(request.subject())
            .issuedAt(now)
            .expiresAt(now.plusSeconds(900))
            .claim("roles", request.roles() == null ? List.of() : request.roles())
            .build();
        var header = JwsHeader.with(MacAlgorithm.HS256).build();
        var token = encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return ResponseEntity.ok(Map.of("access_token", token, "token_type", "Bearer", "expires_in", "900"));
    }
}
