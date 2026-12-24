package com.secondhand.bag_store.user.service;

import com.secondhand.bag_store.common.exception.BadRequestException;
import com.secondhand.bag_store.common.exception.ResourceNotFoundException;
import com.secondhand.bag_store.user.dto.UpdateProfileRequest;
import com.secondhand.bag_store.user.dto.UserResponse;
import com.secondhand.bag_store.user.entity.User;
import com.secondhand.bag_store.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;

    public UserService(
            UserRepository userRepository
    ) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public UserResponse getUserById(
            Long userId
    ) {

        User user =
                userRepository.findById(userId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "کاربر پیدا نشد"
                                )
                        );

        return mapToResponse(user);
    }

    @Transactional(readOnly = true)
    public UserResponse getUserByEmail(
            String email
    ) {

        String normalizedEmail =
                normalizeEmail(email);

        User user =
                userRepository
                        .findByEmail(normalizedEmail)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "کاربر پیدا نشد"
                                )
                        );

        return mapToResponse(user);
    }

    public UserResponse updateProfile(
            Long userId,
            UpdateProfileRequest request
    ) {

        User user =
                userRepository.findById(userId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "کاربر پیدا نشد"
                                )
                        );

        if (request.getFirstName() != null) {

            String firstName =
                    request.getFirstName().trim();

            if (firstName.isBlank()) {

                throw new BadRequestException(
                        "نام نمیتواند خالی باشد"
                );
            }

            user.setFirstName(firstName);
        }

        if (request.getLastName() != null) {

            String lastName =
                    request.getLastName().trim();

            if (lastName.isBlank()) {

                throw new BadRequestException(
                        "نام خانوادگی نمیتواند خالی باشد"
                );
            }

            user.setLastName(lastName);
        }

        if (request.getEmail() != null) {

            String email =
                    normalizeEmail(
                            request.getEmail()
                    );

            if (!email.equalsIgnoreCase(
                    user.getEmail()
            )) {

                if (userRepository
                        .existsByEmail(email)) {

                    throw new BadRequestException(
                            "ایمیل از قبل ثبت نام کرده است"
                    );
                }

                user.setEmail(email);
            }
        }

        if (request.getPhone() != null) {

            String phone =
                    request.getPhone().trim();

            if (phone.isBlank()) {
                phone = null;
            }

            if (phone != null
                    && !phone.equals(
                    user.getPhone()
            )
                    && userRepository.existsByPhone(
                    phone
            )) {

                throw new BadRequestException(
                        "شماره تلفن از قبل ثبت نام کرده است"
                );
            }

            user.setPhone(phone);
        }

        User savedUser =
                userRepository.save(user);

        return mapToResponse(savedUser);
    }

    @Transactional(readOnly = true)
    public boolean existsByEmail(
            String email
    ) {

        return userRepository.existsByEmail(
                normalizeEmail(email)
        );
    }

    private String normalizeEmail(
            String email
    ) {

        if (email == null
                || email.isBlank()) {

            throw new BadRequestException(
                    "ایمیل الزامی است"
            );
        }

        return email.trim()
                .toLowerCase();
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