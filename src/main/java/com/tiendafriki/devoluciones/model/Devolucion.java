package com.tiendafriki.devoluciones.model;

import java.time.LocalDate;

import com.tiendafriki.devoluciones.Enum.EstadoDevolucion;
import com.tiendafriki.devoluciones.Enum.MotivoDevolucion;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "devoluciones")
@Data
@NoArgsConstructor
@AllArgsConstructor

public class Devolucion {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // ID del pedido asociado

    @Column(nullable = false, unique = true)
    private Integer pedidoId;

    // Motivo de la devolución

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MotivoDevolucion motivo;

    // Estado del proceso de devolución

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoDevolucion estado;

    // Fecha automática

    private LocalDate fechaCreacion;

}
