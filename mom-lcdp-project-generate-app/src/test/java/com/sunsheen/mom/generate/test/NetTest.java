package com.sunsheen.mom.generate.test;

import cn.hutool.core.net.NetUtil;
import org.junit.jupiter.api.Test;

public class NetTest {

    @Test
    public void getLocalIp() {
        String ip = NetUtil.getLocalhostStr();
        System.out.println(ip);
    }
}
