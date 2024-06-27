package com.sunsheen.mom.generate.service.impl;

import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.enums.MessageType;
import com.sunsheen.mom.generate.pojo.vo.rabbitmq.ProjectMessage;
import com.sunsheen.mom.generate.service.NotificationService;
import org.springframework.amqp.core.MessagePostProcessor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class NotificationServiceImpl implements NotificationService {

    private final RabbitTemplate rabbitTemplate;

    private static boolean CONNECTABLE = true;

    public NotificationServiceImpl(RabbitTemplate rabbitTemplate) {
        try {
            rabbitTemplate.getConnectionFactory().createConnection().close();
        } catch (Exception e) {
            CONNECTABLE = false;
        }

        this.rabbitTemplate = rabbitTemplate;
    }

    @Override
    public void createProject(String projectName, String projectAsName, String creator) {
        if (!CONNECTABLE) {
            return;
        }
        ProjectMessage projectMessage = new ProjectMessage();
        projectMessage.setProjectName(projectName);
        projectMessage.setProjectAsName(projectAsName);
        projectMessage.setCreator(creator);
        projectMessage.setType(MessageType.create.name());
        projectMessage.setDateTime(new Date().getTime());

        // 创建一个 MessagePostProcessor 对象，对消息进行进一步处理
        MessagePostProcessor messagePostProcessor = message -> {
            // 在这里可以对消息进行处理，比如设置消息的属性等
            message.getMessageProperties().setHeader("contentType", MediaType.APPLICATION_JSON_VALUE);
            return message;
        };

        rabbitTemplate.convertAndSend(ProjectConstants.PROJECT_MANAGER_EXCHANGE_TOPICS, ProjectConstants.PROJECT_MANAGER_QUEUE, JSON.toJSONString(projectMessage), messagePostProcessor);
    }

    @Override
    public void deleteProject(String projectName, String creator) {
        if (!CONNECTABLE) {
            return;
        }
        ProjectMessage projectMessage = new ProjectMessage();
        projectMessage.setProjectName(projectName);
        projectMessage.setCreator(creator);
        projectMessage.setType(MessageType.delete.name());
        projectMessage.setDateTime(new Date().getTime());

        // 创建一个 MessagePostProcessor 对象，对消息进行进一步处理
        MessagePostProcessor messagePostProcessor = message -> {
            // 在这里可以对消息进行处理，比如设置消息的属性等
            message.getMessageProperties().setHeader("contentType", MediaType.APPLICATION_JSON_VALUE);
            return message;
        };

        rabbitTemplate.convertAndSend(ProjectConstants.PROJECT_MANAGER_EXCHANGE_TOPICS, ProjectConstants.PROJECT_MANAGER_QUEUE, JSON.toJSONString(projectMessage), messagePostProcessor);
    }

    @Override
    public void createScene() {

    }

    @Override
    public void deleteScene() {

    }

    @Override
    public void createSceneUtil() {

    }

    @Override
    public void deleteSceneUtil() {

    }

    @Override
    public void createPage() {

    }

    @Override
    public void deletePage() {

    }

    @Override
    public void createPageFlow() {

    }

    @Override
    public void deletePageFlow() {

    }
}
