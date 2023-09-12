package com.sunsheen.mom.generate.task;

import com.sunsheen.mom.generate.service.ExampleService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ExampleTask {

    private final ExampleService exampleService;

    public ExampleTask(ExampleService exampleService) {
        this.exampleService = exampleService;
    }

    @Scheduled(cron = "0 0 0 * * ?")
    public void clearExample() {
        exampleService.clearAll();
    }
}
