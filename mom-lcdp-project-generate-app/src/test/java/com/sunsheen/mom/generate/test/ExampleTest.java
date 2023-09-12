package com.sunsheen.mom.generate.test;

import com.sunsheen.mom.generate.service.ExampleService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class ExampleTest {

    @Autowired
    private ExampleService exampleService;

    @Test
    public void clearExample() {
        exampleService.clearAll();
    }
}
