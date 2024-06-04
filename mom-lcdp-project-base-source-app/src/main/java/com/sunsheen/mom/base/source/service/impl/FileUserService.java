package com.sunsheen.mom.base.source.service.impl;

import com.sunsheen.mom.base.source.pojo.entity.FileUser;
import org.springframework.stereotype.Service;

@Service
public class FileUserService {
//    @Resource
//    private FileUserRepository fileUserRepository;
    /**
    * 
    * @author LQ
    * @Describe 拉取文件时记录下载人和文件的信息
    * @params [fileUser]
    * @return boolean || created at 2023/7/14 17:41
    *
    */
    public boolean addFileUser(FileUser fileUser){
        try {
//            fileUserRepository.save(fileUser);
            return true;
        }catch (Exception e){
            e.printStackTrace();
            return false;
        }
    }
 }
