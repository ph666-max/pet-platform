package com.pet.common.config;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String QUEUE_ORDER_TIMEOUT = "order.timeout.queue";
    public static final String QUEUE_COUPON_EXPIRE = "coupon.expire.queue";

    @Bean
    public Queue orderTimeoutQueue() {
        return new Queue(QUEUE_ORDER_TIMEOUT, true);
    }

    @Bean
    public Queue couponExpireQueue() {
        return new Queue(QUEUE_COUPON_EXPIRE, true);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
