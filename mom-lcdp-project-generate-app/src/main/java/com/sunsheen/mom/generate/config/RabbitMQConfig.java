package com.sunsheen.mom.generate.config;

import com.sunsheen.mom.generate.constants.ProjectConstants;
import org.springframework.amqp.core.*;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Bean(ProjectConstants.PROJECT_MANAGER_EXCHANGE_TOPICS)
    public Exchange projectManagerTopics() {
        //durable(true) 持久化，mq重启之后交换机还在
        return ExchangeBuilder.topicExchange(ProjectConstants.PROJECT_MANAGER_EXCHANGE_TOPICS).durable(true).build();
    }

    @Bean(ProjectConstants.PROJECT_MANAGER_QUEUE)
    public Queue projectManagerQueue() {
        return new Queue(ProjectConstants.PROJECT_MANAGER_QUEUE);
    }

    @Bean
    public Binding bindProjectManagerQueue(@Qualifier(ProjectConstants.PROJECT_MANAGER_QUEUE) Queue queue,
                                           @Qualifier(ProjectConstants.PROJECT_MANAGER_EXCHANGE_TOPICS) Exchange exchange) {
        return BindingBuilder.bind(queue).to(exchange).with(ProjectConstants.PROJECT_MANAGER_QUEUE + ".#").noargs();
    }

}
