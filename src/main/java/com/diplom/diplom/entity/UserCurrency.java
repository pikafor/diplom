package com.diplom.diplom.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import jakarta.persistence.*;

@Entity
@Table(name = "user_currencies")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserCurrency {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(nullable = false)
    private Integer coins = 0;

    @Column(nullable = false)
    private Integer gems = 0;

    @Column(nullable = false)
    private Integer totalCoinsEarned = 0;

    @Column(nullable = false)
    private Integer totalGemsEarned = 0;
}