package com.sunsheen.mom.generate.test.rabbitmq;

import com.alibaba.fastjson2.JSON;
import com.sunsheen.jfids.das.spring.common.utils.JSONUtil;
import com.sunsheen.mom.generate.pojo.vo.rabbitmq.MessageBody;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessagePostProcessor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.postprocessor.DeflaterPostProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import java.util.Date;

@SpringBootTest
@TestPropertySource(locations = "classpath:test-application.yml")
public class ProducerTopicsSpringbootApplicationTests {

    @Autowired
    RabbitTemplate rabbitTemplate;

    @Test
    public void Producer_topics_springbootTest() {


        MessageBody messageBody = new MessageBody();
        messageBody.setProjectName("projectname");
        messageBody.setProjectAsName("项目中文名字");
        messageBody.setCreator("管理员");
        messageBody.setDateTime(new Date().getTime());

        // 创建一个 MessagePostProcessor 对象，对消息进行进一步处理
        MessagePostProcessor messagePostProcessor = message -> {
            // 在这里可以对消息进行处理，比如设置消息的属性等
            message.getMessageProperties().setHeader("contentType", "application/json");
            return message;
        };


        //使用rabbitTemplate发送消息
        String message = "send 创建项目";
        /**
         * 参数：
         * 1、交换机名称
         * 2、routingKey
         * 3、消息内容
         */
        rabbitTemplate.convertAndSend("exchange_topics_project-manager", "project-manager", JSON.toJSONString(messageBody), messagePostProcessor);
    }
}
