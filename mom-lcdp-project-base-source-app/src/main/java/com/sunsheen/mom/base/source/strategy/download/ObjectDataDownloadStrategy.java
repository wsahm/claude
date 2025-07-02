package com.sunsheen.mom.base.source.strategy.download;

import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.vo.DownloadVo;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
import com.sunsheen.mom.base.source.strategy.DownloadStrategy;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.Optional;

/**
 * @author wanfulin
 * @date 2024.7.30
 */
@Service("download" + BaseSourceConstants.DATA_BUCKET)
@RequiredArgsConstructor
public class ObjectDataDownloadStrategy implements DownloadStrategy {

	private final ResourceRepository resourceRepository;

	public final StorageStrategy storageStrategy;

	@Override
	public DownloadVo download(String id) {
		Optional<Resource> optional = resourceRepository.findById(id);
		if (optional.isEmpty()) {
			return null;
		}
		Resource objectData = optional.get();
		File file = storageStrategy.getFile(objectData.getBucket(), objectData.getCode(), objectData.getVersion(), objectData.getFileName());
		copyFile(file, file, objectData);
		return new DownloadVo(file.getName(), file);
	}
}
