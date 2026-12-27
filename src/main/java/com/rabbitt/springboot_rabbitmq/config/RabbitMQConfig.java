package com.rabbitt.springboot_rabbitmq.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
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

    @Value("${rabbitmq.queue.json.name}")
    private String jsonQueue;
//
    @Value("${rabbitmq.queue.routing.json.key}")
    private String jsonRoutingKey;

    @Bean // spring bean to create an exchange
    public TopicExchange exchange() {
        return new TopicExchange(exchangeName);
    }

    // spring bean to create a queue
    @Bean
    public Queue queue() {
        return new Queue(queueName);
    }
    // spring bean for queue to store json messages
    @Bean
    public Queue jsonQueue() {
        return new Queue(jsonQueue);
    }

    @Bean // binding between queue and exchange using routing key
    public Binding binding() {
        return BindingBuilder.bind(queue())
                .to(exchange())
                .with(routingKey);
    }

    @Bean // binding between json queue and exchange using routing key
    public Binding jsonBinding() { // same exchange but different routing key and queue
        return BindingBuilder
                .bind(jsonQueue())
                .to(exchange())
                .with(jsonRoutingKey);
    }

    @Bean
    public MessageConverter converter() {
        return new JacksonJsonMessageConverter();
    }

    @Bean
    public AmqpTemplate amqpTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(converter());
        return rabbitTemplate;
    }

    // springBoot autoconfigure-
    // ConnectionFactory
    // RabbitTemplate
    // RabbitAdmin
}
