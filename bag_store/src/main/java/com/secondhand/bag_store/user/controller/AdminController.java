package com.secondhand.bag_store.user.controller;

import com.secondhand.bag_store.common.exception.BadRequestException;
import com.secondhand.bag_store.common.exception.ResourceNotFoundException;
import com.secondhand.bag_store.user.dto.UserResponse;
import com.secondhand.bag_store.user.entity.Role;
import com.secondhand.bag_store.user.entity.User;
import com.secondhand.bag_store.user.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/users")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UserRepository userRepository;

    public AdminController(
            UserRepository userRepository
    ) {
        this.userRepository = userRepository;
    }

    @GetMapping
    public ResponseEntity<Page<UserResponse>> getUsers(
            @PageableDefault(
                    size = 20,
                    sort = "createdAt"
            )
            Pageable pageable
    ) {

        return ResponseEntity.ok(
                userRepository
                        .findAll(pageable)
                        .map(this::mapToResponse)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUser(
            @PathVariable Long id
    ) {

        User user =
                userRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "کاربر پیدا نشد"
                                )
                        );

        return ResponseEntity.ok(
                mapToResponse(user)
        );
    }

    @PatchMapping("/{id}/enable")
    public ResponseEntity<Void> enableUser(
            @PathVariable Long id
    ) {

        User user =
                findUser(id);

        user.setEnabled(true);

        userRepository.save(user);

        return ResponseEntity.noContent()
                .build();
    }

    @PatchMapping("/{id}/disable")
    public ResponseEntity<Void> disableUser(
            @PathVariable Long id
    ) {

        User user =
                findUser(id);

        user.setEnabled(false);

        userRepository.save(user);

        return ResponseEntity.noContent()
                .build();
    }

    @PatchMapping("/{id}/role")
    public ResponseEntity<Void> changeRole(
            @PathVariable Long id,
            @RequestParam Role role
    ) {

        if (role == null) {

            throw new BadRequestException(
                    "Role is required"
            );
        }

        User user =
                findUser(id);

        user.setRole(role);

        userRepository.save(user);

        return ResponseEntity.noContent()
                .build();
    }

    private User findUser(
            Long id
    ) {

        return userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "کاربر پیدا نشد"
                        )
                );
    }

    private UserResponse mapToResponse(
            User user
    ) {

        UserResponse response =
                new UserResponse();

        response.setId(
                user.getId()
        );

        response.setFirstName(
                user.getFirstName()
        );

        response.setLastName(
                user.getLastName()
        );

        response.setEmail(
                user.getEmail()
        );

        response.setPhone(
                user.getPhone()
        );

        response.setRole(
                user.getRole()
        );

        response.setEnabled(
                user.isEnabled()
        );

        response.setEmailVerified(
                user.isEmailVerified()
        );

        response.setCreatedAt(
                user.getCreatedAt()
        );

        return response;
    }
}