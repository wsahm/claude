/**
 * 
 */
package com.sunsheen.mom.version;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.sunsheen.mom.version.common.service.RepositoryBranchService;

/**
 * @author zhengfan
 * @Date 2023年6月19日
 * @Type BranchTest
 */
@SpringBootTest
public class BranchTest {
	@Autowired
	private RepositoryBranchService branchService;

	@Test
	void testBranchDelete() {
		System.out.println(branchService.delete("dev", "test111"));
		
	}
	@Test
	void testBranchCreate() {
		System.out.println(branchService.create("devss", "test111"));
		
	}
}
