package com.sunsheen.mom.version.gogs.config;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.sunsheen.mom.version.gogs.properties.GogsProperties;
import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.lib.Repository;
import org.eclipse.jgit.lib.StoredConfig;
import org.eclipse.jgit.storage.file.FileRepositoryBuilder;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

import java.io.File;
import java.io.IOException;

@Configuration
@ComponentScan(basePackages = "com.sunsheen.mom.version.gogs.config")
@EnableConfigurationProperties({GogsProperties.class})
public class GogsConfig {

    private final GogsProperties gogs;

    public GogsConfig(GogsProperties gogsProperties) {
        this.gogs = gogsProperties;
    }

    /**
     * 都在服务器上，这个已过时，可以删除
     *
     * @return
     * @throws IllegalStateException
     * @throws GitAPIException
     * @throws IOException
     */
    @Deprecated
    @Bean
    public Git getGit() throws IllegalStateException, GitAPIException, IOException {
        String localPath = gogs.getLocal();
        if (CharSequenceUtil.isEmpty(localPath)) {
            return null;
        }
        File parentFile = FileUtil.mkdir(localPath);
        File gitDir = new File(localPath + File.separator + ".git");

        if (!gitDir.exists()) {
            Git.init().setDirectory(parentFile).call();
        }
        Repository repository = new FileRepositoryBuilder().setGitDir(gitDir).build();
        StoredConfig config = repository.getConfig();
        // 指定凭据助手为默认方式，不指定也可，因为是默认，明文存储在配置文件
        config.setString("credential", null, "helper", "store");
        config.setString("remote", "origin", "url", gogs.getRemote());
        // fetch时，从source拉取到destination
        config.setString("remote", "origin", "fetch", "+refs/heads/*:refs/remotes/origin/*");
        // 此行代码表示branch配置项下，本地master分支下有一个名为origin的远程仓库，
        // 若remote并未显式定义，则直接使用git bash时，git push（不加任何其他参数，就会读取配置文件内容）会报错
        // 在使用api操作git时，默认remote名为origin，除非使用setRemote修改remote值
        config.setString("branch", "master", "remote", "origin");
        config.setString("branch", "master", "merge", "refs/heads/master");
        config.save();
        return Git.open(gitDir);
    }
}
