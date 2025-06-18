package com.sunsheen.mom.generate.service.system.impl;

import com.alibaba.fastjson.JSON;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.utils.TokenUtil;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.service.system.NavigationService;
import com.sunsheen.mom.generate.utils.PathFactory;
import com.sunsheen.mom.system.service.SystemNavigationService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

@Service
public class NavigationServiceImpl implements NavigationService {
    @Resource
    private SystemNavigationService systemNavigationService;
    @Resource(name= ProjectConstants.ROOT_PATH)
    private String rootPath;
    @Override
    public Restful<?> list() {
        String token = TokenUtil.getToken();
        return systemNavigationService.list("", token);
    }

    @Override
    public Restful<?> saveTemporary(Object data) {
        String path = PathFactory.getTemporaryNavigationFilePath(rootPath);
        FileUtil.writeString(JSON.toJSONString(data), path);
        return Restful.ok("保存成功");
    }

    @Override
    public Restful<?> getTemporary() {
        String path = PathFactory.getTemporaryNavigationFilePath(rootPath);
        if (!FileUtil.exist(path)) {
            return Restful.error("临时导航数据不存在");
        }
        String content = FileUtil.readString(path);
        return Restful.okWithData(JSON.parse(content));
    }
}
