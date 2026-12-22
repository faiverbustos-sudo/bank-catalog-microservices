package com.bank.products.infrastructure.adapter.out.messaging;

import com.bank.products.application.port.out.ProductEventPublisherPort;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class RabbitProductEventPublisherAdapter implements ProductEventPublisherPort {

    private final RabbitTemplate rabbitTemplate;
    private final String exchange;
    private final String routingKey;

    public RabbitProductEventPublisherAdapter(
            RabbitTemplate rabbitTemplate,
            @Value("${app.rabbitmq.exchange}") String exchange,
            @Value("${app.rabbitmq.routing-key}") String routingKey
    ) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
        this.routingKey = routingKey;
    }

    @Override
    public void publishProductDeactivated(String productCode) {
        rabbitTemplate.convertAndSend(exchange, routingKey, ProductDeactivatedEvent.of(productCode));
    }
}