package com.tiendafriki.devoluciones.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.tiendafriki.devoluciones.dto.*;
import com.tiendafriki.devoluciones.model.EstadoDevolucion;
import com.tiendafriki.devoluciones.model.Devolucion;
import com.tiendafriki.devoluciones.model.Pedido;
import com.tiendafriki.devoluciones.repository.DevolucionRepository;

@Service
public class DevolucionService {

    private DevolucionRepository repository;

    public DevolucionService(DevolucionRepository repository) {
        this.repository = repository;
    }

    // === CONVERTIR A DTO === //

    // Este método sirve para convertir un objeto devolucion al formato de DTO de respuesta
    // al usar los endpoints get

    private DevolucionResponseDTO convertirADTO(
            Devolucion devolucion){

        return new DevolucionResponseDTO(

                devolucion.getId(),
                devolucion.getPedidoId(),
                devolucion.getMotivo(),
                devolucion.getEstado(),
                devolucion.getFechaCreacion()

        );
    }

    // === LISTAR === //

    public List<DevolucionResponseDTO> listar(){

        return repository.findAll()
                .stream()
                .map(this::convertirADTO)
                .toList();

    }

    // === CREAR DEVOLUCIÓN === //

    public String crear(DevolucionRequestDTO dto){

        // Validamos que no exista otra devolución
        // para el mismo pedido

        Optional<Devolucion> existente = repository.findByPedidoId(dto.getPedidoId());

        if(existente.isPresent()){

            return "[ERROR] Ya existe una devolución para este pedido";
        }

        // === REST TEMPLATE === //

        RestTemplate restTemplate = new RestTemplate();

        String url = "http://localhost:8085/pedidos/buscarId/" + dto.getPedidoId();

        try{

            // Consultamos el pedido

            Pedido pedido = restTemplate.getForObject(url,Pedido.class);

            // Validamos existencia

            if(pedido == null){

                return "[ERROR] El pedido no existe [X_X]";
            }

        }catch(Exception e){

            return "[ERROR] Error al consultar pedidos [X_X]";
        }

        // Creamos devolución

        Devolucion devolucion = new Devolucion();

        devolucion.setPedidoId(dto.getPedidoId());

        devolucion.setMotivo(dto.getMotivo());

        // Por defecto, el estado de devolucion quedara pendiente:

        devolucion.setEstado(EstadoDevolucion.PENDIENTE);

        devolucion.setFechaCreacion(LocalDate.now());

        repository.save(devolucion);

        return "[+] Solicitud de devolución registrada";
    }

    // === ACTUALIZAR ESTADO === //

    public String actualizarEstado(Integer id, ActualizarEstadoDTO dto){

        Optional<Devolucion> devolucionOpt = repository.findById(id);

        if(devolucionOpt.isEmpty()){

            return "[ERROR] Devolución no encontrada [X_X]";
        }

        Devolucion devolucion = devolucionOpt.get();

        // Si está rechazada,
        // ya no puede avanzar

        if(devolucion.getEstado()
                == EstadoDevolucion.RECHAZADA){

            return "[+] La devolución fue rechazada";
        }

        devolucion.setEstado(dto.getEstado());

        repository.save(devolucion);

        /*
        // POSIBLE FUTURO:

        // Si la devolución se completa,
        // actualizar pedido a REEMBOLSADO

        if(dto.getEstado()
                == EstadoDevolucion.COMPLETADA){

            String urlActualizar =
                    "http://localhost:8085/pedidos/"
                    + devolucion.getPedidoId()
                    + "/reembolsado";

            RestTemplate restTemplate =
                    new RestTemplate();

            restTemplate.put(urlActualizar, null);

        }
        */

        return "[+] Estado actualizado correctamente";
    }

}
