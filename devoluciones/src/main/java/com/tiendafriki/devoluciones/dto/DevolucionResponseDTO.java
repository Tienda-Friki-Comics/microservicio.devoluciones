package com.tiendafriki.devoluciones.dto;

import lombok.*;
import java.time.LocalDate;

import com.tiendafriki.devoluciones.model.EstadoDevolucion;
import com.tiendafriki.devoluciones.model.MotivoDevolucion;

@Data
@NoArgsConstructor
@AllArgsConstructor

// Este es el DTO que contiene los datos que se le mostrará al usuario

public class DevolucionResponseDTO {

    private Integer id;

    private Integer pedidoId;

    private MotivoDevolucion motivo;

    private EstadoDevolucion estado;

    private LocalDate fechaCreacion;

}
