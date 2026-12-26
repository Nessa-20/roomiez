package com.roomiez.entity;



import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"actor_id", "target_id"}))
public class Swipe {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    public Long actorId;
    public Long targetId;

    public enum Action {LIKE, SKIP}

    @Enumerated(EnumType.STRING)
    public Action action;
}