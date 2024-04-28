/**
 *
 */
package com.sunsheen.mom.base.source.strategy.impl.obj;

import java.util.Collections;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sunsheen.mom.base.source.dao.CompMapper;
import com.sunsheen.mom.base.source.dao.tmp.TmpMapper;
import com.sunsheen.mom.base.source.pojo.entity.Conflict;
import com.sunsheen.mom.base.source.strategy.ComponentStrategy;

/**
 * @author zhengfan
 * @date 2024年4月11日
 */
@Service("device")
public class ObjDeviceStrategyImpl implements ComponentStrategy {


	@Autowired
	private CompMapper compMapper;

	@Autowired
	private TmpMapper tmpMapper;



	@Override
	public List<Conflict> analysisConflict(String relativePath, String info, String replace, String filePath)  throws Exception {
		
		return Collections.emptyList();
	}

	
}
