package com.skindiagnosia.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "tokens_invalides")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TokenInvalide {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 500)
    private String token;

    @Column(name = "date_expiration", nullable = false)
    private LocalDateTime dateExpiration;

    @Column(name = "date_revocation")
    private LocalDateTime dateRevocation;

    @PrePersist
    protected void onCreate() {
        dateRevocation = LocalDateTime.now();
    }
}
