package com.tiendafriki.devoluciones.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.tiendafriki.devoluciones.dto.*;
import com.tiendafriki.devoluciones.service.DevolucionService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/devoluciones")
public class DevolucionController {

    // Inyección del service en el constructor de con

    private DevolucionService service;

    public DevolucionController(DevolucionService service){

        this.service = service;
    }

    // === LISTAR === //

    @GetMapping("/listar")
    public ResponseEntity<?> listar(){

        return ResponseEntity.ok(
                service.listar()
        );
    }

    // === CREAR === //

    @PostMapping("/crear")
    public ResponseEntity<?> crear(@Valid @RequestBody DevolucionRequestDTO dto){
        
        String mensaje = service.crear(dto);

        if(mensaje.toLowerCase().contains("existe")){

            return ResponseEntity.badRequest().body(mensaje);
        }

        return ResponseEntity.status(201).body(mensaje);
    }

    // === ACTUALIZAR ESTADO === //

    @PutMapping("/estado/{id}")
    public ResponseEntity<?> actualizarEstado(@PathVariable Integer id, @Valid @RequestBody ActualizarEstadoDTO dto){

        String mensaje = service.actualizarEstado(id, dto);

        if(mensaje.toLowerCase().contains("no encontrada")){

            return ResponseEntity.status(404).body(mensaje);
        }

        return ResponseEntity.ok(mensaje);
    }

}
