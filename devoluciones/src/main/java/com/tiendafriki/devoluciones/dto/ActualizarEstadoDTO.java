package com.tiendafriki.devoluciones.dto;

import com.tiendafriki.devoluciones.model.EstadoDevolucion;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

// Este DTO sirve para controlar los datos ingresados
// por el usuario al actualizar el pedido
// En este caso, solo se puede actualizar el estado
// del pedido

@Data
public class ActualizarEstadoDTO {

    @NotNull(message = "[ERROR] Debe indicar un estado")
    private EstadoDevolucion estado;

}
