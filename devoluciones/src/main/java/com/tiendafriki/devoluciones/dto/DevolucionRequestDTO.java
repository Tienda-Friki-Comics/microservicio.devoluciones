package com.tiendafriki.devoluciones.dto;

import com.tiendafriki.devoluciones.model.MotivoDevolucion;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

// Este es el DTO que controla lo que el usuario ingresa al crear una devolucion

@Data
public class DevolucionRequestDTO {

    // Id de pedido
    @NotNull(message = "[ERROR] El ID del pedido es obligatorio [X_X]")
    @Positive(message = "[ERROR] El ID del pedido debe ser positivo [X_X]")
    private Integer pedidoId;

    // Motivo de devolucion
    @NotNull(message = "[ERROR] Debe indicar un motivo [X_X]")
    private MotivoDevolucion motivo;

}
