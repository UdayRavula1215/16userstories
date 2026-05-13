package com.infosys.svpms.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class User {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    /**
     * AC #4: Custom role name for granular RBAC.
     * When set, this overrides the enum role for permission checks.
     * Null means the user uses the standard enum role.
     */
    @Column(length = 100)
    private String customRoleName;

    /**
     * AC #4: Custom role name for granular permission assignment.
     * When set, the RbacPermissionEvaluator uses this to look up DB permissions.
     * Null means the user relies solely on the system Role enum.
     */
    @Column(length = 100)
    private String customRoleName;

    @Builder.Default
    private boolean isActive = true;

    @Builder.Default
    private int failedLoginCount = 0;

    @Builder.Default
    private boolean isLocked = false;

    private LocalDateTime lastLoginAt;
    private LocalDateTime lockedUntil;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public enum Role {
        ADMIN, PROCUREMENT_MANAGER, COMPLIANCE_OFFICER
    }
}
