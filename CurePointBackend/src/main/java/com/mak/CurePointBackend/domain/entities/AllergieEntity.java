package com.mak.CurePointBackend.domain.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "allergies")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AllergieEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long allergyId;

    @Column(name = "allergiename", nullable = false, unique = true)
    private String allergyName;

    // ADD THIS: Bidirectional relationship
    @OneToMany(mappedBy = "allergie", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<AllergieUserEntity> userAllergies = new ArrayList<>();

    // ADD THIS: Convenience method
    public void addUser(AllergieUserEntity allergieUser) {
        userAllergies.add(allergieUser);
        allergieUser.setAllergie(this);
    }
}