package com.research.service.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {
    
    @Value("${rabbitmq.queue.delete-audit}")
    private String deleteAuditQueue;
    
    @Value("${rabbitmq.exchange.audit}")
    private String auditExchange;
    
    @Value("${rabbitmq.routing-key.delete}")
    private String deleteRoutingKey;
    
    @Bean
    public Queue deleteAuditQueue() {
        return new Queue(deleteAuditQueue, true);
    }
    
    @Bean
    public TopicExchange auditExchange() {
        return new TopicExchange(auditExchange);
    }
    
    @Bean
    public Binding deleteAuditBinding() {
        return BindingBuilder
                .bind(deleteAuditQueue())
                .to(auditExchange())
                .with(deleteRoutingKey);
    }
    
    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }
    
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter());
        return template;
    }
}

