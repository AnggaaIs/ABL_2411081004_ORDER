package com.angga.order.messaging;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.angga.order.config.RabbitMQConfig;
import com.angga.order.dto.OrderEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class OrderEventPublisher {

  public static final String ORDER_CREATED = "ORDER_CREATED";
  public static final String ORDER_UPDATED = "ORDER_UPDATED";
  public static final String ORDER_DELETED = "ORDER_DELETED";

  @Autowired
  private RabbitTemplate rabbitTemplate;

  private final ObjectMapper objectMapper = new ObjectMapper()
      .registerModule(new JavaTimeModule())
      .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

  public void publishOrderCreated(OrderEvent event) {
    publish(ORDER_CREATED, event);
  }

  public void publishOrderUpdated(OrderEvent event) {
    publish(ORDER_UPDATED, event);
  }

  public void publishOrderDeleted(OrderEvent event) {
    publish(ORDER_DELETED, event);
  }

  private void publish(String eventType, OrderEvent event) {
    event.setEventType(eventType);
    try {
      String payload = objectMapper.writeValueAsString(event);
      // email
      rabbitTemplate.convertAndSend(RabbitMQConfig.ORDER_EMAIL_QUEUE, payload);
      // read
      rabbitTemplate.convertAndSend(RabbitMQConfig.ORDER_READ_QUEUE, payload);
      log.info("Publish {} id={}", eventType, event.getId());
    } catch (Exception e) {
      log.error("Gagal publish order event: {}", e.getMessage());
    }
  }
}
