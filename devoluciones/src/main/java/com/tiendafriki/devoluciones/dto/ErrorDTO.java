package com.tiendafriki.devoluciones.dto;

import java.time.LocalDateTime;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ErrorDTO {

    private LocalDateTime timeStamp; // Fecha y hora que ocurrió el error
    private int status; // codigo de estado HTTP
    private String mensaje; // mensaje general del error
    private Map<String, String> errores; // Detalla errores por campo
    private String path; // ruta del endpoint donde ocurrio el error
    

}
