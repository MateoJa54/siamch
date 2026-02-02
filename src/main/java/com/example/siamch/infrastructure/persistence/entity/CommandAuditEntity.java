package com.example.siamch.infrastructure.persistence.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "command_audit")
public class CommandAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    public String commandName;
    public String actorId;

    @Column(columnDefinition = "text")
    public String payload;

    public boolean success;
    public long ts;
}
