package tn.chifaa.api.security;

import java.time.Duration;
import java.time.Instant;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

/** Crée les jetons de connexion signés : identifiant, type de compte et dates, rien d'autre. */
@Component
public class TokenFactory {

    /** Champ du jeton qui dit s'il s'agit d'une utilisatrice ou du personnel. */
    public static final String ACCOUNT_TYPE = "account_type";
    public static final String USER = "USER";
    public static final String STAFF = "STAFF";

    private final JwtEncoder jwtEncoder;
    private final Duration tokenTtl;

    public TokenFactory(JwtEncoder jwtEncoder, @Value("${chifaa.jwt.ttl:PT12H}") Duration tokenTtl) {
        this.jwtEncoder = jwtEncoder;
        this.tokenTtl = tokenTtl;
    }

    public String forUser(String userPid) {
        return create(userPid, USER);
    }

    public String forStaff(String staffId) {
        return create(staffId, STAFF);
    }

    private String create(String subject, String accountType) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder().subject(subject).claim(ACCOUNT_TYPE, accountType)
                .issuedAt(now).expiresAt(now.plus(tokenTtl)).build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}
