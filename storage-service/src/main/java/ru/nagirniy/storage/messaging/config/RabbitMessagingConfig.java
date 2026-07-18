package ru.nagirniy.storage.messaging.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMessagingConfig {

    public static final String ORDERS_EXCHANGE = "orders.exchange";
    public static final String STORAGE_EXCHANGE = "storage.exchange";

    public static final String STORAGE_APPROVAL_QUEUE = "storage.order.approval.queue";
    public static final String ORDER_APPROVED_QUEUE = "order.approved.queue";
    public static final String ORDER_REJECTED_QUEUE = "order.rejected.queue";

    public static final String ORDER_SENT_FOR_APPROVAL_KEY = "order.sent.for.approval";
    public static final String ORDER_APPROVED_KEY = "order.approved";
    public static final String ORDER_REJECTED_KEY = "order.rejected";

    @Bean
    public DirectExchange ordersExchange() {
        return new DirectExchange(ORDERS_EXCHANGE);
    }

    @Bean
    public DirectExchange storageExchange() {
        return new DirectExchange(STORAGE_EXCHANGE);
    }

    @Bean
    public Queue storageApprovalQueue() {
        return new Queue(STORAGE_APPROVAL_QUEUE);
    }

    @Bean
    public Queue orderApprovedQueue() {
        return new Queue(ORDER_APPROVED_QUEUE);
    }

    @Bean
    public Queue orderRejectedQueue() {
        return new Queue(ORDER_REJECTED_QUEUE);
    }

    @Bean
    public Binding storageApprovalBinding() {
        return BindingBuilder.bind(storageApprovalQueue()).to(ordersExchange()).with(ORDER_SENT_FOR_APPROVAL_KEY);
    }

    @Bean
    public Binding orderApprovedBinding() {
        return BindingBuilder.bind(orderApprovedQueue()).to(storageExchange()).with(ORDER_APPROVED_KEY);
    }

    @Bean
    public Binding orderRejectedBinding() {
        return BindingBuilder.bind(orderRejectedQueue()).to(storageExchange()).with(ORDER_REJECTED_KEY);
    }
}
