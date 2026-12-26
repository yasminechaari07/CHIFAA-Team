package tn.chifaa.api.service.serviceImpl;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import tn.chifaa.api.service.SmsService;

/**
 * SMS simulé : envoyé à l'émulateur Android avec « adb emu sms send ».
 * Le message arrive dans la notification et l'app Messages de l'émulateur.
 */
@Service
public class EmulatorSmsServiceImpl implements SmsService {

    private static final Logger log = LoggerFactory.getLogger(EmulatorSmsServiceImpl.class);

    private final String adb;
    private final String emulatorSerial;
    private final String sender;

    public EmulatorSmsServiceImpl(@Value("${chifaa.sms.adb-path:}") String adbPath,
                                  @Value("${chifaa.sms.emulator-serial:}") String emulatorSerial,
                                  @Value("${chifaa.sms.sender:12345}") String sender) {
        this.adb = adbPath.isBlank() ? findAdb() : adbPath;
        this.emulatorSerial = emulatorSerial;
        this.sender = sender;
    }

    /** adb n'est souvent pas dans le PATH : on le cherche dans le SDK Android. */
    private static String findAdb() {
        String exe = System.getProperty("os.name").toLowerCase().contains("win") ? "adb.exe" : "adb";
        List<String> sdks = new ArrayList<>();
        for (String variable : List.of("ANDROID_HOME", "ANDROID_SDK_ROOT")) {
            String value = System.getenv(variable);
            if (value != null && !value.isBlank()) sdks.add(value);
        }
        String localAppData = System.getenv("LOCALAPPDATA");
        if (localAppData != null) sdks.add(localAppData + "/Android/Sdk");
        sdks.add(System.getProperty("user.home") + "/Library/Android/sdk");
        sdks.add(System.getProperty("user.home") + "/Android/Sdk");
        for (String sdk : sdks) {
            Path candidate = Path.of(sdk, "platform-tools", exe);
            if (Files.isRegularFile(candidate)) return candidate.toString();
        }
        return "adb";
    }

    @Override
    public boolean send(String text) {
        List<String> command = new ArrayList<>(List.of(adb));
        if (!emulatorSerial.isBlank()) command.addAll(List.of("-s", emulatorSerial));
        command.addAll(List.of("emu", "sms", "send", sender, text));
        try {
            Process process = new ProcessBuilder(command).redirectErrorStream(true).start();
            if (!process.waitFor(10, TimeUnit.SECONDS)) {
                process.destroyForcibly();
                log.warn("adb ne répond pas (10 s)");
                return false;
            }
            String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8).trim();
            if (process.exitValue() != 0 || output.contains("KO") || output.contains("error")) {
                log.warn("Envoi du SMS à l'émulateur impossible : {}", output);
                return false;
            }
            log.info("SMS envoyé à l'émulateur");
            return true;
        } catch (IOException e) {
            log.warn("adb introuvable ({}). Réglez chifaa.sms.adb-path.", adb);
            return false;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }
}
