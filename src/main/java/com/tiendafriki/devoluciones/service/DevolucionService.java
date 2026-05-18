package com.tiendafriki.devoluciones.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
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

    // === (GET): LISTAR === //

    public List<DevolucionResponseDTO> listar(){

        return repository.findAll()
                .stream()
                .map(this::convertirADTO)
                .toList();

    }

    // -- (GET): BUSCAR POR ID -- //

    public Optional<DevolucionResponseDTO> buscarPorId(Integer id) {

    return repository.findById(id)
            .map(this::convertirADTO); // Convierte el producto encontrado a DTO

    }

    // == GET: OBTENER PAGO POR ID DE PEDIDO (CON DTO) == //

    public Optional<DevolucionResponseDTO> buscarPorIdPedido(Integer id){

        return repository.findByPedidoId(id)    // Buscar por id de pedido en la BD
            .map(this::convertirADTO);  // Convierte cada pago a DTO mediante el método convertirADTO

    }

    // === (POST): CREAR DEVOLUCIÓN === //

    public String crear(DevolucionRequestDTO dto){

        // Validamos que no exista otra devolución
        // para el mismo pedido

        Optional<Devolucion> existente = repository.findByPedidoId(dto.getPedidoId());

        if(existente.isPresent()){

            return "[ERROR] Ya existe una devolución para este pedido";
        }

        // === REST TEMPLATE: CONEXIÓN CON PEDIDOS === //

        RestTemplate restTemplate = new RestTemplate();

        String url = "http://localhost:8085/pedidos/buscarId/" + dto.getPedidoId();

        try{

            // Consultamos el pedido

            Pedido pedido = restTemplate.getForObject(url,Pedido.class);

            // Validamos que el pedido exista

            if(pedido == null){

                return "[ERROR] El pedido no existe [X_X]";
            }

            // El pedido debe estar PAGADO
            // para permitir una devolución

            if(!pedido.getEstado().equalsIgnoreCase("PAGADO")){

                return "[ERROR] Solo se pueden devolver pedidos PAGADOS";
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

    // === (PUT): ACTUALIZAR ESTADO por parte del administrador === //

    public String actualizarEstado(Integer id, ActualizarEstadoDTO nuevoEstadoDTO){

        // Buscamos la devolucion solicitada por id

        Optional<Devolucion> devolucionOpt = repository.findById(id);

        // Si no existe la devolucion,
        // se devuelve que no fue encontrada

        if(devolucionOpt.isEmpty()){

            return "[ERROR] Devolución no encontrada [X_X]";
        }

        // En caso contrario,
        // obtenemos los datos de la devolución

        Devolucion devolucion = devolucionOpt.get();

        // === NUEVO: OBTENER ESTADO ACTUAL Y NUEVO ESTADO === //

        // Estado actual guardado en BD

        EstadoDevolucion estadoActual = devolucion.getEstado();

        // Nuevo estado enviado por el administrador

        EstadoDevolucion nuevoEstado = nuevoEstadoDTO.getEstado();

        // =====================================================
        // === VALIDACIÓN DE FLUJOS DE ESTADO ===
        // =====================================================

        // -------------------------------------------------
        // PENDIENTE:
        // solo puede pasar a:
        // ACEPTADA o RECHAZADA
        // -------------------------------------------------

        if(estadoActual == EstadoDevolucion.PENDIENTE){

            if(nuevoEstado != EstadoDevolucion.ACEPTADA &&
            nuevoEstado != EstadoDevolucion.RECHAZADA){

                return "[ERROR] Una devolución PENDIENTE solo puede pasar a ACEPTADA o RECHAZADA [X_X]";
            }
        }


        // -------------------------------------------------
        // ACEPTADA:
        // solo puede pasar a EN_PROCESO
        // -------------------------------------------------

        if(estadoActual == EstadoDevolucion.ACEPTADA){

            if(nuevoEstado != EstadoDevolucion.EN_PROCESO){

                return "[ERROR] Una devolución ACEPTADA solo puede pasar a EN_PROCESO [X_X]";
            }
        }


        // -------------------------------------------------
        // EN_PROCESO:
        // solo puede pasar a COMPLETADA
        // -------------------------------------------------

        if(estadoActual == EstadoDevolucion.EN_PROCESO){

            if(nuevoEstado != EstadoDevolucion.COMPLETADA){

                return "[ERROR] Una devolución EN_PROCESO solo puede pasar a COMPLETADA [X_X]";
            }
        }


        // -------------------------------------------------
        // RECHAZADA:
        // EXCEPCIÓN ADMINISTRATIVA
        //
        // Solo permitimos volver a ACEPTADA
        // en caso de error humano
        // -------------------------------------------------

        if(estadoActual == EstadoDevolucion.RECHAZADA){

            if(nuevoEstado != EstadoDevolucion.ACEPTADA){

                return "[ERROR] Una devolución RECHAZADA solo puede cambiar a ACEPTADA [X_X]";
            }
        }


        // -------------------------------------------------
        // COMPLETADA:
        // estado final, no puede modificarse
        // -------------------------------------------------

        if(estadoActual == EstadoDevolucion.COMPLETADA){

            return "[ERROR] La devolución ya fue COMPLETADA [X_X]";
        }


        // =====================================================
        // === SI PASA TODAS LAS VALIDACIONES ===
        // =====================================================

        // Se actualiza el estado

        devolucion.setEstado(nuevoEstado);

        // Guardamos cambios en BD

        repository.save(devolucion);

        // Si la devolución se completa,
        // actualizar pedido a REEMBOLSADO

        if(nuevoEstadoDTO.getEstado()
                == EstadoDevolucion.COMPLETADA){

            String urlActualizar =

                    "http://localhost:8085/pedidos/"
                    + devolucion.getPedidoId()
                    + "/reembolsado";

            RestTemplate restTemplate =
                    new RestTemplate();

            restTemplate.put(urlActualizar, null);

        }
        


        return "[+] Estado actualizado correctamente";
    }

    // -- (DELETE) MÉTODO ELIMINAR DEVOLUCION -- //

    public String eliminar(Integer id) {

        List<Devolucion> listaDevoluciones = repository.findAll();

        for (Devolucion devolucion : listaDevoluciones) {
            if (devolucion.getId().equals(id)) {
                repository.deleteById(id);
                return "[+] Devolucion Eliminada de la Base de Datos ... ";
            }
        }

        return "[ERROR] Devolucion No Encontrada [X_X] ... ";
    }

}
