package com.secondhand.bag_store.user.dto;
import com.secondhand.bag_store.user.entity.Role;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;



@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
/**
 * What we send back to the client for a User.
 * Deliberately has no "password" field - this is the whole reason
 * DTOs exist instead of returning the Entity directly.
 */
public class UserResponse {
    private long id;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private Role role;
    private boolean enabled;
    private boolean emailVerified;
    private LocalDateTime createdAt;
}
