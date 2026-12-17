package com.hcl.jfs27.ticket.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "app_user")
public class Requester {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long id;

    @Column(length = 150, nullable = false)
    private String name;
    @Column(length = 150, unique = true, nullable = false)
    private String email;
    private String passwordHash = "DISABLED";
    private String role = "EMPLOYEE";
    private boolean active = false;

    public Requester(String name, String email) {
        this.name = name;
        this.email = email;
    }

    public String getName() { return name; }

    protected Requester() {}
    public Long getId() { return id; }
}
