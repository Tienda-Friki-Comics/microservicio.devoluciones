package com.tiendafriki.devoluciones.model;
import lombok.Data;

// Clase auziliar pedido
// para facilitar el guardado de datos al conectarse con pedidos
// con ResTamplate. Solo solicito los datos que necesito

@Data
public class Pedido {

    // Id del pedido
    private Integer id;

    // Estado del pedido
    private String estado;

}
