package com.research.service.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class MessagePublisherService {
    
    private final RabbitTemplate rabbitTemplate;
    
    @Value("${rabbitmq.exchange.audit}")
    private String auditExchange;
    
    @Value("${rabbitmq.routing-key.delete}")
    private String deleteRoutingKey;
    
    public void publishDeleteAudit(Map<String, Object> auditData) {
        try {
            rabbitTemplate.convertAndSend(auditExchange, deleteRoutingKey, auditData);
            log.info("Delete audit message published for entity: {} with id: {}", 
                    auditData.get("entityType"), auditData.get("entityId"));
        } catch (Exception e) {
            log.error("Error publishing delete audit message: {}", e.getMessage(), e);
        }
    }
}

