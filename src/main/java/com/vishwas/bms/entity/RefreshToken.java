//package com.vishwas.bms.entity;
//
//import jakarta.persistence.*;
//import lombok.Getter;
//import lombok.Setter;
//
//import java.time.Instant;
//import java.util.UUID;
//
//@Entity
//@Table(name = "refresh_tokens", schema = "public")
//@Getter
//@Setter
//public class RefreshToken {
//
//    @Id
//    @GeneratedValue(strategy = GenerationType.UUID)
//    private UUID id;
//
//    @ManyToOne(fetch = FetchType.LAZY, optional = false)
//    @JoinColumn(name = "user_id", nullable = false)
//    private User user;
//
//    @Column(nullable = false, unique = true, length = 64)
//    private String tokenHash;
//
//    @Column(nullable = false)
//    private Instant expiresAt;
//
//    private Instant revokedAt;
//
//    @Column(nullable = false)
//    private Instant createdAt = Instant.now();
//}
