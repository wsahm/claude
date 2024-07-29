package com.sunsheen.mom.base.source.pojo.dto.download;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.File;
import java.io.Serial;

/**
 * @author wanfulin
 * @date 2024.7.29
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class FileTaskDto implements java.io.Serializable {

	@Serial
	private static final long serialVersionUID = 4329048184249747909L;

	private File file;

	private String path;

	private String filename;

}
