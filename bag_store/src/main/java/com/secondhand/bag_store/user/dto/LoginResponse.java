package com.secondhand.bag_store.user.dto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
/**
 * Returned by POST /api/auth/login (and register, if you auto-login
 * after signup). Carries the JWT the client must attach to future
 * requests, plus enough user info to populate the UI without a
 * second call.
 */


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {
    private String token;
    private UserResponse user;


}
