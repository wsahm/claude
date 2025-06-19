package com.sunsheen.mom.base.source.strategy.excel;

import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.base.source.pojo.entity.ComponentGroup;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.entity.ResourceType;
import com.sunsheen.mom.base.source.repository.ComponentGroupRepository;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
import com.sunsheen.mom.base.source.service.ResourceTypeService;
import com.sunsheen.mom.base.source.strategy.ExcelStrategy;
import lombok.RequiredArgsConstructor;
import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.CellType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service("Excel_XLS")
@RequiredArgsConstructor
public class XlsStrategy implements ExcelStrategy {

	private final ResourceRepository resourceRepository;

	private final ComponentGroupRepository componentGroupRepository;

	private final ResourceTypeService resourceTypeService;

	@Transactional
	@Override
	public void analyze(MultipartFile file) {
		try {
			List<Resource> all = resourceRepository.findAll();
			Map<String, Resource> nameToResource = all.stream().collect(Collectors.toMap(Resource::getName, r -> r, (r1, r2) -> r1));
			HSSFWorkbook hssfWorkbook = new HSSFWorkbook(file.getInputStream());
			int sheetNum = hssfWorkbook.getNumberOfSheets();
			Map<String, ResourceType> typeMap = resourceTypeService.findAllToMap();
			for (int i = 0; i < sheetNum; ++i) {
				HSSFSheet sheet = hssfWorkbook.getSheetAt(i);
				int maxRowNum = sheet.getLastRowNum();
				for (int j = 1; j <= maxRowNum; ++j) {
					HSSFRow row = sheet.getRow(j);
					for (int k = 0; k < row.getLastCellNum(); ++k) {if (null != row.getCell(k)) {row.getCell(k).setCellType(CellType.STRING);}}
					HSSFCell resourceTypeBucket = row.getCell(1);
					if (null == resourceTypeBucket) { continue;	}
					String bucket = resourceTypeBucket.toString();
					if ("ComponentGroup".equals(bucket)) {
						ComponentGroup componentGroup = new ComponentGroup();
						componentGroup.setId(null == row.getCell(9)? null : row.getCell(9).getStringCellValue());
						componentGroup.setName(null == row.getCell(3)? null : row.getCell(3).getStringCellValue());
						componentGroup.setPid(null == row.getCell(8)? null : row.getCell(8).getStringCellValue());
						componentGroup.setType(null == row.getCell(2)? null : row.getCell(2).getStringCellValue());
						componentGroupRepository.save(componentGroup);
						continue;
					}
					ResourceType resourceType = typeMap.get(bucket);
					if (null != row.getCell(3) && null != resourceType) {
						String name = row.getCell(3).getStringCellValue();
						Resource resource;
						if (nameToResource.containsKey(name)) {
							resource = nameToResource.get(name);
						} else {
							resource = new Resource();
							resource.setId(StrUtil.getPrimaryKey());
						}
						if (null != row.getCell(0)) {
							resource.setCode(row.getCell(0).getStringCellValue().replace("XXXX", getRandomCode()));
						}
						resource.setBucket(bucket);
//						resource.setTypeComponent(null == row.getCell(2)? null : row.getCell(2).getStringCellValue());
						resource.setName(name);
//						resource.setParameterAndReturn(null == row.getCell(4)? null : row.getCell(4).getStringCellValue().replace('，', ','));
						resource.setIcon(null == row.getCell(5)? null : row.getCell(5).getStringCellValue());
						resource.setDescription(null == row.getCell(6)? null : row.getCell(6).getStringCellValue());
//						resource.setWhenToUse(null == row.getCell(7)? null : row.getCell(7).getStringCellValue());
//						resource.setComponentParentId(null == row.getCell(8)? null : row.getCell(8).getStringCellValue());
						resource.setCreator("developer");
						resource.setCreateTime(System.currentTimeMillis());
						resource.setUpdateTime(System.currentTimeMillis());
						resource.setEnabled("Y");
						resource.setVersion("1.00");
						resourceRepository.save(resource);
					}
				}
			}
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}
}
