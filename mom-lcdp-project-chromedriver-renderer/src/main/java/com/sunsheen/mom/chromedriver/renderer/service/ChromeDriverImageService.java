package com.sunsheen.mom.chromedriver.renderer.service;

import cn.hutool.core.util.StrUtil;
import io.github.bonigarcia.wdm.WebDriverManager;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.pool2.BasePooledObjectFactory;
import org.apache.commons.pool2.PooledObject;
import org.apache.commons.pool2.impl.DefaultPooledObject;
import org.apache.commons.pool2.impl.GenericObjectPool;
import org.apache.commons.pool2.impl.GenericObjectPoolConfig;
import org.openqa.selenium.*;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import java.time.Duration;
import java.util.Base64;

@Slf4j
@Service
public class ChromeDriverImageService {

    @Value("${chromed.image.default-width:900}")
    private int defaultWidth;

    @Value("${chrome.image.default-height:400}")
    private int defaultHeight;
    @Value("${chrome.image.default-element-id:container}")
    private String defaultElementId;
    @Value("${chrome.driver.version:}")
    private String driverVersion;

    private GenericObjectPool<WebDriver> driverPool;

    @PostConstruct
    public void init() {
        try {
            // 自动下载并配置 ChromeDriver
            WebDriverManager chromedriver = WebDriverManager.chromedriver();
            if (StrUtil.isNotBlank(driverVersion)) {
                chromedriver.browserVersion(driverVersion);
            }
            chromedriver.setup();
            // 配置连接池
            GenericObjectPoolConfig<WebDriver> config = new GenericObjectPoolConfig<>();
            config.setMaxTotal(5);           // 最大实例数
            config.setMaxIdle(3);            // 最大空闲数
            config.setMinIdle(1);            // 最小空闲数
            config.setMaxWait(Duration.ofSeconds(30));

            driverPool = new GenericObjectPool<>(new WebDriverFactory(), config);
        } catch (Exception e) {
            log.error("X6ImageService 初始化失败", e);
            throw new RuntimeException("初始化失败", e);
        }
    }

    private static class WebDriverFactory extends BasePooledObjectFactory<WebDriver> {
        @Override
        public WebDriver create() {
            ChromeOptions options = new ChromeOptions();
//            options.addArguments("--start-maximized"); // 调试页面
            options.addArguments("--headless=new");
            options.addArguments("--no-sandbox");
            options.addArguments("--disable-dev-shm-usage");
            options.addArguments("--disable-gpu");
            options.addArguments("--disable-extensions");
            options.addArguments("--window-size=1920,1080");
            options.addArguments("--hide-scrollbars");
            // 允许加载远程资源
            options.addArguments("--disable-web-security");
            options.addArguments("--allow-running-insecure-content");
            // 禁用一些可能影响渲染的功能
            options.addArguments("--disable-background-timer-throttling");
            options.addArguments("--disable-backgrounding-occluded-windows");
            options.addArguments("--disable-renderer-backgrounding");
            ChromeDriver driver = new ChromeDriver(options);
            try {
                Thread.sleep(200);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }

            return driver;
        }

        @Override
        public PooledObject<WebDriver> wrap(WebDriver driver) {
            return new DefaultPooledObject<>(driver);
        }

        @Override
        public void destroyObject(PooledObject<WebDriver> p) {
            p.getObject().quit();
        }

        @Override
        public boolean validateObject(PooledObject<WebDriver> p) {
            try {
                p.getObject().getTitle();
                return true;
            } catch (Exception e) {
                return false;
            }
        }
    }

    /**
     * 生成图片并返回 byte 数组
     */
    public byte[] generateImage(String url) {
        return generateImage(defaultWidth, defaultHeight, url);
    }
    public byte[] generateImage(String url, String elementId) {
        return generateImage(defaultWidth, defaultHeight, url, elementId);
    }
    public byte[] generateImage(int width, int height, String url) {
        return generateImage(width, height, url, defaultElementId);
    }

