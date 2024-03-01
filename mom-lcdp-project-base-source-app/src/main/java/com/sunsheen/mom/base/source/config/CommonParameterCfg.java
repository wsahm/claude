package com.sunsheen.mom.base.source.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;



//@PropertySource("classpath:application-commonParameter.yml")
@Component
@Data
public class CommonParameterCfg {
    @Value("${token.loginTokenTime}")
    private long loginTimeout;
    @Value ("${redis.expireTime}")
    private long expireTime;
    @Value ("${page.defaultPageIndex}")
    private int defaultPageIndex;
    @Value ("${page.defaultPageSize}")
    private int defaultPageSize;
    @Value ("${gitAdmin.account}")
    private String account;
    @Value ("${gitAdmin.passwd}")
    private String passwd;
    @Value ("${space.temp.downpath}")
    private String downTmpPath;
    @Value ("${space.temp.analysispath}")
    private String analysisTmpPath;
    /**********************websocket**************************/
    @Value ("${websocket.prefix}")
    private String websocketPrefix;
    @Value("${websocket.backmessage}")
    private String websocketBackMessage;
    /**********************rabbitMq**************************/

}
