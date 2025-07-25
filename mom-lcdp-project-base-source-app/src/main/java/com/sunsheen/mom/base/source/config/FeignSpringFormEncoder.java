package com.sunsheen.mom.base.source.config;

import feign.RequestTemplate;
import feign.Util;
import org.springframework.beans.factory.ObjectFactory;
import org.springframework.boot.autoconfigure.http.HttpMessageConverters;
import org.springframework.cloud.openfeign.support.SpringEncoder;
import org.springframework.stereotype.Component;

import java.io.File;
import java.lang.reflect.Type;
import java.util.Map;

@Component
public class FeignSpringFormEncoder extends SpringEncoder {
    public FeignSpringFormEncoder(ObjectFactory<HttpMessageConverters> messageConverters) {
        super(messageConverters);
    }

    @Override
    public void encode(Object object, Type bodyType, RequestTemplate template) {
        if (Util.MAP_STRING_WILDCARD == bodyType) {
            Map<String, Object> objectMap = (Map<String, Object>) object;
            File file = (File)objectMap.get("file");
            if (!file.exists()) {
                throw new IllegalArgumentException("文件不存在");
            }
            objectMap.put("file", new ByteArrayMultipartFile(file));
        }

        super.encode(object, bodyType, template);
    }
}
