package com.sunsheen.mom.generate.api;

import com.sunsheen.mom.generate.pojo.dto.pm.DefinitionDto;
import com.sunsheen.mom.generate.pojo.dto.pm.PmResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;

@FeignClient(name = "pm", url = "${mom.pm.url}")
public interface PmApi {

    @PostMapping(value = "/das-pm/pm/definition", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    ResponseEntity<PmResponse> createDefinition(DefinitionDto definitionDto);

}
