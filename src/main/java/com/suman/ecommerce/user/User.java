package com.suman.ecommerce.user;

import jakarta.persistence.*;


@Entity
@Table(name="users")
public class User{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String email;

    @Column(name = "password_hash")
    private String passwordHash;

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

}