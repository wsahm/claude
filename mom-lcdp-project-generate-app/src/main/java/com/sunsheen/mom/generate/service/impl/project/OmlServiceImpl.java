package com.sunsheen.mom.generate.service.impl.project;

import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.OmlService;
import org.springframework.stereotype.Service;

@Service
public class OmlServiceImpl implements OmlService {

    private final GlobalProperties globalProperties;

    private final String rootPath;

    public OmlServiceImpl(GlobalProperties globalProperties) {
        this.globalProperties = globalProperties;
        this.rootPath = globalProperties.getProject().getRootPath();
    }


    @Override
    public void add(String projectName, String code, String name, String belong) {
        OmlMetadata metadata = readOml(rootPath, projectName);
        OmlMetadata.Reference ref = new OmlMetadata.Reference();
        ref.setName(name);
        ref.setCode(code);
        ref.setBelong(belong);
        metadata.getReference().put(code, ref);
        writeOml(metadata, rootPath, projectName);
    }

    @Override
    public OmlMetadata.Reference delete(String projectName, String code) {
        OmlMetadata metadata = readOml(rootPath, projectName);
        OmlMetadata.Reference delete = metadata.getReference().get(code);
        metadata.getReference().remove(code);
        writeOml(metadata, rootPath, projectName);
        return delete;
    }

    @Override
    public OmlMetadata.Reference get(String projectName, String code) {
        OmlMetadata metadata = readOml(rootPath, projectName);
        OmlMetadata.Reference ref = metadata.getReference().get(code);
        return ref;
    }
}
