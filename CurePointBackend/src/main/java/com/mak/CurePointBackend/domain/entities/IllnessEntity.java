package com.mak.CurePointBackend.domain.entities;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "illnesses")
public class IllnessEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "illness_id")  // This MUST match your database column name!
    private Long illnessId;

    @Column(name = "illness_name")  // This MUST match your database column name!
    private String illnessName;

    // If you have other columns, add them here
    // @Column(name = "description")
    // private String description;
}