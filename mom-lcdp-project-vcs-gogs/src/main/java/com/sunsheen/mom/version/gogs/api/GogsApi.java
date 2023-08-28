package com.sunsheen.mom.version.gogs.api;

import com.sunsheen.mom.version.gogs.pojo.CreateRepoDto;
import com.sunsheen.mom.version.gogs.pojo.GogsCreateHooksDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "gogs", url = "${mom.vcs.gogs.repository-url}")
public interface GogsApi {

    @PostMapping(value = "/api/v1/user/repos", consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<CreateRepoDto> createRepos(@RequestParam("token") String token, @RequestBody String params);


    @PostMapping(value = "/api/v1/repos/{username}/{repoName}/hooks", consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<GogsCreateHooksDto> createHooks(@RequestParam("token") String token, @PathVariable("username") String username,
                                                   @PathVariable("repoName") String repoName, @RequestBody String params);

    @DeleteMapping(value = "/api/v1/repos/{username}/{repoName}")
    ResponseEntity<String> delRepos(@RequestParam("token") String token, @PathVariable("username") String username,
                                    @PathVariable("repoName") String repoName);
}
