package com.sunsheen.mom.version.gogs.api;

import com.sunsheen.mom.version.gogs.pojo.GogsCreateHooksDto;
import com.sunsheen.mom.version.common.pojo.ReposDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = "gogs", url = "${mom.vcs.gogs.url}")
public interface GogsApi {

	@PostMapping(value = "/api/v1/user/repos", consumes = MediaType.APPLICATION_JSON_VALUE)
	ResponseEntity<ReposDto> createRepos(@RequestParam("token") String token, @RequestBody String params);

	@PostMapping(value = "/api/v1/org/{orgName}/repos", consumes = MediaType.APPLICATION_JSON_VALUE)
	ResponseEntity<ReposDto> createRepos(@RequestParam("token") String token, @PathVariable("orgName") String orgName,
			@RequestBody String params);

	@PostMapping(value = "/api/v1/repos/{username}/{repoName}/hooks", consumes = MediaType.APPLICATION_JSON_VALUE)
	ResponseEntity<GogsCreateHooksDto> createHooks(@RequestParam("token") String token,
			@PathVariable("username") String username, @PathVariable("repoName") String repoName,
			@RequestBody String params);

	@GetMapping(value = "/api/v1/repos/{username}/{repoName}/hooks")
	List<GogsCreateHooksDto> findHooks(@RequestParam("token") String token,
			@PathVariable("username") String username, @PathVariable("repoName") String repoName);

	@DeleteMapping(value = "/api/v1/repos/{username}/{repoName}")
	ResponseEntity<String> delRepos(@RequestParam("token") String token, @PathVariable("username") String username,
			@PathVariable("repoName") String repoName);

	@GetMapping(value = "/api/v1/user/repos")
	List<ReposDto> getAllRepos(@RequestParam("token") String token);
}
