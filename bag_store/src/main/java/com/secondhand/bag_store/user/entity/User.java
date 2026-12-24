package com.secondhand.bag_store.user.entity;
import com.secondhand.bag_store.common.entity.BaseEntity;
import jakarta.persistence.*;

@Entity
@Table(
        name = "users",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_user_email", columnNames = "email"),
                @UniqueConstraint(name = "uk_user_phone", columnNames = "phone")
        }
)
public class User extends BaseEntity {
        @Column(nullable = false, length = 50)
        private String firstName;

        @Column(nullable = false, length = 50)
        private String lastName;

        @Column(nullable = false, length = 150)
        private String email;

        @Column(length = 20)
        private String phone;

        @Column(nullable = false)
        private String password;

        @Enumerated(EnumType.STRING)
        @Column(nullable = false, length = 20)
        private Role role = Role.USER;

        @Column(nullable = false)
        private boolean enabled = true;

        // Separate from "enabled" on purpose: "enabled" is the admin
        // ban/unban switch (see AdminController), this is purely about
        // whether the user clicked the link in their verification email.
        // Verification is informational only right now - it does NOT
        // block login or browsing, so a broken/slow email never locks a
        // real customer out of their account.
        @Column(nullable = false)
        private boolean emailVerified = false;

        public User() {
        }

        public String getFirstName() {
                return firstName;
        }

        public void setFirstName(String firstName) {
                this.firstName = firstName;
        }

        public String getLastName() {
                return lastName;
        }

        public void setLastName(String lastName) {
                this.lastName = lastName;
        }

        public String getEmail() {
                return email;
        }

        public void setEmail(String email) {
                this.email = email;
        }

        public String getPhone() {
                return phone;
        }

        public void setPhone(String phone) {
                this.phone = phone;
        }

        public String getPassword() {
                return password;
        }

        public void setPassword(String password) {
                this.password = password;
        }

        public Role getRole() {
                return role;
        }

        public void setRole(Role role) {
                this.role = role;
        }

        public boolean isEnabled() {
                return enabled;
        }

        public void setEnabled(boolean enabled) {
                this.enabled = enabled;
        }

        public boolean isEmailVerified() {
                return emailVerified;
        }

        public void setEmailVerified(boolean emailVerified) {
                this.emailVerified = emailVerified;
        }
}