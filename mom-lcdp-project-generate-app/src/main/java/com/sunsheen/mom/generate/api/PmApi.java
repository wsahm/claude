package com.sunsheen.mom.generate.api;

import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.pm.DefinitionDto;
import com.sunsheen.mom.generate.pojo.dto.pm.PmResponse;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@ConditionalOnProperty(name = "mom.pm.url")
@FeignClient(name = ProjectConstants.APP_NAME_PM, url = "${mom.pm.url}")
public interface PmApi {

    @GetMapping(value = "/health")
    ResponseEntity<Object> health();

    @PostMapping(value = "/pm/definition", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    ResponseEntity<PmResponse> createDefinition(DefinitionDto definitionDto);

}
