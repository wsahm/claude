package com.sunsheen.mom.generate.utils;

import com.deepoove.poi.XWPFTemplate;
import com.deepoove.poi.config.Configure;
import com.deepoove.poi.config.ConfigureBuilder;
import com.deepoove.poi.plugin.table.LoopColumnTableRenderPolicy;
import com.deepoove.poi.plugin.table.LoopRowTableRenderPolicy;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

public class DocxUtils {
    //行循环
    private static final LoopRowTableRenderPolicy ROW_POLICY = new LoopRowTableRenderPolicy();
    //列循环
    private static final LoopColumnTableRenderPolicy COLUMN_POLICY = new LoopColumnTableRenderPolicy();

    /**
     * 生成docx
     *
     * @param templateFilePath 模板文件路径
     * @param destFilePath     生成的文件路径
     * @param data             数据
     * @throws IOException
     */
    public static void generate(String templateFilePath, String destFilePath, Map<String, Object> data) throws IOException {
        generate(new FileInputStream(templateFilePath), destFilePath, data);
    }

    public static void generate(InputStream input, String destFilePath, Map<String, Object> data) throws IOException {
        ConfigureBuilder builder = Configure.builder();
        loadPolicy(builder, data);
        Configure config = builder.useSpringEL().build();
        XWPFTemplate compile = XWPFTemplate.compile(input, config);
        compile.render(data);
        compile.writeToFile(destFilePath);
    }

    private static void loadPolicy(ConfigureBuilder builder, Object item) {
        if (item instanceof List && ((List<?>) item).isEmpty()) {
            return;
        }
        if (item instanceof List) {
            item = ((List<?>) item).getFirst();
        }
        ((Map<String, ?>) item).forEach((key, row) -> {
            if (key.startsWith("row_")) {
                builder.bind(key, ROW_POLICY);
            }
            if (key.startsWith("column_")) {
                builder.bind(key, COLUMN_POLICY);
            }
            if (row instanceof Map || row instanceof List) {
                loadPolicy(builder, row);
            }
        });
    }

}
