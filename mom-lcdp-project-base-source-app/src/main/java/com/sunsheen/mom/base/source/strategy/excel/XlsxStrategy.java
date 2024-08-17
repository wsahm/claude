package com.sunsheen.mom.base.source.strategy.excel;

import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.entity.ResourceType;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
import com.sunsheen.mom.base.source.service.ResourceTypeService;
import com.sunsheen.mom.base.source.strategy.ExcelStrategy;
import lombok.RequiredArgsConstructor;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service("Excel_XLSX")
@RequiredArgsConstructor
public class XlsxStrategy implements ExcelStrategy {

	private final ResourceRepository repository;

	private final ResourceTypeService resourceTypeService;

	@Transactional
	@Override
	public void analyze(MultipartFile file) {
		try {
			List<Resource> all = repository.findAll();
			Map<String, Resource> nameToResource = all.stream().collect(Collectors.toMap(Resource::getName, r -> r, (r1, r2) -> r1));
			XSSFWorkbook xssfWorkbook = new XSSFWorkbook(file.getInputStream());
			int sheetNum = xssfWorkbook.getNumberOfSheets();
			Map<String, ResourceType> typeMap = resourceTypeService.findAllToMap();
			for (int i = 0; i < sheetNum; ++i) {
				XSSFSheet sheet = xssfWorkbook.getSheetAt(i);
				int maxRowNum = sheet.getLastRowNum();
				for (int j = 1; j <= maxRowNum; ++j) {
					XSSFRow row = sheet.getRow(j);
					ResourceType resourceType = typeMap.get(row.getCell(1).toString());
					if (null != row.getCell(3) && null != resourceType) {
						String name = row.getCell(3).toString();
						Resource resource;
						if (nameToResource.containsKey(name)) {
							resource = nameToResource.get(name);
						} else {
							resource = new Resource();
							resource.setId(StrUtil.getPrimaryKey());
						}
						resource.setCode(null == row.getCell(0)? null : row.getCell(0).toString());
						resource.setBucket(null == row.getCell(1)? null : row.getCell(1).toString());
						resource.setTypeComponent(null == row.getCell(2)? null : row.getCell(2).toString());
						resource.setName(name);
						resource.setParameterAndReturn(null == row.getCell(4)? null : row.getCell(4).toString().replace('，', ','));
						resource.setIcon(null == row.getCell(5)? null : row.getCell(5).toString());
						resource.setDescription(null == row.getCell(6)? null : row.getCell(6).toString());
						resource.setResourceType(resourceType);
						resource.setCreator("developer");
						resource.setCreateTime(System.currentTimeMillis());
						resource.setUpdateTime(System.currentTimeMillis());
						resource.setEnabled("Y");
						repository.save(resource);
					}
				}
			}
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}
}
