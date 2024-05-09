package com.sunsheen.mom.generate.config;

import org.springframework.amqp.core.*;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Bean("exchange_topics_project-manager")
    public Exchange projectManagerTopics() {
        //durable(true) 持久化，mq重启之后交换机还在
        return ExchangeBuilder.topicExchange("exchange_topics_project-manager").durable(true).build();
    }

    @Bean("project-manager")
    public Queue projectManagerQueue() {
        return new Queue("project-manager");
    }

    @Bean
    public Binding bindingPojectManagerQueue(@Qualifier("project-manager") Queue queue, @Qualifier("exchange_topics_project-manager") Exchange exchange) {
        return BindingBuilder.bind(queue).to(exchange).with("project-manager.#").noargs();
    }

}
