package com.sunsheen.mom.base.source.utils;


import cn.hutool.core.io.IoUtil;
import org.msgpack.MessagePack;

import java.io.IOException;
import java.io.InputStream;


public class MessagePackUtil<T>{
    private T t;
    private MessagePack msp;
    public  MessagePackUtil(){
        this.msp=new MessagePack();
    }
    /**
    * 
    * @author LQ
    * @Describe 通过MessagePack加密字节数组
    * @params [t, fos]
    * @return void || created at 2023/8/17 11:18 
    *
    */
    public byte[] convertPojoToBytesAsMsp(T t) throws IOException {
        return this.msp.write(t);
    }
    /**
    * 
    * @author LQ
    * @Describe 根据输入流获取对象信息
    * @params [is]
    * @return T || created at 2023/8/17 11:33
    *
    */
    public T getPojoByMspFile(InputStream is,Class t) throws IOException {
        byte[] bytes= IoUtil.readBytes(is);
        return (T) this.msp.read(bytes,t);
    }
}
