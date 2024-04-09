/**
 *
 */
package com.sunsheen.mom.base.source.strategy.download;

import java.io.File;

/**
 * @author zhengfan
 * @date 2024年4月8日
 */
public interface DownloadStrategy {
	File downLoad(String id, String fileName);

}
