package com.example.cuentas.rabbit;

import com.example.cuentas.config.RabbitMQConfig;
import com.example.cuentas.dto.ClienteCreadoEventDTO;
import com.example.cuentas.dto.ClienteEliminadoEventDTO;
import com.example.cuentas.service.CuentaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class ClienteEventListener {

    private static final Logger logger = LoggerFactory.getLogger(ClienteEventListener.class);

    private final CuentaService cuentaService;

    public ClienteEventListener(CuentaService cuentaService) {
        this.cuentaService = cuentaService;
    }

    @RabbitListener(queues = RabbitMQConfig.QUEUE_CLIENTE_CREADO)
    public void procesarClienteCreado(ClienteCreadoEventDTO evento) {
        try {
            logger.info("Evento recibido: Cliente creado con ID: {}", evento.getIdCliente());
            
            // LLamada al servicio para crear la cuenta automáticamente
            cuentaService.crearCuentaParaNuevoCliente(evento);
            
            logger.info("Cuenta creada exitosamente para el cliente ID: {}", evento.getIdCliente());
        } catch (Exception e) {
            logger.error("Error al procesar evento de cliente creado: {}", e.getMessage(), e);
            // NOTA: Posteriormente se puede implementar lógica de retry o dead letter queue
            throw e;
        }
    }

    @RabbitListener(queues = RabbitMQConfig.QUEUE_CLIENTE_ELIMINADO)
    public void procesarClienteEliminado(ClienteEliminadoEventDTO evento) {
        try {
            logger.info("Evento recibido: Cliente eliminado con ID: {} (Identificación: {})", 
                    evento.getIdCliente(), evento.getIdentificacion());
            
            // Llamada al servicio para desactivar las cuentas del cliente (soft delete)
            cuentaService.desactivarCuentasPorClienteEliminado(evento.getIdCliente());
            
            logger.info("Cuentas desactivadas exitosamente para el cliente eliminado ID: {}", evento.getIdCliente());
        } catch (Exception e) {
            logger.error("Error al procesar evento de cliente eliminado: {}", e.getMessage(), e);
            // NOTA: Posteriormente se puede implementar lógica de retry o dead letter queue
            throw e;
        }
    }
}
