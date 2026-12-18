package com.tallerarte.domain;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "material_taller")
public class MaterialTaller {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_material")
    private Integer idMaterial;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_taller", nullable = false)
    private Taller taller;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false, length = 40)
    private String cantidad;

    @Column(nullable = false)
    private boolean incluido = true;
}