package com.sunsheen.mom.task.fegin;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "dasliam", url = "${mom.task.iam.url}")
public interface DasIamApi {
	@GetMapping("/das-iam/external/users-roles")
	ResponseEntity<String> getUserListByRoleCode(@RequestParam(value = "userId", required = false) String userId,
			@RequestParam(value = "roleId", required = false) String roleId);

	@GetMapping("/das-iam/external/users-roles")
	ResponseEntity<String> getRoleListByUserId(@RequestParam(value = "userId", required = false) String userId,
			@RequestParam(value = "roleId", required = false, defaultValue = "") String roleId);

	@GetMapping("/das-iam/roles/all")
	ResponseEntity<String> getRoleList(@RequestParam("page") int page, @RequestParam("limit") int limit);

	@GetMapping("/das-iam/external/user")
	ResponseEntity<String> getUser(@RequestParam("account") String account,
			@RequestParam(value = "authentication", required = false) String authentication);

	@GetMapping("/das-iam/users/all")
	ResponseEntity<String> getUserList(@RequestParam("page") int page, @RequestParam("limit") int limit);

	@GetMapping("/das-iam/permissions/group/all")
	ResponseEntity<String> getPermissionGroupList(@RequestParam("page") int page, @RequestParam("limit") int limit);
}
