package com.sunsheen.mom.version.gogs;

import com.sunsheen.mom.version.gogs.properties.GogsProperties;
import com.sunsheen.mom.version.gogs.service.GogsCodeServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

public class GogsCodeServiceTest {
    @Test
    public void pullEnforceConflictResolution() {
        GogsProperties gogsProperties = new GogsProperties();
        gogsProperties.setUrl("http://git.hearker.com");
        gogsProperties.setPassword("wsahm1314");
        gogsProperties.setUsername("wensong");
        GogsCodeServiceImpl gogsCodeService = new GogsCodeServiceImpl(gogsProperties);
        gogsCodeService.pullEnforceConflictResolution("E:\\sx\\code\\src\\test2-backend", "test2-backend");
    }
}
