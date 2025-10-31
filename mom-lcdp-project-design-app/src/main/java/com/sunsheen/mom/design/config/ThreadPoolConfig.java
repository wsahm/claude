package com.sunsheen.mom.design.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.concurrent.*;

@Configuration
public class ThreadPoolConfig {
    /**
     * 全局异步任务线程池
     */
    @Bean(name = "globalExecutorService")
    public ExecutorService globalExecutorService() {
        // 核心线程数
        int corePoolSize = 8;
        // 最大线程数
        int maximumPoolSize = 20;
        // 空闲线程存活时间
        long keepAliveTime = 60L;
        // 时间单位
        TimeUnit unit = TimeUnit.SECONDS;
        // 工作队列
        BlockingQueue<Runnable> workQueue = new LinkedBlockingQueue<>(1024);
        // 线程工厂
        ThreadFactory threadFactory = new ThreadFactory() {
            private int count = 1;

            @Override
            public Thread newThread(Runnable r) {
                Thread thread = new Thread(r);
                thread.setName("global-thread-pool-" + count++);
                // 设置为守护线程（可选，根据业务需求）
                thread.setDaemon(false);
                return thread;
            }
        };
        // 拒绝策略
        RejectedExecutionHandler handler = new ThreadPoolExecutor.CallerRunsPolicy();

        return new ThreadPoolExecutor(
                corePoolSize,
                maximumPoolSize,
                keepAliveTime,
                unit,
                workQueue,
                threadFactory,
                handler
        );
    }
}
