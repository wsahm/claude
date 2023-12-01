//package com.sunsheen.mom.devops;
//
//import cn.hutool.core.io.FileUtil;
//import cn.hutool.core.util.CharsetUtil;
//import com.offbytwo.jenkins.JenkinsServer;
//import com.offbytwo.jenkins.helper.BuildConsoleStreamListener;
//import com.offbytwo.jenkins.model.*;
//import org.junit.jupiter.api.*;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//
//import java.io.File;
//import java.io.IOException;
//import java.net.URI;
//import java.net.URISyntaxException;
//import java.nio.file.Paths;
//import java.util.HashMap;
//import java.util.Map;
//
//public class JenkinsTest {
//
//    private JenkinsServer server;
//
//    public static final String ANSI_RED = "\u001B[31m";
//
//    private Logger logger = LoggerFactory.getLogger(JenkinsTest.class);
//
//    @BeforeEach
//    public void testBefore() throws URISyntaxException {
//        ch.qos.logback.classic.Logger rootLogger = (ch.qos.logback.classic.Logger) LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
//        rootLogger.setLevel(ch.qos.logback.classic.Level.WARN);
//        this.server = new JenkinsServer(new URI("http://ci.das.sunsheen.cn"), "hearken", "1108e9580f905440a0c723cbc2c68a6eb7");
//    }
//
//    // 测试获取所有的Job任务
//    @Test
//    public void testGetAllJobs() throws IOException {
//        Map<String, Job> jobs = server.getJobs();
//        for (Map.Entry<String, Job> job : jobs.entrySet()) {
//            logger.info("jobName is {}", job.getKey());
//        }
//    }
//
//    @Test
//    public void getJob() throws IOException {
////        String jobName = "aaaa";
//        String jobName = "WLXQJH";
//        System.out.println(server.isRunning());
//    }
//
//    @Test
//    public void getJobConsole() {
//        String jobName = "WLXQJH";
//        // 1.获取Job信息
//        try {
//            JobWithDetails job = server.getJob(jobName);
//            job.getLastBuild().details().streamConsoleOutput(new BuildConsoleStreamListener() {
//                @Override
//                public void onData(String newLogChunk) {
//                    System.out.println(ANSI_RED + newLogChunk + ANSI_RED);
//                }
//
//                @Override
//                public void finished() {
//                    System.out.println("finished");
//                }
//            }, 1, 10 * 6 * 10);
//        } catch (IOException e) {
//            e.printStackTrace();
//        } catch (InterruptedException e) {
//            e.printStackTrace();
//        }
//    }
//
//    // 获取Job的一些属性信息
//    @Test
//    public void testGetJob() throws IOException {
//        String jobXml = server.getJobXml("hearken-das-parent");
//        // 获取job的xml信息
//        logger.info("jenkins job xml is {}", jobXml);
//    }
//
//    /**
//     * 创建作业
//     *
//     * @throws IOException
//     */
//    @Test
//    public void testCreateJob() throws IOException {
//        // 这边要注意一下，需要设置crumbFlag为true，这样会添加一个crumb头
//        // 之前的大家的做法也都是去关闭csrf防护，但是如果为了安全，还是建议打开，只需要每次调用接口的时候添加下crumb头就可以了
//        File file = Paths.get("/Users/wu_tengda/Desktop/config1.xml").toFile();
//        String jobXml = FileUtil.readString(file, CharsetUtil.CHARSET_UTF_8);
//        server.createJob("test_demo", jobXml, true);
//    }
//
//    // 删除任务
//    @Test
//    public void testDeleteJob() throws IOException {
//        server.deleteJob("test_demo", true);
//    }
//
//    // 修改任务
//    @Test
//    public void testUpdateJob() throws IOException {
//        // 这边测试用  原地更新
//        File file = Paths.get("/Users/wu_tengda/Desktop/config1.xml").toFile();
//        String jobXml = FileUtil.readString(file, CharsetUtil.CHARSET_UTF_8);
//        server.updateJob("test_demo", jobXml, true);
//    }
//
//    //终止任务
//    @Test
//    public void testAbortedJob() throws IOException, InterruptedException {
//        // 这边测试终止 我在shell的构建里面添加了延时
//        Map<String, String> param = new HashMap<>();
//        param.put("name", "yuan");
//        Long buildNumber = buildJob("test_name", param);
//        JobWithDetails job = server.getJob("test_name");
//        Build build = job.getBuildByNumber(buildNumber.intValue());
//        // 停止任务  这边停止任务没有返回值 但是可以获取到当前任务的构建状态
//        build.Stop(true);
//        BuildResult result = build.details().getResult();
//        logger.info("stop job, job status is {}", result.toString());
//    }
//
//    /**
//     * 构建任务并且返回当前构建的buildNumber
//     * * @param jobName 任务名称
//     *
//     * @param parameters 构建参数
//     * @return 当前任务的buildNumber
//     * @throws IOException
//     */
//    public Long buildJob(String jobName, Map<String, String> parameters) throws IOException, InterruptedException {
//        // 1.获取Job信息
//        JobWithDetails job = server.getJob(jobName);
//        // 2.使用构建参数执行本次构建
//        QueueReference queueReference = job.build(parameters, true);
//        QueueItem queueItem = server.getQueueItem(queueReference);
//        // 3.获取构建的buildNumber
//        Executable executable = queueItem.getExecutable();
//        // 这边需要进行一下轮训
//        while (executable == null) {
//            executable = server.getQueueItem(queueReference).getExecutable();
//            Thread.sleep(10000);
//            logger.info("time waiting");
//        }
//        Long number = executable.getNumber();
//        logger.info("this time build number is {}", number);
//        return number;
//    }
//
//    @Test
//    public void buildJob() throws IOException, InterruptedException {
//        Map<String, String> param = new HashMap<>();
//        param.put("PROJECT_NAME", "test999");
//        Long buildNumber = buildJob("test999", param);
//    }
//
//
//    // 获取构建的一些信息
//    @Test
//    public void testGetBuildingInformation() throws IOException {
//        JobWithDetails job = server.getJob("jenkins1234");
//        // 获取最后一次构建的输出
//        Build lastBuild = job.getLastBuild();
//        BuildWithDetails details = lastBuild.details();
//        // 控制台日志
//        String consoleOutputText = details.getConsoleOutputText();
//        logger.info("this time consoleOutputText is {}", consoleOutputText);
//        // 构建结果
//        BuildResult result = details.getResult();
//        logger.info("this time build rest is {}", result.toString());
//        // 本次构建的参数
//        Map<String, String> parameters = details.getParameters();
//        logger.info("this time build parameters is {}", parameters);
//    }
//
//    @AfterEach
//    public void testAfter() {
//        if (server != null) {
//            server.close();
//        }
//    }
//}
