package com.mak.CurePointBackend.domain.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "responses")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResponseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "responseId")
    private Long responseId;

    @Column(name = "responseDate", nullable = false)
    private LocalDateTime responseDate;

    @Column(name = "responseVal", nullable = false, length = 1000)
    private String responseValue;

    @Column(name = "original_query", length = 500)
    private String originalQuery;

    @Column(name = "request_id", unique = true)
    private String requestId;

    @Column(name = "processing_time")
    private Double processingTime;

    @Column(name = "confidence_score")
    private Double confidenceScore;

    @ManyToOne
    @JoinColumn(name = "userid", referencedColumnName = "userid", nullable = false)
    private UserEntity user;

    @PrePersist
    protected void onCreate() {
        if (responseDate == null) {
            responseDate = LocalDateTime.now();
        }
    }
}