package com.mak.CurePointBackend.domain.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "medicines")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MedicineEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String dosage;

    @Column(name = "per_day")
    private Integer perDay = 1;

    @Column(columnDefinition = "TEXT")
    private String times; // JSON: ["08:00", "13:00", "20:00"]

    @Column(name = "reminders_enabled")
    private Boolean remindersEnabled = true;

    @Column(name = "created_at")
    @CreationTimestamp
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private UserEntity user;

    // Helper method to convert JSON times to List
    @Transient
    public List<String> getTimesList() {
        if (times == null || times.isEmpty()) {
            return List.of();
        }
        try {
            return List.of(times.replace("[", "").replace("]", "").replace("\"", "").split(","));
        } catch (Exception e) {
            return List.of();
        }
    }

    @Transient
    public void setTimesList(List<String> timesList) {
        if (timesList == null || timesList.isEmpty()) {
            this.times = null;
        } else {
            this.times = "[\"" + String.join("\",\"", timesList) + "\"]";
        }
    }
}