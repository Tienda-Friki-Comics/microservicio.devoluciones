package com.tiendafriki.devoluciones.service;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import com.tiendafriki.devoluciones.Enum.EstadoDevolucion;
import com.tiendafriki.devoluciones.dto.*;
import com.tiendafriki.devoluciones.model.Devolucion;
import com.tiendafriki.devoluciones.model.Pedido;
import com.tiendafriki.devoluciones.repository.DevolucionRepository;

@Service
public class DevolucionService {

    private DevolucionRepository repository;

    public DevolucionService(DevolucionRepository repository) {

        this.repository = repository;
    }

    // === CONVERTIR ENTITY -> RESPONSE DTO === //

    // Este método adapta el objeto Devolucion
    // al formato de respuesta DTO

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


    // === GET: LISTAR DEVOLUCIONES === //

    public List<DevolucionResponseDTO> listar(){

        // Retornamos lista vacía si no existen devoluciones.
        // Esto es correcto en endpoints de listado.

        return repository.findAll()
                .stream()
                .map(this::convertirADTO)
                .toList();

    }


    // === GET: BUSCAR POR ID === //

    public DevolucionResponseDTO buscarPorId(Integer id) {

        return repository.findById(id)

                // Convertimos entity -> DTO

                .map(this::convertirADTO)

                // Si no existe, lanzamos excepción global

                .orElseThrow(() ->

                        new NoSuchElementException(
                                "[ERROR] Devolución no encontrada [X_X] ..."
                        )
                );
    }


    // === GET: BUSCAR POR ID DE PEDIDO === //

    public DevolucionResponseDTO buscarPorIdPedido(Integer id){

        return repository.findByPedidoId(id)

                .map(this::convertirADTO)

                .orElseThrow(() ->

                        new NoSuchElementException(
                                "[ERROR] Devolución del pedido no encontrada [X_X] ..."
                        )
                );
    }


    // === POST: CREAR DEVOLUCIÓN === //

    public String crear(DevolucionRequestDTO dto){

        // =====================================================
        // VALIDAR DEVOLUCIÓN DUPLICADA
        // =====================================================

        Optional<Devolucion> existente =
                repository.findByPedidoId(dto.getPedidoId());

        if(existente.isPresent()){

            throw new IllegalArgumentException(
                    "[ERROR] Ya existe una devolución para este pedido [X_X] ..."
            );
        }


        // =====================================================
        // REST TEMPLATE: CONEXIÓN CON PEDIDOS
        // =====================================================

        RestTemplate restTemplate = new RestTemplate();

        String url =
                "http://localhost:8085/pedidos/buscarId/"
                + dto.getPedidoId();

        try{

            // Consultamos pedido al microservicio pedidos

            Pedido pedido =
                    restTemplate.getForObject(
                            url,
                            Pedido.class
                    );

            // =====================================================
            // VALIDAR EXISTENCIA DEL PEDIDO
            // =====================================================

            if(pedido == null){

                throw new NoSuchElementException(
                        "[ERROR] El pedido no existe [X_X] ..."
                );
            }

            // =====================================================
            // VALIDAR QUE EL PEDIDO ESTÉ PAGADO
            // =====================================================

            if(!pedido.getEstado()
                    .equalsIgnoreCase("PAGADO")){

                throw new IllegalArgumentException(
                        "[ERROR] Solo se pueden devolver pedidos PAGADOS [X_X] ..."
                );
            }

        }catch(NoSuchElementException | IllegalArgumentException e){

            // Re-lanzamos errores de negocio

            throw e;

        }
        
        catch (HttpClientErrorException.NotFound e) {

            throw new IllegalArgumentException(
        "[ERROR] El pedido ingresado es invalido o no existe [X_X] ...");

        }
        
        catch(Exception e){

            // Error real de conexión

            throw new RuntimeException(
                    "[ERROR] Error al consultar el microservicio pedidos [X_X] ..."
            );
        }


        // =====================================================
        // CREAR DEVOLUCIÓN
        // =====================================================

        Devolucion devolucion = new Devolucion();

        devolucion.setPedidoId(dto.getPedidoId());

        devolucion.setMotivo(dto.getMotivo());

        // Estado inicial automático

        devolucion.setEstado(EstadoDevolucion.PENDIENTE);

        devolucion.setFechaCreacion(LocalDate.now());

        repository.save(devolucion);

        return "[+] Solicitud de devolución registrada correctamente";
    }


