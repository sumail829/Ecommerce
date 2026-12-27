package com.suman.ecommerce.user;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import org.springframework.http.HttpStatus;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class OtpService {
    private final UserRepository repository;
    private final JavaMailSender mailSender;
    private final SecureRandom random = new SecureRandom();
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public OtpService(UserRepository repository, JavaMailSender mailSender) {
        this.repository = repository;
        this.mailSender = mailSender;
    }

    public void send(User user) {
        String otp = String.format("%06d", random.nextInt(1_000_000));
        user.setOtp(encoder.encode(otp), Instant.now().plus(Duration.ofMinutes(10)));
        repository.save(user);

        SimpleMailMessage mail = new SimpleMailMessage();
        mail.setTo(user.getEmail());
        mail.setSubject("Your verification code");
        mail.setText("Your code is " + otp + ". It expires in 10 minutes.");
        mailSender.send(mail);
    }

    public void verify(User user, String otp) {
        if (user.getOtpHash() == null || Instant.now().isAfter(user.getOtpExpiresAt())
                || user.getOtpAttempts() >= 5) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Code expired, request a new one");
        }
        if (!encoder.matches(otp, user.getOtpHash())) {
            user.addFailedAttempt();
            repository.save(user);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Wrong code");
        }
        user.verify();
        repository.save(user);
    }
}