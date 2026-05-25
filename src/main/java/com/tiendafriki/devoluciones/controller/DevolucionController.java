package com.tiendafriki.devoluciones.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.tiendafriki.devoluciones.dto.*;
import com.tiendafriki.devoluciones.service.DevolucionService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/devoluciones")
public class DevolucionController {

    // === INYECCIÓN DEL SERVICE === //

    private DevolucionService service;

    public DevolucionController(DevolucionService service){

        this.service = service;
    }


    // === GET: LISTAR DEVOLUCIONES === //

    @GetMapping("/listar")
    public List<DevolucionResponseDTO> listar(){

        return service.listar();
    }


    // === GET: BUSCAR POR ID === //

    @GetMapping("/buscarId/{id}")
    public DevolucionResponseDTO buscarPorId(
            @PathVariable Integer id) {

        return service.buscarPorId(id);
    }


    // === GET: BUSCAR POR ID DE PEDIDO === //

    @GetMapping("/buscarPorIdPedido/{id}")
    public DevolucionResponseDTO buscarPorIdPedido(
            @PathVariable Integer id) {

        return service.buscarPorIdPedido(id);
    }


    // === POST: CREAR DEVOLUCIÓN === //

    @PostMapping("/crear")
    public ResponseEntity<String> crear(
            @Valid @RequestBody DevolucionRequestDTO dto){

        return ResponseEntity.status(201)
                .body(service.crear(dto));
    }


    // === PUT: ACTUALIZAR ESTADO === //

    @PutMapping("/estado/{id}")
    public String actualizarEstado(
            @PathVariable Integer id,
            @Valid @RequestBody ActualizarEstadoDTO dto){

        return service.actualizarEstado(id, dto);
    }


    // === DELETE: ELIMINAR DEVOLUCIÓN === //

    @DeleteMapping("/eliminar/{id}")
    public String eliminar(
            @PathVariable Integer id) {

        return service.eliminar(id);
    }

}