package com.example.clientes.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    // Nombres de exchange, queue y routing key
    public static final String EXCHANGE = "banco.exchange";
    public static final String QUEUE_CLIENTE_CREADO = "cliente.creado.queue";
    public static final String ROUTING_KEY_CLIENTE_CREADO = "cliente.creado";
    public static final String QUEUE_CLIENTE_ELIMINADO = "cliente.eliminado.queue";
    public static final String ROUTING_KEY_CLIENTE_ELIMINADO = "cliente.eliminado";

    @Bean
    public Queue clienteCreadoQueue() {
        return new Queue(QUEUE_CLIENTE_CREADO, true);
    }

    @Bean
    public Queue clienteEliminadoQueue() {
        return new Queue(QUEUE_CLIENTE_ELIMINADO, true);
    }

    @Bean
    public TopicExchange exchange() {
        return new TopicExchange(EXCHANGE);
    }

    @Bean
    public Binding clienteCreadoBinding(Queue clienteCreadoQueue, TopicExchange exchange) {
        return BindingBuilder
                .bind(clienteCreadoQueue)
                .to(exchange)
                .with(ROUTING_KEY_CLIENTE_CREADO);
    }

    @Bean
    public Binding clienteEliminadoBinding(Queue clienteEliminadoQueue, TopicExchange exchange) {
        return BindingBuilder
                .bind(clienteEliminadoQueue)
                .to(exchange)
                .with(ROUTING_KEY_CLIENTE_ELIMINADO);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(jsonMessageConverter());
        return rabbitTemplate;
    }
}
