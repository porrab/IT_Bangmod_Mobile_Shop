package com.example.backend.services;


import com.example.backend.entities.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

@Service
public class EmailService {
    @Autowired
    private JavaMailSender mailSender;
    @Value("${app.frontend.url}")
    private String frontendUrl;
    @Async
    public void sendVerificationEmail(User user) {
        String token = user.getVerificationToken();
        String verificationUrl = frontendUrl + "/us1/verify-email/?token=" + token;

        Instant expiryInstant = user.getTokenExpiryDate();
        ZonedDateTime bangkokExpiryTime = expiryInstant.atZone(ZoneId.of("Asia/Bangkok"));
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMMM yyyy HH:mm 'น.'", new Locale("th", "TH"));
        String readableExpiryTime = bangkokExpiryTime.format(formatter);


        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("US1IntegratedProject@gmail.com");
        message.setTo(user.getEmail());
        message.setSubject("Please verify your registration in " + readableExpiryTime);
        message.setText("Thank you for registering. Please click the link below to verify your account:\n"
                + verificationUrl);
        System.out.println(message);
        mailSender.send(message);
    }


}
