package com.ticketbooking.ticketbooking.entity;

import jakarta.persistence.*;
import jakarta.persistence.Table;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name="gathr_users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    @Column(nullable = false, unique = true)
    private String email;

    @JsonIgnore
    private String password;

    @Enumerated(EnumType.STRING)
    @Column( nullable = false)
    private UserRole role;

    public User(){}
         public User(String name, String email, String password){
         this.name = name;
         this.email = email;
         this.password = password;
        }
        public Long getId(){
        return id;

    }
    public String getName(){
        return name;
    }

    public String getEmail(){
        return email;
    }

    public String getPassword(){
        return password;
    }
    public UserRole getRole(){
        return role;
    }
    public void setName( String name){
        this.name = name;
    }
    public void setEmail(String email){
        this.email=email;
    }
    public void setPassword(String password){
        this.password = password;
    }
    public void setRole( UserRole role){
        this.role= role;
    }
}
