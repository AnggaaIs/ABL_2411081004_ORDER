package com.angga.order.config;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

  public static final String ORDER_EMAIL_QUEUE = "order.email.queue";
  public static final String ORDER_READ_QUEUE = "order.read.queue";

  @Bean
  public Queue orderEmailQueue() {
    return new Queue(ORDER_EMAIL_QUEUE, true);
  }

  @Bean
  public Queue orderReadQueue() {
    return new Queue(ORDER_READ_QUEUE, true);
  }
}