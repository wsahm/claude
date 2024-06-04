package com.sunsheen.mom.base.source.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;



//@PropertySource("classpath:application-commonParameter.yml")
@Component
@Data
public class CommonParameterConfig {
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
    /**********************websocket**************************/
    //WebSocket 目前没有使用，禁用
//    @Value ("${websocket.prefix}")
//    private String websocketPrefix;
//    @Value("${websocket.backmessage}")
//    private String websocketBackMessage;
    /**********************rabbitMq**************************/

}