    // === PUT: ACTUALIZAR ESTADO === //

    public String actualizarEstado(
            Integer id,
            ActualizarEstadoDTO nuevoEstadoDTO){

        // =====================================================
        // BUSCAR DEVOLUCIÓN
        // =====================================================

        Optional<Devolucion> devolucionOpt =
                repository.findById(id);

        if(devolucionOpt.isEmpty()){

            throw new NoSuchElementException(
                    "[ERROR] Devolución no encontrada [X_X] ..."
            );
        }

        // Obtenemos devolución real

        Devolucion devolucion =
                devolucionOpt.get();

        // =====================================================
        // ESTADO ACTUAL Y NUEVO ESTADO
        // =====================================================

        EstadoDevolucion estadoActual =
                devolucion.getEstado();

        EstadoDevolucion nuevoEstado =
                nuevoEstadoDTO.getEstado();

        // =====================================================
        // VALIDACIÓN DE FLUJOS
        // =====================================================

        // PENDIENTE -> ACEPTADA o RECHAZADA

        if(estadoActual == EstadoDevolucion.PENDIENTE){

            if(nuevoEstado != EstadoDevolucion.ACEPTADA &&
               nuevoEstado != EstadoDevolucion.RECHAZADA){

                throw new IllegalArgumentException(
                        "[ERROR] Una devolución PENDIENTE solo puede pasar a ACEPTADA o RECHAZADA [X_X] ..."
                );
            }
        }


        // ACEPTADA -> EN_PROCESO

        if(estadoActual == EstadoDevolucion.ACEPTADA){

            if(nuevoEstado != EstadoDevolucion.EN_PROCESO){

                throw new IllegalArgumentException(
                        "[ERROR] Una devolución ACEPTADA solo puede pasar a EN_PROCESO [X_X] ..."
                );
            }
        }


        // EN_PROCESO -> COMPLETADA

        if(estadoActual == EstadoDevolucion.EN_PROCESO){

            if(nuevoEstado != EstadoDevolucion.COMPLETADA){

                throw new IllegalArgumentException(
                        "[ERROR] Una devolución EN_PROCESO solo puede pasar a COMPLETADA [X_X] ..."
                );
            }
        }


        // RECHAZADA -> ACEPTADA

        if(estadoActual == EstadoDevolucion.RECHAZADA){

            if(nuevoEstado != EstadoDevolucion.ACEPTADA){

                throw new IllegalArgumentException(
                        "[ERROR] Una devolución RECHAZADA solo puede cambiar a ACEPTADA [X_X] ..."
                );
            }
        }


        // COMPLETADA = ESTADO FINAL

        if(estadoActual == EstadoDevolucion.COMPLETADA){

            throw new IllegalArgumentException(
                    "[ERROR] La devolución ya fue COMPLETADA [X_X] ..."
            );
        }


        // =====================================================
        // ACTUALIZAR ESTADO
        // =====================================================

        devolucion.setEstado(nuevoEstado);

        repository.save(devolucion);


        // =====================================================
        // SI LA DEVOLUCIÓN SE COMPLETA
        // ACTUALIZAMOS PEDIDO -> REEMBOLSADO
        // =====================================================

        if(nuevoEstado == EstadoDevolucion.COMPLETADA){

            try{

                String urlActualizar =

                        "http://localhost:8085/pedidos/"
                        + devolucion.getPedidoId()
                        + "/reembolsado";

                RestTemplate restTemplate =
                        new RestTemplate();

                restTemplate.put(urlActualizar, null);

            }catch(Exception e){

                throw new RuntimeException(
                        "[ERROR] No se pudo actualizar el pedido a REEMBOLSADO [X_X] ..."
                );
            }
        }

        return "[+] Estado actualizado correctamente";
    }


    // === DELETE: ELIMINAR DEVOLUCIÓN === //

    public String eliminar(Integer id) {

        // Validamos existencia

        Optional<Devolucion> devolucionOpt =
                repository.findById(id);

        if(devolucionOpt.isEmpty()){

            throw new NoSuchElementException(
                    "[ERROR] Devolución No Encontrada [X_X] ..."
            );
        }

        // Eliminamos devolución

        repository.deleteById(id);

        return "[+] Devolución eliminada correctamente";
    }

}