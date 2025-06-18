package com.sunsheen.mom.base.source.task;

import java.io.File;
import java.nio.file.Paths;
import java.util.Stack;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.sunsheen.jfids.das.spring.common.utils.FileUtil;

/**
 * 清理临时文件任务
 * @author wanfulin
 * @date 2024.7.29
 */
@Component
public class FileClearTask {

	public final static Stack<String> path = new Stack<>();

	@Scheduled(fixedRate = 24 * 60 * 60 * 1000)
	public void fileClear() {
		while (!path.isEmpty()) {
			String peek = path.peek();
			path.pop();
			cleanTmp(peek);
		}

	}

	private void cleanTmp(String rootPath) {
		File tmp = Paths.get(rootPath).toFile();
		FileUtil.del(tmp);
	}
}
