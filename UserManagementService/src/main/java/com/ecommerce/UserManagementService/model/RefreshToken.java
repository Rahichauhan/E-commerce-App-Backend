package com.ecommerce.UserManagementService.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table
@Builder
@Entity
public class RefreshToken {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false,unique = true)
    private UUID token;

    @Column(nullable = false)
    private LocalDateTime expiry;

    @OneToOne
    @JoinColumn(nullable = false,name = "User_ID",unique = true)
    private Users user;
}
