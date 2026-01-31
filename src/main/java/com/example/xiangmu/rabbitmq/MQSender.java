package com.example.xiangmu.rabbitmq;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class MQSender {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    /**
     * 发送秒杀信息
     * @param message 这里的 message 可以是一个 JSON 字符串，包含 UserID 和 GoodsID
     */
    public void sendSeckillMessage(String message) {
        log.info("发送秒杀消息：" + message);
        // 交换机用默认的 (空字符串)，路由键设为 "seckillQueue"
        rabbitTemplate.convertAndSend("seckillQueue", message);
    }
}