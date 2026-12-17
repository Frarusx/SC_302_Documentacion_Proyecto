package com.tallerarte.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "sede")
public class Sede implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_sede")
    private Integer idSede;

    @Column(nullable = false, unique = true, length = 80)
    @NotBlank
    @Size(max = 80)
    private String nombre;

    @Column(nullable = false, length = 200)
    @NotBlank
    @Size(max = 200)
    private String direccion;

    @Column(length = 20)
    @Size(max = 20)
    private String telefono;

    @Column(nullable = false)
    private boolean activa = true;
}