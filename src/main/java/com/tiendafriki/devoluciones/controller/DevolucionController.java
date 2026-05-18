package com.tiendafriki.devoluciones.controller;

import java.util.List;
import java.util.Optional;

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
    

    // === GET: LISTAR === //

    @GetMapping("/listar")
    public ResponseEntity<?> listar(){

        List<DevolucionResponseDTO> devoluciones = service.listar();

        if (devoluciones.isEmpty()) {

            return ResponseEntity.status(404).body("No hay devoluciones registradas [X_X]");
        }

        return ResponseEntity.ok(devoluciones);
    }

    // -- GET: BUSCAR POR ID -- //

    @GetMapping("/buscarId/{id}")
    public ResponseEntity<?> buscarPorId(@PathVariable Integer id) {

        Optional<DevolucionResponseDTO> devolucion = service.buscarPorId(id);

        if (devolucion.isEmpty()) {

            return ResponseEntity.status(404).body("[ERROR] Devolucion no encontrada [X_X]");
        }

        return ResponseEntity.ok(devolucion);
    }

    
    // == GET: BUSCAR POR ID DE PEDIDO == //

    @GetMapping("/buscarPorIdPedido/{id}")
    public ResponseEntity<?>  buscarPorIdPedido(@PathVariable Integer id) {

        Optional<DevolucionResponseDTO> devolucion = service.buscarPorIdPedido(id);

        if (devolucion.isEmpty()) {

            return ResponseEntity.status(404).body("[ERROR] Devolucion del pedido no encontrado [X_X]");
        }

        return ResponseEntity.ok(devolucion);
    }


    // === POST: CREAR DEVOLUCION === //

    @PostMapping("/crear")
    public ResponseEntity<?> crear(@Valid @RequestBody DevolucionRequestDTO dto){
        
        String mensaje = service.crear(dto);

        if(mensaje.toLowerCase().contains("existe")){

            return ResponseEntity.badRequest().body(mensaje);
        }

        return ResponseEntity.status(201).body(mensaje);
    }

    // === PUT: ACTUALIZAR ESTADO === //

    @PutMapping("/estado/{id}")
    public ResponseEntity<?> actualizarEstado(@PathVariable Integer id, @Valid @RequestBody ActualizarEstadoDTO dto){

        String mensaje = service.actualizarEstado(id, dto);

        if(mensaje.toLowerCase().contains("no encontrada")){

            return ResponseEntity.status(404).body(mensaje);
        }

        return ResponseEntity.ok(mensaje);
    }

    // -- DELETE: ELIMINAR DEVOLUCION -- //

    @DeleteMapping("/eliminar/{id}")
    public ResponseEntity<?> Eliminar(@PathVariable Integer id) {
        
        String mensaje = service.eliminar(id);

        if (mensaje.toLowerCase().contains("no encontrado") ||
            mensaje.toLowerCase().contains("no encontrada")) {

            return ResponseEntity.status(404).body(mensaje);
        }
        
        return ResponseEntity.ok(mensaje);

    }

}
