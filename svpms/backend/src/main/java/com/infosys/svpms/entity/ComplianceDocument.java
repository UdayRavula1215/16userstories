package com.infosys.svpms.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "compliance_documents")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class ComplianceDocument {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vendor_id", nullable = false)
    private Vendor vendor;

    @Column(nullable = false, length = 100)
    private String documentType;

    @Column(nullable = false)
    private String fileName;

    @Column(nullable = false)
    private String filePath;

    private Long fileSize;

    /** AC #7: Store detected MIME type for validation */
    @Column(length = 100)
    private String fileType;

    @Column(nullable = false)
    private LocalDate issueDate;

    @Column(nullable = false)
    private LocalDate expiryDate;

    @Builder.Default
    private boolean isExpired = false;

    @Builder.Default
    private boolean expiryWarningSent = false;

    /** AC #8: Version number increments on each re-upload of same document type */
    @Builder.Default
    private int version = 1;

    /** AC #8: Whether this is the latest version for this vendor+documentType */
    @Builder.Default
    private boolean isLatest = true;

    @CreationTimestamp
    private LocalDateTime uploadedAt;
}
