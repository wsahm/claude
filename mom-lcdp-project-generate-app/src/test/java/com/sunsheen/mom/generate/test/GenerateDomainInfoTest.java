/**
 *
 */
package com.sunsheen.mom.generate.test;

import cn.hutool.core.io.FileUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONUtil;

import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.common.pojo.metadata.factory.DomainMetadata;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author zhengfan
 * @date 2023年11月8日
 */
public class GenerateDomainInfoTest {
    @Test
    public void generateDomainDomnInfoTest() {
        HttpResponse response = HttpRequest
                .get("http://sslq.gnway.cc:8000/api/tree/from/domn?condition=&fromScene=Y&domainType=normal_iso")
                .execute();
        Map<String, Object> map = JSONUtil.toBean(response.body(), Map.class);
        JSONArray jsonArray = (JSONArray) map.get("data");
        List<Map> domainList = JSONUtil.toList(jsonArray, Map.class);
        Map<String, DomainMetadata> resultMap = new HashMap<>();

        for (Map<String, Object> domain : domainList) {
            // 设置域
            DomainMetadata domainMetadata = new DomainMetadata();
            resultMap.put(domain.get("code").toString(), domainMetadata);

            DomainMetadata.Meta meta = new BaseMetadata.Meta();
            domainMetadata.setMeta(meta);
            DomainMetadata.Reference reference = new DomainMetadata.Reference();
            domainMetadata.setReference(reference);
            domainMetadata.setSource(new DomainMetadata.Source());

            meta.setCode(domain.get("code").toString());
            meta.setName(domain.get("name").toString());
            meta.setVersion(domain.get("version").toString());
            meta.setDescribe(domain.get("desc").toString());
            meta.setCreator("");

            JSONArray childrenArray = (JSONArray) domain.get("children");
            if (childrenArray == null) {
                continue;
            }
            List<Map> subDomainList = JSONUtil.toList(childrenArray, Map.class);
            for (Map<String, Object> subDomain : subDomainList) {
                DomainMetadata subDomainMetadata = new DomainMetadata();
                resultMap.put(subDomain.get("code").toString(), subDomainMetadata);

                DomainMetadata.Meta subMeta = new DomainMetadata.Meta();
                DomainMetadata.Reference subReference = new DomainMetadata.Reference();
                subDomainMetadata.setMeta(subMeta);
                subDomainMetadata.setReference(subReference);
                subDomainMetadata.setSource(new DomainMetadata.Source());

                // 设置reference
                subReference.setBelong(domain.get("code").toString());
                // 设置meta
                subMeta.setCode(subDomain.get("code").toString());
                subMeta.setName(subDomain.get("name").toString());
                subMeta.setVersion(subDomain.get("version").toString());
                subMeta.setDescribe(subDomain.get("desc").toString());
                subMeta.setCreator("");
            }
        }
        String jsonResult = JSONUtil.toJsonStr(resultMap);

        FileUtil.writeUtf8String(jsonResult,
                FileUtil.touch("E:\\hearken-workspace\\mom-lcdp\\mom-lcdp-front\\domain.info.json"));

    }

}
