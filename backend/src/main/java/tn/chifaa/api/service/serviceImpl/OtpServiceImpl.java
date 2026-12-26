package tn.chifaa.api.service.serviceImpl;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import tn.chifaa.api.security.IdentityCrypto;
import tn.chifaa.api.service.OtpService;
import tn.chifaa.api.service.SmsService;

/**
 * Codes gardés en mémoire seulement (perdus au redémarrage), sous forme d'empreinte :
 * ni le numéro ni le code n'y sont en clair.
 */
@Service
public class OtpServiceImpl implements OtpService {

    private static final Logger log = LoggerFactory.getLogger(OtpServiceImpl.class);

    private record Pending(String codeHash, Instant expiresAt, int failedAttempts) {}
    private record Verified(String token, Instant expiresAt) {}

    private final Map<String, Pending> pending = new ConcurrentHashMap<>();
    private final Map<String, Verified> verified = new ConcurrentHashMap<>();
    private final SecureRandom random = new SecureRandom();

    private final SmsService smsService;
    private final IdentityCrypto crypto;
    private final Duration codeTtl;
    private final int maxAttempts;
    private final Duration verifiedTtl;

    public OtpServiceImpl(SmsService smsService, IdentityCrypto crypto,
                          @Value("${chifaa.otp.ttl:PT5M}") Duration codeTtl,
                          @Value("${chifaa.otp.max-attempts:5}") int maxAttempts,
                          @Value("${chifaa.otp.verified-ttl:PT15M}") Duration verifiedTtl) {
        this.smsService = smsService;
        this.crypto = crypto;
        this.codeTtl = codeTtl;
        this.maxAttempts = maxAttempts;
        this.verifiedTtl = verifiedTtl;
    }

    @Override
    public synchronized long sendCode(String phone) {
        String key = crypto.hash(phone);
        String code = String.format("%06d", random.nextInt(1_000_000));
        // Un nouveau code remplace l'ancien et annule une vérification précédente.
        pending.put(key, new Pending(codeHash(key, code), Instant.now().plus(codeTtl), 0));
        verified.remove(key);

        String text = "CHIFAA : votre code de verification est " + code
                + ". Il expire dans " + codeTtl.toMinutes() + " minutes. Ne le partagez pas.";
        if (!smsService.send(text)) {
            // Solution de secours pour pouvoir tester quand l'émulateur n'est pas lancé.
            log.warn("SMS non envoyé à l'émulateur. Code de test : {}", code);
        }
        return codeTtl.toSeconds();
    }

    @Override
    public synchronized String verifyCode(String phone, String code) {
        String key = crypto.hash(phone);
        Pending current = pending.get(key);
        if (current == null || Instant.now().isAfter(current.expiresAt())) {
            pending.remove(key);
            throw new ResponseStatusException(HttpStatus.GONE, "Code expiré : demandez-en un nouveau");
        }
        if (!sameText(current.codeHash(), codeHash(key, code))) {
            int failed = current.failedAttempts() + 1;
            if (failed >= maxAttempts) {
                pending.remove(key);
                throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                        "Trop d'essais : demandez un nouveau code");
            }
            pending.put(key, new Pending(current.codeHash(), current.expiresAt(), failed));
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Code incorrect");
        }
        pending.remove(key);
        String token = UUID.randomUUID().toString();
        verified.put(key, new Verified(token, Instant.now().plus(verifiedTtl)));
        return token;
    }

    @Override
    public synchronized void consumeVerification(String phone, String verificationToken) {
        String key = crypto.hash(phone);
        Verified current = verified.get(key);
        if (current == null || verificationToken == null
                || Instant.now().isAfter(current.expiresAt())
                || !sameText(current.token(), verificationToken)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Numéro non vérifié");
        }
        verified.remove(key);
    }

    private String codeHash(String phoneKey, String code) {
        return crypto.hash(phoneKey + ":" + code);
    }

    /** Comparaison en temps constant. */
    private static boolean sameText(String a, String b) {
        return MessageDigest.isEqual(a.getBytes(StandardCharsets.UTF_8), b.getBytes(StandardCharsets.UTF_8));
    }
}
