package com.secondhand.bag_store.contact.controller;

import com.secondhand.bag_store.auth.service.MailService;
import com.secondhand.bag_store.contact.dto.ContactRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/contact")
public class ContactController {

    private final MailService mailService;
    private final String contactTo;

    public ContactController(
            MailService mailService,
            @Value("${app.mail.contact-to}") String contactTo
    ) {
        this.mailService = mailService;
        this.contactTo = contactTo;
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> submit(
            @Valid @RequestBody ContactRequest request
    ) {
        mailService.send(
                contactTo,
                "پیام جدید از فرم تماس با ما - " + request.getName(),
                "نام: " + request.getName()
                        + "\nایمیل: " + request.getEmail()
                        + "\n\nپیام:\n" + request.getMessage()
        );

        return ResponseEntity.ok(
                Map.of("message", "پیام شما ارسال شد.")
        );
    }
}
