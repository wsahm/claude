package com.sunsheen.mom.task.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunsheen.jfids.das.spring.iam.client.model.Account;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.task.constants.Constants;
import com.sunsheen.mom.task.dao.ProjectMapper;
import com.sunsheen.mom.task.fegin.DasIamApi;
import com.sunsheen.mom.task.pojo.dto.PortalProject;
import com.sunsheen.mom.task.pojo.entity.ProjectInfo;
import com.sunsheen.mom.task.pojo.vo.TaskVO;
import com.sunsheen.mom.task.service.ProjectService;
import com.sunsheen.mom.task.service.TaskService;
import com.sunsheen.mom.task.utils.Result;
import com.sunsheen.mom.task.utils.TreeUtils;
import jakarta.annotation.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class ProjectServiceImpl implements ProjectService {
    private final ProjectMapper projectMapper;

    private final TaskService taskService;

    private final DasIamApi iamApi;
    @Resource
    private DasIamApi dasIamApi;

    public ProjectServiceImpl(ProjectMapper projectMapper, DasIamApi iamApi, TaskService taskService) {
        this.projectMapper = projectMapper;
        this.iamApi = iamApi;
        this.taskService = taskService;
    }

    @Override
    public Result getProjectByCondition(Map<String, Object> param) {
        Result result = new Result(500, "查询失败", null);
        if (param.containsKey("pageNum") && param.containsKey("pageSize") && param.get("pageNum") != null && param.get("pageSize") != null) {
            int offset = ((int) param.get("pageNum") - 1) * (int) param.get("pageSize");
            param.put("offset", offset);
        }
        List<ProjectInfo> projectList = projectMapper.getProjectByCondition(param);
        Integer count = projectMapper.getProjectCountByCondition(param);
        Map<String, Object> resultMap = Map.of("projectList", projectList, "count", count);
        result.setCode(200);
        result.setMsg("查询成功");
        result.setData(resultMap);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result insertProject(ProjectInfo projectInfo) {
        Result result = new Result(500, "新增失败", null);
        String projectId = IdUtil.getSnowflakeNextIdStr();
        projectInfo.setProjectId(projectId);
        projectInfo.setProjectState(0);
        projectInfo.setProjectProgress(0.00);
        projectInfo.setIsArchived(0);
        projectInfo.setCreateTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        projectInfo.setCreateName(getUserInfo(projectInfo.getCreateAccount()).getName());
        if (projectMapper.insertProject(projectInfo) > 0) {
            result.setCode(200);
            result.setMsg("新增成功");
        }
        return result;
    }

    public Account getUserInfo(String userAccount) {
        ResponseEntity<String> responseEntity = dasIamApi.getUser(userAccount, "");
        if (responseEntity.getStatusCode().value() != HttpStatus.OK.value()) {
            throw new RuntimeException("获取用户信息失败");
        }
        String body = responseEntity.getBody();
        JSONObject jsonObject = JSONObject.parseObject(body);
        JSONObject dataObject = jsonObject.getJSONObject("data");
        return JSONObject.toJavaObject(dataObject, Account.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result updateProject(ProjectInfo projectInfo) {
        Result result = new Result(500, "更新失败", null);
        String projectId = projectInfo.getProjectId();
        Integer isArchived = projectMapper.getProjectByCondition(Map.of("projectId", projectId)).get(0).getIsArchived();
        if (isArchived == 1) {
            result.setCode(200);
            result.setMsg("不能修改已归档项目");
            return result;
        }
        if (projectMapper.updateProject(projectInfo) > 0) {
            result.setCode(200);
            result.setMsg("更新成功");
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result archiveProject(String projectId) {
        Result result = new Result(500, "归档失败", null);
        Integer isArchived = projectMapper.getProjectByCondition(Map.of("projectId", projectId)).get(0).getIsArchived();
        if (isArchived == 1) {
            result.setCode(200);
            result.setMsg("不能删除已归档项目");
            return result;
        }
        if (projectMapper.archiveProject(projectId) > 0) {
            result.setCode(200);
            result.setMsg("归档成功");
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result deleteProjectById(String projectId) {
        Result result = new Result(500, "删除失败", null);
        if (projectMapper.deleteProjectById(projectId) > 0) {
            result.setCode(200);
            result.setMsg("删除成功");
        }
        return result;
    }

    @Override
    public Restful all(String mode) {
        List<PortalProject> list = projectMapper.selectList(null);
        if (!"tree".equals(mode)) {
            return Restful.<List<PortalProject>>builder().data(list).build();
        }
        List<PortalProject> result = TreeUtils.buildTree(list);

        return Restful.builder().data(result).build();
    }

    @Override
    public Restful<List<PortalProject>> search(String account, Integer pageNum, Integer pageSize) {
        QueryWrapper<PortalProject> wrapper = new QueryWrapper<>();
        if (pageNum != null && pageSize != null) {
            // TODO 未来IAM类型下应该增加子类型，再获取子类型下的角色或权限信息，完成过滤
            // long count = projectMapper.selectCount(wrapper);
            pageNum = Math.max(1, pageNum.intValue());
            IPage<PortalProject> page = new Page<>(pageNum, pageSize);
            page = projectMapper.selectPage(page, null);
            List<PortalProject> list = page.getRecords();
            return Restful.<List<PortalProject>>builder().count((int) page.getTotal()).data(list).build();
        }
        List<PortalProject> list = projectMapper.selectList(null);
        return Restful.<List<PortalProject>>builder().data(list).build();
    }

    @Override
    public Restful add(PortalProject project) {
        PortalProject oldProject = getPortalProjectByCode(project.getCode());
        if (oldProject != null && CharSequenceUtil.isNotEmpty(oldProject.getId())) {
            return Restful.<Boolean>builder().code(Restful.CODE_ERROR).data(false).msg("项目已存在").build();
        }
        project.setId(IdUtil.fastSimpleUUID());
        int count = projectMapper.insert(project);
        boolean isSuccess = count > 0;
        // 创建任务
        addTask(project);
        return Restful.<Boolean>builder().data(isSuccess ? true : false).msg(isSuccess ? "项目创建成功" : "项目创建失败").build();
    }

    @Override
    public Restful update(PortalProject project) {
        String code = project.getCode();
        PortalProject oldProject = getPortalProjectByCode(code);
        if (oldProject == null || CharSequenceUtil.isEmpty(oldProject.getId())) {
            return Restful.<Boolean>builder().data(false).msg("项目不存在").build();
        }
        project.setId(oldProject.getId());
        QueryWrapper<PortalProject> wrapper = new QueryWrapper<>();
        wrapper.eq("code", code);
        int count = projectMapper.update(project, wrapper);
        boolean isSuccess = count > 0;
        return Restful.<Boolean>builder().data(isSuccess ? true : false).msg(isSuccess ? "项目修改成功" : "项目修改失败").build();

    }

    @Override
    public Restful del(String code, Boolean recurse) {
        Restful<PortalProject> projectRestful = getDataByCode(code);
        if (Restful.CODE_ERROR == projectRestful.getCode()) {
            projectRestful.setMsg("项目不存在，删除失败");
            return projectRestful;
        }
        QueryWrapper<PortalProject> wrapper = new QueryWrapper<>();
        wrapper.eq("code", code);
        int count = projectMapper.delete(wrapper);
        boolean isSuccess = count > 0;
        if (!isSuccess) {
            return Restful.<Boolean>builder().data(false).msg("项目删除失败").build();
        }
        if (recurse != null && recurse.booleanValue()) {
            return deleteRecurse(code);
        }
        return deleteSelf(code, projectRestful.getData().getBelong());
    }

    @Override
    public Restful<Boolean> exist(String code) {
        if (CharSequenceUtil.isEmpty(code)) {
            return Restful.<Boolean>builder().code(Restful.CODE_ERROR).msg("参数不能为空").build();
        }
        PortalProject project = getPortalProjectByCode(code);
        if (project == null || CharSequenceUtil.isEmpty(project.getId())) {
            return Restful.<Boolean>builder().data(false).msg("项目不存在").build();
        }
        return Restful.<Boolean>builder().data(true).msg("项目已存在").build();
    }

    @Override
    public Restful getDataByCode(String code) {
        PortalProject project = getPortalProjectByCode(code);
        if (project == null || CharSequenceUtil.isEmpty(project.getId())) {
            return Restful.<PortalProject>builder().data(null).code(Restful.CODE_ERROR).msg("项目不存在").build();
        }
        return Restful.<PortalProject>builder().data(project).msg("项目存在").build();
    }

    @Override
    public Restful<List<PortalProject>> children(String code) {
        List<PortalProject> children = getChildrenListByCode(code);
        if (CollUtil.isEmpty(children)) {
            return Restful.<List<PortalProject>>builder().code(Restful.CODE_ERROR).data(children).msg("不存在子项目").build();
        }
        return Restful.<List<PortalProject>>builder().data(children).build();
    }

    @Override
    public Restful getChildrenCodeList(String code) {
        if ("root".equals(code)) {
            return getAllChildrenCode();
        }
        List<Object> result = new ArrayList<>();
        getChildrenCode(code, result);
        result.add(code);
        return Restful.builder().data(result).build();
    }

    /**
     * @return
     */
    private Restful getAllChildrenCode() {
        QueryWrapper<PortalProject> wrapper = new QueryWrapper<>();
        wrapper.select("code");
        List<Object> result = projectMapper.selectObjs(wrapper);
        return Restful.builder().data(result).build();
    }

    private void getChildrenCode(String code, List<Object> result) {
        QueryWrapper<PortalProject> wrapper = new QueryWrapper<>();
        wrapper.eq("belong", code);
        wrapper.select("code");
        List<Object> children = projectMapper.selectObjs(wrapper);
        result.addAll(children);
        for (Object child : children) {
            getChildrenCode(child.toString(), result);
        }
    }

    private PortalProject getPortalProjectByCode(String code) {
        QueryWrapper<PortalProject> wrapper = new QueryWrapper<>();
        wrapper.eq("code", code);
        PortalProject portalProject = projectMapper.selectOne(wrapper);
        return portalProject;
    }

    private List<PortalProject> getChildrenListByCode(String code) {
        QueryWrapper<PortalProject> wrapper = new QueryWrapper<>();
        wrapper.eq("belong", code);
        List<PortalProject> children = projectMapper.selectList(wrapper);
        return children;
    }

    /**
     * @param code
     * @return
     */
    private Restful deleteSelf(String code, String belong) {
        Restful<List<PortalProject>> restful = children(code);
        if (Restful.CODE_ERROR == restful.getCode()) {
            return Restful.<Boolean>builder().data(true).msg("项目删除成功").build();
        }
        List<PortalProject> children = restful.getData();
        // 将其子项目直接连接其父级
        for (PortalProject child : children) {
            child.setBelong(belong);
            update(child);
        }
        return Restful.<Boolean>builder().data(true).msg("项目删除成功").build();
    }

    private Restful<Boolean> deleteRecurse(String code) {
        Restful<List<PortalProject>> restful = children(code);
        if (Restful.CODE_ERROR == restful.getCode()) {
            return Restful.<Boolean>builder().data(true).msg("项目删除成功").build();
        }
        List<PortalProject> children = restful.getData();

        delete(children);
        return Restful.<Boolean>builder().data(true).msg("项目删除成功").build();

    }

    private void delete(List<PortalProject> children) {
        if (CollUtil.isEmpty(children)) {
            return;
        }
        for (PortalProject child : children) {
            projectMapper.deleteById(child);
            delete(getChildrenListByCode(child.getCode()));
        }
    }

    /**
     * @param project
     */
    private void addTask(PortalProject project) {
        TaskVO taskVo = new TaskVO();
        taskVo.setDescription("完成故事地图任务");
        taskVo.setId(IdUtil.fastSimpleUUID());
        taskVo.setProjectName(project.getCode());
        taskVo.setTitle(project.getName() + "故事地图分析");
        taskVo.setTypeId(Constants.TASK_TYPE_STORY_MAP);
        taskService.saveOrUpdateWithValidation(CollUtil.toList(taskVo));
    }

}
