package com.example.clientes.rabbit;

import com.example.clientes.config.RabbitMQConfig;
import com.example.clientes.dto.ClienteCreadoEventDTO;
import com.example.clientes.dto.ClienteEliminadoEventDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class ClienteEventPublisher {

    private static final Logger logger = LoggerFactory.getLogger(ClienteEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;

    public ClienteEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publicarClienteCreado(ClienteCreadoEventDTO evento) {
        try {
            logger.info("Publicando evento de cliente creado: {}", evento);
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.EXCHANGE,
                    RabbitMQConfig.ROUTING_KEY_CLIENTE_CREADO,
                    evento
            );
            logger.info("Evento publicado exitosamente para el cliente ID: {}", evento.getIdCliente());
        } catch (Exception e) {
            logger.error("Error al publicar evento de cliente creado: {}", e.getMessage(), e);
            // En producción, se puede manejar reintentando o almacenando en una cola de errores
        }
    }

    public void publicarClienteEliminado(ClienteEliminadoEventDTO evento) {
        try {
            logger.info("Publicando evento de cliente eliminado: {}", evento);
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.EXCHANGE,
                    RabbitMQConfig.ROUTING_KEY_CLIENTE_ELIMINADO,
                    evento
            );
            logger.info("Evento de eliminación publicado exitosamente para el cliente ID: {}", evento.getIdCliente());
        } catch (Exception e) {
            logger.error("Error al publicar evento de cliente eliminado: {}", e.getMessage(), e);
            // En producción, se puede manejar reintentando o almacenando en una cola de errores
        }
    }
}
