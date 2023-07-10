/**
 * 
 */
package com.sunsheen.mom.version;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.version.common.service.RepositoryCodeService;

/**
 * @author zhengfan
 * @Date 2023年5月30日
 * @Type CodeTest
 */
@SpringBootTest
public class CodeTest {
	@Autowired
	private RepositoryCodeService codeService; 
	
	
	@Test
	void testGogsPullByAccountAndPassword() {
		//codeService.pull("root", "root", "http://172.18.195.101:1030/root/test111");
	}
	
	@Test
	void testGogsPushByAccountAndPassword() {
		//codeService.push("root", "root", "http://172.18.195.101:1030/root/test111");
	}
	
	@Test
	void testGogsPull() {
		Restful restful = codeService.pull("test","test111");
		System.out.println(restful);
	}
}
