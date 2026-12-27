package com.suman.ecommerce.user;

import jakarta.persistence.*;
import java.time.Instant;


@Entity
@Table(name="users")
public class User{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String email;
    private boolean verified;

    @Column(name = "password_hash")
    private String passwordHash;

    @Column(name = "otp_hash")
    private String otpHash;

    @Column(name = "otp_expires_at")
    private Instant otpExpiresAt;

    @Column(name = "otp_attempts")
    private int otpAttempts;

    protected User() {} // the database library needs this

    public User(String name, String email, String passwordHash) {
        this.name = name;
        this.email = email;
        this.passwordHash = passwordHash;
    }
    public void changeName(String name) { 
        this.name = name;
     }

    public Long getId() {
         return id; 
        }
    public String getName() {
         return name; 
        }
    public String getEmail() { 
        return email; 
    }
    public String getPasswordHash() { 
        return passwordHash; 
    }
    public boolean isVerified() {
         return verified; 
    }
    public String getOtpHash() { 
        return otpHash;
    }
    public Instant getOtpExpiresAt() {
         return otpExpiresAt; 
    }
    public int getOtpAttempts() {
         return otpAttempts; 
    }
    public void setOtp(String hash, Instant expiresAt) {
    this.otpHash = hash;
    this.otpExpiresAt = expiresAt;
    this.otpAttempts = 0;
    }

    public void addFailedAttempt() {
         this.otpAttempts++; 
    }

    public void verify() {
        this.verified = true;
        this.otpHash = null;
        this.otpExpiresAt = null;
    }

    public void removePassword() { 
        this.passwordHash = null; 
    }


}