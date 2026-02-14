package com.rabbitt.springboot_rabbitmq.config;

import ch.qos.logback.classic.pattern.MessageConverter;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Value("${rabbitmq.queue.name}")
    private String queueName;

    @Value("${rabbitmq.exchange.name}")
    private String exchangeName;

    @Value("${rabbitmq.routing.key}")
    private String routingKey;

    @Value(("${rabbitmq.queue.name-2}"))
    private String queueName2;

    @Value("${rabbitmq.routing.key-2}")
    private String routingKey2;

    // spring bean to create a queue
    @Bean
    public Queue queue() {
        return new Queue(queueName);
    }
    // spring bean for queue to store json messages
    @Bean
    public Queue queue2() {
        return new Queue(queueName2);
    }

    @Bean // spring bean to create an exchange
    public TopicExchange exchange() {
        return new TopicExchange(exchangeName);
    }

    @Bean // binding between queue and exchange using routing key
    public Binding binding() {
        return BindingBuilder.bind(queue())
                .to(exchange())
                .with(routingKey);
    }

    @Bean // binding between jsonqueue and exchange using routing key
    public Binding jsonBinding() { // same exchange but different routing key and queue
        return BindingBuilder.bind(queue2())
                .to(exchange())
                .with(routingKey2);
    }

    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public AmqpTemplate amqpTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(messageConverter());
        return rabbitTemplate;
    }

    // spring boot autoconfigure-
    // ConnectionFactory
    // RabbitTemplate
    // RabbitAdmin

}
