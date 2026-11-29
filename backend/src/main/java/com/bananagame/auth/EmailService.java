/*
 * Banana Game – EmailService.java
 * Sends the sign-up code by email, using Gmail (SMTP). The login details are in
 * secrets.properties (spring.mail.username and spring.mail.password), never in the code.
 *
 * CIS046-3 Software for Enterprise
 * Code written with help from Claude (AI assistant, Anthropic) and reviewed by the student.
 */
package com.bananagame.auth;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.bananagame.common.ApiException;

@Service
public class EmailService {

    private final JavaMailSender mailSender;
    private final String fromAddress;

    public EmailService(JavaMailSender mailSender,
                        @Value("${spring.mail.username:}") String fromAddress) {
        this.mailSender = mailSender;
        this.fromAddress = fromAddress;
    }

    public void sendVerificationCode(String to, String code) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromAddress.isBlank() ? "no-reply@banana-game.local" : fromAddress);
        message.setTo(to);
        message.setSubject("Your Banana Game verification code");
        message.setText("Your Banana Game verification code is: " + code + "\n\n"
                + "It expires in 5 minutes. If you did not ask for this, you can ignore this email.");
        try {
            mailSender.send(message);
        } catch (MailException e) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE,
                    "We couldn't send the email right now. Please try again in a moment.");
        }
    }
}
