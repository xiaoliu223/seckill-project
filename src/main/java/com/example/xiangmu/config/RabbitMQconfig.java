package com.example.xiangmu.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.amqp.core.Queue;

@Configuration
public class RabbitMQconfig {
    public static final String QUEUE_NAME = "seckillQueue";
    @Bean
    public Queue queue() {
        return new Queue(QUEUE_NAME, true);
    }
}
