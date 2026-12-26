package tn.chifaa.api.service.serviceImpl;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import tn.chifaa.api.entity.Consent;
import tn.chifaa.api.entity.Identity;
import tn.chifaa.api.entity.User;
import tn.chifaa.api.repository.ConsentRepository;
import tn.chifaa.api.repository.IdentityRepository;
import tn.chifaa.api.repository.UserRepository;
import tn.chifaa.api.security.IdentityCrypto;
import tn.chifaa.api.service.AccountService;
import tn.chifaa.api.service.OtpService;
import tn.chifaa.api.service.dto.AccountDTO;
import tn.chifaa.api.service.dto.RegisterRequestDTO;
import tn.chifaa.api.service.dto.RegisterResponseDTO;
import tn.chifaa.api.service.mapper.UserMapper;

@Service
public class AccountServiceImpl implements AccountService {

    /** Valeurs de consents.consent_purpose (schema.sql). */
    static final String SERVICE_USE = "Service use";
    static final String HEALTH_DATA = "Health data";
    static final String SURVEY = "Survey";

    private final UserRepository userRepository;
    private final IdentityRepository identityRepository;
    private final ConsentRepository consentRepository;
    private final UserMapper userMapper;
    private final IdentityCrypto crypto;
    private final OtpService otpService;
    private final JwtEncoder jwtEncoder;
    private final Duration tokenTtl;

    public AccountServiceImpl(UserRepository userRepository, IdentityRepository identityRepository,
                              ConsentRepository consentRepository, UserMapper userMapper,
                              IdentityCrypto crypto, OtpService otpService, JwtEncoder jwtEncoder,
                              @Value("${chifaa.jwt.ttl:PT12H}") Duration tokenTtl) {
        this.userRepository = userRepository;
        this.identityRepository = identityRepository;
        this.consentRepository = consentRepository;
        this.userMapper = userMapper;
        this.crypto = crypto;
        this.otpService = otpService;
        this.jwtEncoder = jwtEncoder;
        this.tokenTtl = tokenTtl;
    }

    /** Si une insertion échoue, rien n'est enregistré (rollback des trois tables). */
    @Override
    @Transactional
    public RegisterResponseDTO register(RegisterRequestDTO request) {
        // Règles métier, revérifiées côté serveur même si l'app les applique déjà.
        if (!Boolean.TRUE.equals(request.ageConfirmed18plus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Âge de 18 ans ou plus non confirmé");
        }
        if (!Boolean.TRUE.equals(request.serviceUseConsent())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Compte impossible sans accord pour le service");
        }
        String phoneHash = crypto.hash(request.phone());
        if (identityRepository.existsByPhoneHash(phoneHash)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ce numéro a déjà un compte");
        }
        // Le code SMS doit avoir été vérifié pour ce numéro (jeton à usage unique).
        otpService.consumeVerification(request.phone(), request.verificationToken());
        String now = Instant.now().truncatedTo(ChronoUnit.SECONDS).toString();

        // 1. users : pseudonyme UUID, aucune donnée identifiante.
        User user = userMapper.toEntity(request);
        user.setUserPid(UUID.randomUUID().toString());
        user.setAccessChannel("App");
        user.setRegistrationDate(LocalDate.now(ZoneOffset.UTC).toString());
        user = userRepository.save(user);

        // 2. identities : numéro et surnom chiffrés, empreinte pour retrouver le compte.
        Identity identity = new Identity();
        identity.setIdentityRecordId(UUID.randomUUID().toString());
        identity.setUser(user);
        identity.setPhoneNumberEnc(crypto.encrypt(request.phone()));
        identity.setPhoneHash(phoneHash);
        String nickname = request.nickname() == null ? "" : request.nickname().trim();
        identity.setDisplayNameEnc(nickname.isEmpty() ? null : crypto.encrypt(nickname));
        identity.setCreatedAt(now);
        identityRepository.save(identity);

        // 3. consents : une ligne par accord donné. Un refus n'est pas enregistré
        //    (le schéma n'a que Given, Withdrawn et Expired).
        List<String> purposes = new ArrayList<>();
        purposes.add(SERVICE_USE);
        if (Boolean.TRUE.equals(request.healthDataConsent())) purposes.add(HEALTH_DATA);
        if (Boolean.TRUE.equals(request.surveyConsent())) purposes.add(SURVEY);

        int next = nextConsentNumber();
        for (String purpose : purposes) {
            Consent consent = new Consent();
            consent.setConsentId(String.format("CS-%05d", next++));
            consent.setUser(user);
            consent.setConsentPurpose(purpose);
            consent.setConsentVersion(request.consentVersion());
            consent.setConsentStatus("Given");
            consent.setGivenAt(now);
            consent.setCaptureMethod("In-app");
            consentRepository.save(consent);
        }
        return new RegisterResponseDTO(user.getUserPid(), purposes, createToken(user.getUserPid()));
    }

    @Override
    @Transactional(readOnly = true)
    public String login(String phone, String code) {
        // Le code est vérifié d'abord : on ne révèle pas à une inconnue si un numéro est inscrit.
        otpService.consumeVerification(phone, otpService.verifyCode(phone, code));
        Identity identity = identityRepository.findByPhoneHash(crypto.hash(phone))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Aucun compte pour ce numéro"));
        return createToken(identity.getUser().getUserPid());
    }

    @Override
    @Transactional(readOnly = true)
    public AccountDTO findAccount(String userPid) {
        User user = userRepository.findById(userPid)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Compte introuvable"));
        // Pour chaque finalité, seul le consentement le plus récent compte.
        Map<String, String> latest = new LinkedHashMap<>();
        for (Consent consent : consentRepository.findByUserUserPidOrderByGivenAtAscConsentIdAsc(userPid)) {
            latest.put(consent.getConsentPurpose(), consent.getConsentStatus());
        }
        latest.values().removeIf(status -> !"Given".equals(status));
        return new AccountDTO(userMapper.toDto(user), List.copyOf(latest.keySet()));
    }

    /** Jeton signé : il contient seulement l'identifiant pseudonyme et les dates. */
    private String createToken(String userPid) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(userPid).issuedAt(now).expiresAt(now.plus(tokenTtl)).build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    /** Numéro suivant pour les identifiants 'CS-00001' (format imposé par schema.sql). */
    private int nextConsentNumber() {
        String max = consentRepository.findMaxConsentId();
        return max == null ? 1 : Integer.parseInt(max.substring(3)) + 1;
    }
}