    public byte[] generateImage(int width, int height, String url, String elementId) {
        WebDriver driver = null;
        try {
            driver = driverPool.borrowObject();
            return doGenerate(driver, width, height, url, elementId);
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            if (driver != null) {
                driverPool.returnObject(driver);
            }
        }
    }
    public byte[] generateImageByClassName(int width, int height, String url, String className) {
        WebDriver driver = null;
        try {
            driver = driverPool.borrowObject();
            return doGenerateByClassName(driver, width, height, url, className);
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            if (driver != null) {
                driverPool.returnObject(driver);
            }
        }
    }

    public byte[] doGenerateByClassName(WebDriver driver, int width, int height, String url, String className) {
        return doGenerate(driver, width, height, url, By.className(className));
    }
    public byte[] doGenerate(WebDriver driver, int width, int height, String url, By by) {
        try {
            // 加载渲染页面
            driver.get(url);
            // 等待页面加载完成
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
            wait.until(ExpectedConditions.presenceOfElementLocated(by));
            // 调整窗口大小以匹配内容
            driver.manage().window().setSize(new Dimension(width + 100, height + 100));
            // 获取容器元素并截图
            WebElement container = driver.findElement(by);
            Thread.sleep(50);
            return container.getScreenshotAs(OutputType.BYTES);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("生成图片被中断", e);
        } catch (Exception e) {
            log.error("生成图片失败", e);
            throw new RuntimeException("生成图片失败: " + e.getMessage(), e);
        }
    }

    public byte[] doGenerate(WebDriver driver, int width, int height, String url, String elementId) {
        return doGenerate(driver, width, height, url, By.id(elementId));
    }
    private byte[] resizeImage(byte[] sourceBytes, int targetWidth, int targetHeight) throws IOException {
        ByteArrayInputStream bis = new ByteArrayInputStream(sourceBytes);
        BufferedImage originalImage = ImageIO.read(bis);

        int originalWidth = originalImage.getWidth();
        int originalHeight = originalImage.getHeight();

        // --- 核心修改：重新计算目标高度，保持宽高比 ---
        // 计算原图的宽高比
        double aspectRatio = (double) originalWidth / originalHeight;
        // 这里我们以传入的 targetWidth 为准，动态计算不拉伸的高度
        // 这样 700px 的宽度是固定的，高度会根据实际截图内容的比例自动调整
        int newWidth = targetWidth;
        int newHeight = (int) (targetWidth / aspectRatio);
        // ----------------------------------------
        // 创建新的缩放后的图片 (使用计算出的 newWidth, newHeight)
        BufferedImage resizedImage = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = resizedImage.createGraphics();

        // 设置高质量渲染提示
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 绘制背景（防止透明背景变黑，如果是PNG截图建议开启）
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, newWidth, newHeight);

        // 绘制图片
        g.drawImage(originalImage, 0, 0, newWidth, newHeight, null);
        g.dispose();

        // 输出为 byte[]
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        ImageIO.write(resizedImage, "png", bos);
        return bos.toByteArray();
    }

    /**
     * 生成图片并保存到文件
     */
    public String saveImage(String filePath, String url) {
        return saveImage(filePath, defaultWidth, defaultHeight, url);
    }

    public String saveImage(String filePath, int width, int height, String url) {
        try {
            byte[] imageBytes = generateImage(width, height, url);
            Path file = Path.of(filePath);
            Files.write(file, imageBytes);
            
            log.info("图片已保存: {}", file.toAbsolutePath());
            return file.toAbsolutePath().toString();
            
        } catch (IOException e) {
            throw new RuntimeException("保存图片失败", e);
        }
    }

    /**
     * 生成图片并返回 Base64
     */
    public String generateImageBase64(int width, int height, String url) {
        byte[] imageBytes = generateImage(width, height, url);
        return Base64.getEncoder().encodeToString(imageBytes);
    }

    @PreDestroy
    public void destroy() {
        if (driverPool != null) {
            driverPool.close();
        }
    }

}