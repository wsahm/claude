package com.sunsheen.mom.${package-name}.service;

import com.sunsheen.mom.${package-name}.pojo.dto.LaunchProcessDto;
import com.sunsheen.mom.${package-name}.pojo.query.QueryTableData;
import com.sunsheen.mom.${package-name}.pojo.vo.TableDataVo;

public interface ProcessService {
    /**
     * 启动流程
     * @param dto
     */
    void launchProcess(LaunchProcessDto dto);

    /**
     * 获取流程下全部的实例
     * @param processId
     */
    Object getTaskByProcessId(String processId);

    /**
     * 通过流程实例id获取实例中的变量
     * @param taskId
     */
    Object getTaskVariableByTaskId(String taskId);

    /**
     * 保存数据
     * @param dto
     * @return
     */
    void saveData(LaunchProcessDto dto);

    /**
     * 获取数据表中的启动和未启动流程的数据
     * @param dataId
     * @return
     */
    TableDataVo getTreeData(String dataId);

    /**
     * 通过主表id获取主从表的全部数据
     * @param params
     * @return
     */
    Object getAllDataByDataId(QueryTableData params);

    /**
     * 更新数据
     * @param dto
     */
    void updateData(LaunchProcessDto.TableData dto);

    /**
     * 更新主表数据并发起流程
     * @param dto
     */
    void updateMasterDataAndLaunchProcess(LaunchProcessDto dto);
}
