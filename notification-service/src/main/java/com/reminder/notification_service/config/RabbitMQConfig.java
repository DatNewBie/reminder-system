package com.reminder.notification_service.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Value("${rabbitmq.exchange}")
    private String exchange;

    @Value("${rabbitmq.dlx}")
    private String dlx;

    @Value("${rabbitmq.email.queue}")
    private String emailQueue;

    @Value("${rabbitmq.email.routing-key}")
    private String emailRoutingKey;

    @Value("${rabbitmq.email.dlq}")
    private String emailDlq;

    @Value("${rabbitmq.sms.queue}")
    private String smsQueue;

    @Value("${rabbitmq.sms.routing-key}")
    private String smsRoutingKey;

    @Value("${rabbitmq.sms.dlq}")
    private String smsDlq;

    @Value("${rabbitmq.push.queue}")
    private String pushQueue;

    @Value("${rabbitmq.push.routing-key}")
    private String pushRoutingKey;

    @Value("${rabbitmq.push.dlq}")
    private String pushDlq;

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(ConnectionFactory connectionFactory) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(jsonMessageConverter());
        return factory;
    }

    @Bean
    public TopicExchange exchange() {
        return new TopicExchange(exchange);
    }

    @Bean
    public TopicExchange deadLetterExchange() {
        return new TopicExchange(dlx);
    }

    @Bean
    public Queue emailQueue() {
        return QueueBuilder.durable(emailQueue)
                .withArgument("x-dead-letter-exchange", dlx)
                .withArgument("x-dead-letter-routing-key", emailDlq)
                .withArgument("x-message-ttl", 300000)
                .build();
    }

    @Bean
    public Queue emailDlq() {
        return new Queue(emailDlq, true);
    }

    @Bean
    public Binding emailBinding() {
        return BindingBuilder.bind(emailQueue()).to(exchange()).with(emailRoutingKey);
    }

    @Bean
    public Binding emailDlqBinding() {
        return BindingBuilder.bind(emailDlq()).to(deadLetterExchange()).with(emailDlq);
    }

    @Bean
    public Queue smsQueue() {
        return QueueBuilder.durable(smsQueue)
                .withArgument("x-dead-letter-exchange", dlx)
                .withArgument("x-dead-letter-routing-key", smsDlq)
                .withArgument("x-message-ttl", 300000)
                .build();
    }

    @Bean
    public Queue smsDlq() {
        return new Queue(smsDlq, true);
    }

    @Bean
    public Binding smsBinding() {
        return BindingBuilder.bind(smsQueue()).to(exchange()).with(smsRoutingKey);
    }

    @Bean
    public Binding smsDlqBinding() {
        return BindingBuilder.bind(smsDlq()).to(deadLetterExchange()).with(smsDlq);
    }

    @Bean
    public Queue pushQueue() {
        return QueueBuilder.durable(pushQueue)
                .withArgument("x-dead-letter-exchange", dlx)
                .withArgument("x-dead-letter-routing-key", pushDlq)
                .withArgument("x-message-ttl", 300000)
                .build();
    }

    @Bean
    public Queue pushDlq() {
        return new Queue(pushDlq, true);
    }

    @Bean
    public Binding pushBinding() {
        return BindingBuilder.bind(pushQueue()).to(exchange()).with(pushRoutingKey);
    }

    @Bean
    public Binding pushDlqBinding() {
        return BindingBuilder.bind(pushDlq()).to(deadLetterExchange()).with(pushDlq);
    }
}
