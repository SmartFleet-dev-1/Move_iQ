package com.edutech.service;

import java.time.LocalDateTime;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

import com.edutech.dto.CaptchaResponse;

@Service
public class CaptchaService {

    private static final int CAPTCHA_EXPIRY_MINUTES = 5;

    private final ConcurrentHashMap<String, CaptchaData> captchaStore =
            new ConcurrentHashMap<String, CaptchaData>();

    private final Random random = new Random();

    public CaptchaResponse generateCaptcha() {

        int numberOne = random.nextInt(10) + 1;
        int numberTwo = random.nextInt(10) + 1;

        int answer = numberOne + numberTwo;

        String captchaId = UUID.randomUUID().toString();
        String question = numberOne + " + " + numberTwo + " = ?";

        CaptchaData captchaData = new CaptchaData(
                String.valueOf(answer),
                LocalDateTime.now().plusMinutes(CAPTCHA_EXPIRY_MINUTES)
        );

        captchaStore.put(captchaId, captchaData);

        return new CaptchaResponse(captchaId, question);
    }

    public boolean validateCaptcha(String captchaId, String captchaAnswer) {

        if (captchaId == null || captchaAnswer == null) {
            return false;
        }

        CaptchaData captchaData = captchaStore.get(captchaId);

        if (captchaData == null) {
            return false;
        }

        if (captchaData.getExpiryTime().isBefore(LocalDateTime.now())) {
            captchaStore.remove(captchaId);
            return false;
        }

        boolean valid = captchaData.getAnswer().equals(captchaAnswer.trim());

        captchaStore.remove(captchaId);

        return valid;
    }

    private static class CaptchaData {

        private String answer;
        private LocalDateTime expiryTime;

        public CaptchaData(String answer, LocalDateTime expiryTime) {
            this.answer = answer;
            this.expiryTime = expiryTime;
        }

        public String getAnswer() {
            return answer;
        }

        public LocalDateTime getExpiryTime() {
            return expiryTime;
        }
    }
}