package com.itpc.server.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;
import java.util.Locale;

@Service
public class EmailService {
    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private TemplateEngine templateEngine;

    public void sendPasswordRecoveryEmail(String to, String token, String appUrl) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setTo(to);
        helper.setSubject("ITPC - Recuperación de Contraseña");

        // Prepare the evaluation context
        Context context = new Context(Locale.getDefault());
        context.setVariable("recoveryLink", appUrl + "/reset-password?token=" + token);

        // Create the HTML body using Thymeleaf
        String htmlContent = templateEngine.process("password-recovery", context);

        helper.setText(htmlContent, true);
        mailSender.send(message);
    }

    public void sendNewUserEmail(String to, String username, String tempPassword, String appUrl) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setTo(to);
        helper.setSubject("Bienvenido al Sistema ITPC");

        Context context = new Context(Locale.getDefault());
        context.setVariable("username", username);
        context.setVariable("tempPassword", tempPassword);
        context.setVariable("loginLink", appUrl + "/login");

        String htmlContent = templateEngine.process("new-user", context);

        helper.setText(htmlContent, true);
        mailSender.send(message);
    }
}