package com.sunsheen.mom.base.source.service;

import com.sunsheen.jfids.das.spring.common.pojo.dto.iam.Account;
import com.sunsheen.mom.base.source.pojo.dto.MomResourceComponentExcelDTO;
import com.sunsheen.mom.base.source.pojo.dto.ResourceReviewLimitDto;
import com.sunsheen.mom.base.source.pojo.dto.ResourceUploadDto;
import com.sunsheen.mom.base.source.pojo.vo.DownloadVo;
import com.sunsheen.mom.common.pojo.Restful;

import java.io.IOException;
import java.util.List;

public interface ResourceReviewService {

	Restful find(ResourceReviewLimitDto resourceReviewLimitDto);

	Restful upload(ResourceUploadDto resourceUploadDto, Account user);

	Restful uploadNoApprove(ResourceUploadDto resourceUploadDto, Account user) throws IOException;
	
	Restful approve(String id, String state, Account user) throws IOException;

	Restful<DownloadVo> zipHpk(String id);

	Restful delete(String id);

	Restful<?> uploadExcel(ResourceUploadDto resourceUploadDto);
	
	Restful<?> updateComponentDescriptions(List<MomResourceComponentExcelDTO> excelDataList);

}