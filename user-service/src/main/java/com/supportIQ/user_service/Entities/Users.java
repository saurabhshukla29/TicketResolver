package com.supportIQ.user_service.Entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Getter @Setter
public class Users {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long userId;
    @Column(unique = true)
    private String email;
    private String password;
    private String firstName;
    private String lastName;
    // auto update columns
    @CreationTimestamp
    @Column(updatable = false)
    private Instant crDate;
    @UpdateTimestamp
    private Instant lModDate;

}
