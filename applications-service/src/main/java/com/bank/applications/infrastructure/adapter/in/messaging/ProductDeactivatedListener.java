package com.bank.applications.infrastructure.adapter.in.messaging;

import com.bank.applications.application.port.in.HandleProductDeactivatedUseCase;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class ProductDeactivatedListener {

    private final HandleProductDeactivatedUseCase useCase;

    public ProductDeactivatedListener(HandleProductDeactivatedUseCase useCase) {
        this.useCase = useCase;
    }

    @RabbitListener(queues = "${app.rabbitmq.queue}")
    public void onProductDeactivated(ProductDeactivatedEvent event) {
        if (event != null && event.productCode() != null) {
            useCase.handle(event.eventId(), event.productCode());
        }
    }
}