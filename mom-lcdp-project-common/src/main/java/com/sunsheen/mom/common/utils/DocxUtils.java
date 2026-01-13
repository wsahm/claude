package com.sunsheen.mom.common.utils;

import com.deepoove.poi.XWPFTemplate;
import com.deepoove.poi.config.Configure;
import com.deepoove.poi.config.ConfigureBuilder;
import com.deepoove.poi.data.PictureRenderData;
import com.deepoove.poi.data.PictureType;
import com.deepoove.poi.data.Pictures;
import com.deepoove.poi.plugin.table.LoopColumnTableRenderPolicy;
import com.deepoove.poi.plugin.table.LoopRowTableRenderPolicy;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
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

    public PictureRenderData getAutoFitWordImage(String imagePath) {
        try {
            // 1. 定义 Word 文档的正文有效宽度 (经验值：550px - 600px 适合标准A4)
            // 如果你的 Word 边距很窄，可以设为 650 甚至 700
            int wordContentWidth = 600;

            // 2. 读取原始图片获取尺寸
            File imgFile = new File(imagePath);
            if (!imgFile.exists()) {
                return null;
            }
            BufferedImage bufferedImage = ImageIO.read(new FileInputStream(imgFile));
            int originalWidth = bufferedImage.getWidth();
            int originalHeight = bufferedImage.getHeight();

            // 3. 计算等比缩放后的高度
            // 公式：新高度 = 原高度 * (目标宽度 / 原宽度)
            int newHeight = (int) ((double) originalHeight * wordContentWidth / originalWidth);

            // 4. 构建 poi-tl 图片对象，强制指定宽高
            return Pictures.ofLocal(imagePath)
                    .size(wordContentWidth, newHeight) // 这里设置关键尺寸
                    .create();

        } catch (Exception e) {
            e.printStackTrace();
            // 如果读不到图片，返回一个默认的或 null
            return null;
        }
    }

    // A4纸标准正文宽度 (去除边距后)，单位像素
    // 经验值：550-600px 适合大多数标准页边距的 Word 文档
    private static final int MAX_WIDTH_PX = 600;

    /**
     * 处理文件路径图片：自动适应 Word 宽度
     */
    public static PictureRenderData getAutoFitImage(String imagePath) {
        try {
            File file = new File(imagePath);
            if (!file.exists()) {
                return null;
            }
            // 读取图片尺寸
            BufferedImage bufferedImage = ImageIO.read(new FileInputStream(file));
            if (bufferedImage == null) return null;

            int[] size = calculateSize(bufferedImage);

            // 构建 poi-tl 图片对象
            return Pictures.ofLocal(imagePath)
                    .size(size[0], size[1])
                    .create();
        } catch (Exception e) {
            e.printStackTrace(); // 建议换成 logger.error
            return null;
        }
    }

    /**
     * 处理 byte[] 图片：自动适应 Word 宽度
     * (适用于 Selenium 截图直接返回 bytes 的场景，无需存盘)
     */
    public static PictureRenderData getAutoFitImage(byte[] imageBytes) {
        if (imageBytes == null || imageBytes.length == 0) {
            return null;
        }
        try {
            // 读取图片尺寸 (利用 ByteArrayInputStream 不会消耗原 byte 数组)
            InputStream is = new ByteArrayInputStream(imageBytes);
            BufferedImage bufferedImage = ImageIO.read(is);
            if (bufferedImage == null) return null;

            int[] size = calculateSize(bufferedImage);

            // 构建 poi-tl 图片对象
            // 默认添加 .png 后缀，poi-tl 即使是 jpg 也能处理，加上后缀是为了防止某些情况下的识别错误
            return Pictures.ofBytes(imageBytes, PictureType.PNG)
                    .size(size[0], size[1])
                    .create();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 核心算法：计算等比缩放后的宽高
     * @return int[]{width, height}
     */
    private static int[] calculateSize(BufferedImage image) {
        int originalWidth = image.getWidth();
        int originalHeight = image.getHeight();

        // 如果图片本身比 Word 宽度小，就保持原样，不要放大（放大变模糊）
        // 如果你希望小图也强行拉大，把这个 if 去掉即可
        if (originalWidth <= MAX_WIDTH_PX) {
            return new int[]{originalWidth, originalHeight};
        }

        // 计算新高度： newHeight = originalHeight * (MAX_WIDTH / originalWidth)
        int newHeight = (int) ((double) originalHeight * MAX_WIDTH_PX / originalWidth);

        return new int[]{MAX_WIDTH_PX, newHeight};
    }

}
