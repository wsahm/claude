package com.sunsheen.mom.version.gogs.pojo;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 创建git仓库返回值
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CreateRepoDto {

    private String id;

    private Owner owner;

    private String name;

    @JsonProperty("full_name")
    private String fullName;

    private String description;

    @JsonProperty("private")
    private boolean isPrivate;

    private boolean fork;

    private String parent;

    private boolean empty;

    private boolean mirror;

    private long size;

    @JsonProperty("html_url")
    private String htmlUrl;

    @JsonProperty("ssh_url")
    private String sshUrl;

    @JsonProperty("clone_url")
    private String cloneUrl;

    private String website;

    @JsonProperty("stars_count")
    private int starsCount;

    @JsonProperty("forks_count")
    private int forksCount;

    @JsonProperty("watchers_count")
    private int watchersCount;

    @JsonProperty("open_issues_count")
    private int openIssuesCount;

    @JsonProperty("default_branch")
    private String defaultBranch;

    @JsonProperty("created_at")
    private Date createdAt;

    @JsonProperty("updated_at")
    private Date updatedAt;

    private Permissions permissions;

    @Data
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Permissions {
        private boolean admin;

        private boolean push;

        private boolean pull;
    }

    @Data
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Owner {

        private String id;

        private String username;

        private String login;

        @JsonProperty("full_name")
        private String fullName;

        private String email;

        @JsonProperty("avatar_url")
        private String avatarUrl;
    }
}
