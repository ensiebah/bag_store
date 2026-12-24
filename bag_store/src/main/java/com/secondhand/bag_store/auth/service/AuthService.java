package com.secondhand.bag_store.auth.service;

import com.secondhand.bag_store.auth.entity.TokenType;
import com.secondhand.bag_store.auth.entity.VerificationToken;
import com.secondhand.bag_store.auth.repository.VerificationTokenRepository;
import com.secondhand.bag_store.auth.security.JwtService;
import com.secondhand.bag_store.common.exception.BadRequestException;
import com.secondhand.bag_store.common.exception.ResourceNotFoundException;
import com.secondhand.bag_store.user.dto.LoginRequest;
import com.secondhand.bag_store.user.dto.LoginResponse;
import com.secondhand.bag_store.user.dto.RegisterRequest;
import com.secondhand.bag_store.user.dto.UserResponse;
import com.secondhand.bag_store.user.entity.Role;
import com.secondhand.bag_store.user.entity.User;
import com.secondhand.bag_store.user.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@Transactional
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final JwtService jwtService;
    private final VerificationTokenRepository tokenRepository;
    private final MailService mailService;
    private final String frontendUrl;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            UserDetailsService userDetailsService,
            JwtService jwtService,
            VerificationTokenRepository tokenRepository,
            MailService mailService,
            @Value("${app.frontend.url}") String frontendUrl
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.jwtService = jwtService;
        this.tokenRepository = tokenRepository;
        this.mailService = mailService;
        this.frontendUrl = frontendUrl;
    }

    public LoginResponse register(
            RegisterRequest request
    ) {

        String email =
                normalizeEmail(
                        request.getEmail()
                );

        if (userRepository.existsByEmail(email)) {

            throw new BadRequestException(
                    "Email is already in use"
            );
        }

        String phone =
                normalizePhone(
                        request.getPhone()
                );

        if (phone != null
                && userRepository.existsByPhone(phone)) {

            throw new BadRequestException(
                    "Phone is already in use"
            );
        }

        User user =
                new User();

        user.setFirstName(
                requireText(
                        request.getFirstName(),
                        "First name"
                )
        );

        user.setLastName(
                requireText(
                        request.getLastName(),
                        "Last name"
                )
        );

        user.setEmail(email);

        user.setPhone(phone);

        user.setPassword(
                passwordEncoder.encode(
                        request.getPassword()
                )
        );

        /*
         * NEVER accept Role from RegisterRequest.
         */
        user.setRole(Role.USER);

        user.setEnabled(true);

        user.setEmailVerified(false);

        User savedUser =
                userRepository.save(user);

        issueVerificationEmail(savedUser);

        UserDetails userDetails =
                userDetailsService
                        .loadUserByUsername(
                                savedUser.getEmail()
                        );

        String token =
                jwtService.generateToken(
                        userDetails
                );

        return new LoginResponse(
                token,
                mapToResponse(savedUser)
        );
    }

    public LoginResponse login(
            LoginRequest request
    ) {

        String email =
                normalizeEmail(
                        request.getEmail()
                );

        try {

            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            email,
                            request.getPassword()
                    )
            );

        } catch (AuthenticationException exception) {

            throw new BadCredentialsException(
                    "Invalid email or password"
            );
        }

        User user =
                userRepository
                        .findByEmail(email)
                        .orElseThrow(() ->
                                new BadCredentialsException(
                                        "Invalid email or password"
                                )
                        );

        if (!user.isEnabled()) {

            throw new BadCredentialsException(
                    "User account is disabled"
            );
        }

        UserDetails userDetails =
                userDetailsService
                        .loadUserByUsername(
                                email
                        );

        String token =
                jwtService.generateToken(
                        userDetails
                );

        return new LoginResponse(
                token,
                mapToResponse(user)
        );
    }

    /**
     * Always returns normally, whether or not the email belongs to a
     * real account - this is deliberate (a "no such email" response
     * would let anyone probe which addresses are registered).
     */
    public void forgotPassword(String rawEmail) {

        String email = normalizeEmail(rawEmail);

        userRepository.findByEmail(email).ifPresent(user -> {

            VerificationToken token = new VerificationToken();
            token.setToken(UUID.randomUUID().toString());
            token.setType(TokenType.PASSWORD_RESET);
            token.setExpiresAt(LocalDateTime.now().plusHours(1));
            token.setUser(user);
            tokenRepository.save(token);

            String link = frontendUrl + "/reset-password?token=" + token.getToken();

            mailService.send(
                    user.getEmail(),
                    "بازیابی رمز عبور کیف مقدم",
                    "برای تنظیم رمز عبور جدید روی لینک زیر کلیک کنید (تا ۱ ساعت معتبر است):\n\n"
                            + link
                            + "\n\nاگر این درخواست را شما نداده‌اید، این ایمیل را نادیده بگیرید."
            );
        });
    }

    public void resetPassword(String rawToken, String newPassword) {

        VerificationToken token = tokenRepository
                .findByTokenAndType(rawToken, TokenType.PASSWORD_RESET)
                .orElseThrow(() -> new BadRequestException("لینک بازیابی رمز عبور نامعتبر است"));

        if (!token.isUsable()) {

            throw new BadRequestException("لینک بازیابی رمز عبور نامعتبر یا منقضی شده است");
        }

        User user = token.getUser();

        user.setPassword(passwordEncoder.encode(newPassword));

        userRepository.save(user);

        token.setUsed(true);

        tokenRepository.save(token);
    }

    public void verifyEmail(String rawToken) {

        VerificationToken token = tokenRepository
                .findByTokenAndType(rawToken, TokenType.EMAIL_VERIFICATION)
                .orElseThrow(() -> new BadRequestException("لینک تایید ایمیل نامعتبر است"));

        if (!token.isUsable()) {

            throw new BadRequestException("لینک تایید ایمیل نامعتبر یا منقضی شده است");
        }

        User user = token.getUser();

        user.setEmailVerified(true);

        userRepository.save(user);

        token.setUsed(true);

        tokenRepository.save(token);
    }

    public void resendVerificationEmail(String authenticatedEmail) {

        User user = userRepository
                .findByEmail(normalizeEmail(authenticatedEmail))
                .orElseThrow(() -> new ResourceNotFoundException("کاربر پیدا نشد"));

        if (user.isEmailVerified()) {

            throw new BadRequestException("ایمیل قبلاً تایید شده است");
        }

        issueVerificationEmail(user);
    }

    private void issueVerificationEmail(User user) {

        VerificationToken token = new VerificationToken();
        token.setToken(UUID.randomUUID().toString());
        token.setType(TokenType.EMAIL_VERIFICATION);
        token.setExpiresAt(LocalDateTime.now().plusHours(24));
        token.setUser(user);
        tokenRepository.save(token);

        String link = frontendUrl + "/verify-email?token=" + token.getToken();

        mailService.send(
                user.getEmail(),
                "تایید ایمیل - کیف مقدم",
                "برای تایید ایمیل خود روی لینک زیر کلیک کنید (تا ۲۴ ساعت معتبر است):\n\n" + link
        );
    }

    private String normalizeEmail(
            String email
    ) {

        if (email == null
                || email.isBlank()) {

            throw new BadRequestException(
                    "Email is required"
            );
        }

        return email.trim()
                .toLowerCase();
    }

    private String normalizePhone(
            String phone
    ) {

        if (phone == null
                || phone.isBlank()) {

            return null;
        }

        return phone.trim();
    }

    private String requireText(
            String value,
            String fieldName
    ) {

        if (value == null
                || value.isBlank()) {

            throw new BadRequestException(
                    fieldName + " is required"
            );
        }

        return value.trim();
    }

    private UserResponse mapToResponse(
            User user
    ) {

        return new UserResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getPhone(),
                user.getRole(),
                user.isEnabled(),
                user.isEmailVerified(),
                user.getCreatedAt()
        );
    }
}