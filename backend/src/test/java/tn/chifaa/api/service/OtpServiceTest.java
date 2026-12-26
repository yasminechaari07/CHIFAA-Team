package tn.chifaa.api.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.server.ResponseStatusException;

/** Code SMS simulé : validité, essais limités, jeton à usage unique. Numéros fictifs. */
@SpringBootTest
class OtpServiceTest {

    private static final String PHONE = "+21600000001";

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) throws Exception {
        Path db = Files.createTempFile("chifaa-otp-test", ".db");
        registry.add("spring.datasource.url", () -> "jdbc:sqlite:" + db + "?foreign_keys=on");
        registry.add("chifaa.crypto.aes-key", () -> "MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=");
        registry.add("chifaa.crypto.hmac-key", () -> "ZmVkY2JhOTg3NjU0MzIxMGZlZGNiYTk4NzY1NDMyMTA=");
        registry.add("chifaa.jwt.key", () -> "YWJjZGVmMDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODk=");
    }

    @Autowired OtpService otpService;
    @MockitoBean SmsService smsService;

    @BeforeEach
    void smsAlwaysSent() {
        when(smsService.send(anyString())).thenReturn(true);
    }

    private String lastCode() {
        ArgumentCaptor<String> sms = ArgumentCaptor.forClass(String.class);
        verify(smsService, atLeastOnce()).send(sms.capture());
        return sms.getValue().replaceAll(".*est ([0-9]{6}).*", "$1");
    }

    private static String wrong(String code) {
        return code.equals("000000") ? "111111" : "000000";
    }

    private static HttpStatus statusOf(Runnable action) {
        ResponseStatusException error = assertThrows(ResponseStatusException.class, action::run);
        return HttpStatus.valueOf(error.getStatusCode().value());
    }

    @Test
    void smsContainsASixDigitCodeButNotThePhoneNumber() {
        assertEquals(300, otpService.sendCode(PHONE));
        ArgumentCaptor<String> sms = ArgumentCaptor.forClass(String.class);
        verify(smsService).send(sms.capture());
        assertTrue(sms.getValue().matches(".*est [0-9]{6}\\..*"));
        assertFalse(sms.getValue().contains(PHONE));
    }

    @Test
    void rightCodeGivesASingleUseToken() {
        otpService.sendCode(PHONE);
        String token = otpService.verifyCode(PHONE, lastCode());
        assertDoesNotThrow(() -> otpService.consumeVerification(PHONE, token));
        // Deuxième utilisation refusée.
        assertEquals(HttpStatus.FORBIDDEN, statusOf(() -> otpService.consumeVerification(PHONE, token)));
    }

    @Test
    void tokenOnlyWorksForItsOwnNumber() {
        otpService.sendCode(PHONE);
        String token = otpService.verifyCode(PHONE, lastCode());
        assertEquals(HttpStatus.FORBIDDEN, statusOf(() -> otpService.consumeVerification("+21600000002", token)));
    }

    @Test
    void wrongCodeIsRefusedThenBlockedAfterFiveTries() {
        otpService.sendCode(PHONE);
        String bad = wrong(lastCode());
        for (int i = 0; i < 4; i++) {
            assertEquals(HttpStatus.BAD_REQUEST, statusOf(() -> otpService.verifyCode(PHONE, bad)));
        }
        assertEquals(HttpStatus.TOO_MANY_REQUESTS, statusOf(() -> otpService.verifyCode(PHONE, bad)));
        // Le code est alors annulé : il faut en demander un nouveau.
        assertEquals(HttpStatus.GONE, statusOf(() -> otpService.verifyCode(PHONE, bad)));
    }

    @Test
    void codeIsUsableOnlyOnce() {
        otpService.sendCode(PHONE);
        String code = lastCode();
        otpService.verifyCode(PHONE, code);
        assertEquals(HttpStatus.GONE, statusOf(() -> otpService.verifyCode(PHONE, code)));
    }

    @Test
    void newCodeReplacesTheOldOne() {
        otpService.sendCode(PHONE);
        String first = lastCode();
        otpService.sendCode(PHONE);
        String second = lastCode();
        if (!first.equals(second)) {
            assertEquals(HttpStatus.BAD_REQUEST, statusOf(() -> otpService.verifyCode(PHONE, first)));
        }
        assertDoesNotThrow(() -> otpService.verifyCode(PHONE, second));
    }

    @Test
    void noCodeRequestedMeansGone() {
        assertEquals(HttpStatus.GONE, statusOf(() -> otpService.verifyCode("+21600000009", "123456")));
    }
}
