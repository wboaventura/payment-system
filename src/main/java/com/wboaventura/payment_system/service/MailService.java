package com.wboaventura.payment_system.service;

import com.wboaventura.payment_system.entity.User;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Service
@RequiredArgsConstructor
public class MailService {

    private final JavaMailSender emailSender;

    @Value("${app.verify-url}")
    private String verifyURL;

    @Value("${spring.mail.username}")
    private String fromAddress;

    public void sendVerificationEmail(User user) throws MessagingException, IOException {



        String toAddres = user.getEmail();
        String senderName = "Boaventura-Pay";
        String subject = "Por favor verifique sua conta";

        String content = new ClassPathResource("templates/verification-email.html")
                .getContentAsString(StandardCharsets.UTF_8);


        MimeMessage message = emailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message);

        helper.setFrom(fromAddress, senderName);
        helper.setTo(toAddres);
        helper.setSubject(subject);

        content = content.replace("[[NAME]]", user.getName());
        String verifyURL = this.verifyURL + user.getVerificationCode();

        content = content.replace("[[URL]]", verifyURL);

        helper.setText(content, true);

        emailSender.send(message);
    }


}
