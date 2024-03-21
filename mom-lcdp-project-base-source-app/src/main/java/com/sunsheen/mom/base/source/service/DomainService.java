package com.sunsheen.mom.base.source.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.tree.Tree;
import cn.hutool.core.lang.tree.TreeNodeConfig;
import cn.hutool.core.lang.tree.TreeUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.sunsheen.mom.base.source.config.MinIoClientConfig;
import com.sunsheen.mom.base.source.dao.DomainMapper;
import com.sunsheen.mom.base.source.dao.ObjectLibMapper;
import com.sunsheen.mom.base.source.dao.SceneMapper;
import com.sunsheen.mom.base.source.pojo.DomnType;
import com.sunsheen.mom.base.source.pojo.entity.Domain;
import com.sunsheen.mom.base.source.pojo.entity.User;
import com.sunsheen.mom.base.source.pojo.enums.BucketLibType;
import com.sunsheen.mom.base.source.pojo.enums.FileEndEnum;
import com.sunsheen.mom.base.source.pojo.enums.FileSuffixEnum;
import com.sunsheen.mom.base.source.utils.MinIOUtils;
import com.sunsheen.mom.base.source.utils.Result;
import com.sunsheen.mom.base.source.utils.TokenUtil;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.DefaultTransactionDefinition;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.*;

@Service
public class DomainService {
    @Resource
    private ObjectLibMapper objectLibMapper;
    @Resource
    private DomainMapper domainMapper;
    @Resource
    private SceneMapper sceneMapper;
    @Resource
    private MinIoClientConfig clientConfig;
    //数据源事务管理器
    @Resource
    private DataSourceTransactionManager transactionManager;
    //默认事务定义
    private DefaultTransactionDefinition transactionDefinition;
    //事务的状态设置
    private TransactionStatus transactionStatus;

    private MinIOUtils minIOUtils;

    public void initMinioFile() throws Exception {
        minIOUtils = new MinIOUtils(clientConfig.getEndpoint(), clientConfig.getAccessKey(), clientConfig.getSecretKey());
        List<Domain> domains = domainMapper.getDomainDatas();
        for (Domain domain : domains) {
            //将domain的信息转化为字节输入流上传到minio中（同步手动维护的数据库信息）
//            minIOUtils.createDir(BucketLibType.DOMAIN_BUCKET.toString(),domain.getDomnCode());
            for (FileEndEnum endEnum : FileEndEnum.values()) {
                if (endEnum.toString().equals(FileEndEnum.INFO.toString())) {
                    minIOUtils.uploadFile(BucketLibType.DOMAIN_BUCKET.toString(), domain.getDomnCode() + "/" + domain.getDomnCode() + FileSuffixEnum.DOMAIN + endEnum.toString(), new ByteArrayInputStream(JSONUtil.parse(domain).toString().getBytes()));
                } else {
                    minIOUtils.uploadFile(BucketLibType.DOMAIN_BUCKET.toString(), domain.getDomnCode() + "/" + domain.getDomnCode() + FileSuffixEnum.DOMAIN + endEnum.toString(), new ByteArrayInputStream("{}".getBytes()));
                }
            }
        }
    }

    /**
     * @return result || created at 2023/8/28 18:28
     * @author WZY
     * @describe 查业务域树
     * @params
     */
    public Result selectDomainTree() {
        Result result = new Result(500, "查询失败", null);
        List<String> domnCplxList = domainMapper.selectDomnCplx();
        List<Map<String, Object>> domnTreeList = new ArrayList<>();
        for (String domnCplx : domnCplxList) {
            List<String> domnStypList = domainMapper.selectDomnStyp(domnCplx);
            Map<String, Object> domnTreeMap = new HashMap<>();
            domnTreeMap.put("domnCplx", domnCplx);
            domnTreeMap.put("domnStypList", domnStypList);
            domnTreeList.add(domnTreeMap);
        }
        result.setCode(200);
        result.setMsg("查询成功");
        result.setData(domnTreeList);
        return result;
    }

    /**
     * @return result || created at 2023/8/28 18:29
     * @author WZY
     * @describe 根据业务域分类查询
     * @params domnStyp
     */
    public Result selectDomainByDomnStyp(String domnStyp,String condition) {
        Result result = new Result(500, "查询失败", null);
        String id = domainMapper.getMaxVersionDomnNodeIdByStyp(domnStyp,condition);
        String[] ids = id != null ? id.split(",") : null;
        // 基于所有的节点ID查询整条树的路径
        List<Domain> domainList = new ArrayList<>();
        if (ids != null) {
            for (String nodeId : ids) {
                domainList.addAll(domainMapper.selectDomnTree(nodeId));
                // 去除重复的节点
                domainList = new ArrayList<>(new LinkedHashSet<>(domainList));
            }
        }
        // config可以配置属性字段名和排序等等
        TreeNodeConfig config = new TreeNodeConfig();
        config.setIdKey("domn_id");
        config.setParentIdKey("par_domn_id");
        config.setWeightKey("domn_name");
        config.setNameKey("domn_name");
        List<Tree<Object>> treeNodes = TreeUtil.build(domainList, null, config, (object, tree) -> {
            tree.setId(object.getDomnId());// 必填属性
            tree.setParentId(object.getParDomnId());// 必填属性
            tree.setName(object.getDomnName());
            // 扩展属性 ...
            tree.putAll(BeanUtil.beanToMap(object));
        });
//        if (treeNodes != null && !treeNodes.isEmpty()) {
        result.setCode(200);
        result.setMsg("查询成功");
        result.setData(treeNodes);
//        }
        return result;
    }

    /**
     * @return result || created at 2023/8/29 9:24
     * @author WZY
     * @describe 根据名称搜索业务域
     * @params paramMap
     */
    public Result selectDomainByDomnName(Map<String, Object> paramMap) {
        Result result = new Result(500, "查询失败", null);
        User user = TokenUtil.getTokenUser();
        if (user == null) {
            result.setMsg("用户为空，请检查Token");
            return result;
        }
        String id = domainMapper.getMaxVersionDomnNodeIdByName(paramMap);
        String[] ids = id != null ? id.split(",") : null;
        // 基于所有的节点ID查询整条树的路径
        List<Domain> domainList = new ArrayList<>();
        if (ids != null) {
            for (String nodeId : ids) {
                domainList.addAll(domainMapper.selectDomnTree(nodeId));
                // 去除重复的节点
                domainList = new ArrayList<>(new LinkedHashSet<>(domainList));
            }
        }
        // config可以配置属性字段名和排序等等
        TreeNodeConfig config = new TreeNodeConfig();
        config.setIdKey("domn_id");
        config.setParentIdKey("par_domn_id");
        config.setWeightKey("domn_name");
        config.setNameKey("domn_name");
        List<Tree<Object>> treeNodes = TreeUtil.build(domainList, null, config, (object, tree) -> {
            tree.setId(object.getDomnId());// 必填属性
            tree.setParentId(object.getParDomnId());// 必填属性
            tree.setName(object.getDomnName());
            // 扩展属性 ...
            tree.putAll(BeanUtil.beanToMap(object));
        });
        if (treeNodes != null && !treeNodes.isEmpty()) {
            result.setCode(200);
            result.setMsg("查询成功");
            result.setData(treeNodes);
        }
        return result;
    }

    /**
     * @return com.sunsheen.cn.mombr.common.util.Result || created at 2023/9/27 14:31
     * @author LQ
     * @Describe 新增业务域
     * @params [domain, request]
     */
    public Result addDoman(Domain domain, HttpServletRequest request) {
        transactionDefinition = new DefaultTransactionDefinition();
        //创建新的事务
        transactionDefinition.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        transactionStatus = transactionManager.getTransaction(transactionDefinition);
        Result result = new Result(500, "新增失败", null);
        User user = TokenUtil.getTokenUser();
        if (user == null) {
            result.setErr("用户为空，请检查Token");
            return result;
        }
        if (StrUtil.isEmpty(domain.getDomnCode())) {
            result.setErr("参数需要包含域编码不能为空");
            return result;
        }
        if (StrUtil.isEmpty(domain.getDomnName())) {
            result.setErr("参数需要包含域名不能为空");
            return result;
        }
        if (StrUtil.isEmpty(domain.getDomnCplx())) {
            result.setErr("参数需要包含域第一级分类名称不能为空");
            return result;
        }
        if (StrUtil.isEmpty(domain.getDomnTypeCode())) {
            result.setErr("参数需要包含域分类编码不能为空");
            return result;
        }
        if (StrUtil.isEmpty(domain.getDomnStyp())) {
            result.setErr("参数需要包含域所属分类名称不能为空");
            return result;
        }
        
        String ipAddress = request.getRemoteAddr();
        domain.setDomnId(UUID.randomUUID().toString().replaceAll("-", ""));
        domain.setCreatedBy(user.getUserid());
        domain.setCreationIp(ipAddress);
        domain.setDomnStorPath(domain.getDomnCode() + "/" + domain.getDomnCode() + FileSuffixEnum.DOMAIN + FileEndEnum.INFO);
        domain.setLastEditIp(ipAddress);
        domain.setLastEditBy(user.getUserid());
        if (domainMapper.addDomain(domain) > 0) {
            try {
                InputStream is = new ByteArrayInputStream(JSONUtil.parse(domain).toString().getBytes());
                minIOUtils = new MinIOUtils(clientConfig.getEndpoint(), clientConfig.getAccessKey(), clientConfig.getSecretKey());
                minIOUtils.createBucket(BucketLibType.DOMAIN_BUCKET.toString());
                minIOUtils.uploadFile(BucketLibType.DOMAIN_BUCKET.toString(), domain.getDomnStorPath(), is);
                transactionManager.commit(transactionStatus);
                result.setOk(true);
            } catch (Exception e) {
                e.printStackTrace();
                transactionManager.rollback(transactionStatus);
                result.setErr(e.getMessage());
            } finally {
                return result;
            }

        }
        return result;
    }

    /**
     * @return result || created at 2023/8/28 18:29
     * @author WZY
     * @describe 更新业务域名称
     * @params paramMap, request
     */
    public Result updateDomain(Domain domain, HttpServletRequest request) {
        transactionDefinition = new DefaultTransactionDefinition();
        //创建新的事务
        transactionDefinition.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        transactionStatus = transactionManager.getTransaction(transactionDefinition);
        Result result = new Result(500, "修改失败", null);
        User user = TokenUtil.getTokenUser();
        if (user == null) {
            result.setErr("用户为空，请检查Token");
            return result;
        }
        if (StrUtil.isEmpty(domain.getDomnCode())) {
            result.setErr("参数需要的业务域编码缺失,请检查");
            return result;
        }
        if (StrUtil.isEmpty(domain.getDomnName()) && StrUtil.isEmpty(domain.getDomnDesc())) {
            result.setErr("参数需要的变更的信息（名称/描述）缺失,请检查");
            return result;
        }
        String ipAddress = request.getRemoteAddr();
        domain.setLastEditIp(ipAddress);
        domain.setLastEditBy(user.getUserid());
        if (domainMapper.editDomain(domain) > 0) {
            try {
                //获取到编辑后的最新版本的信息
                Domain domain1 = domainMapper.getMaxVersionDomainByCode(domain.getDomnCode());
                minIOUtils = new MinIOUtils(clientConfig.getEndpoint(), clientConfig.getAccessKey(), clientConfig.getSecretKey());
                minIOUtils.uploadFile(BucketLibType.DOMAIN_BUCKET.toString(), domain1.getDomnStorPath(), new ByteArrayInputStream(JSONUtil.parse(domain1).toString().getBytes()));
                transactionManager.commit(transactionStatus);
                result.setOk(true);
            } catch (Exception e) {
                e.printStackTrace();
                transactionManager.rollback(transactionStatus);
                result.setErr(e.getMessage());
            }

        }
        return result;
    }

    /**
     * @return result || created at 2023/8/29 9:43
     * @author WZY
     * @describe 删除业务域
     * @params paramJson
     */
    public Result deleteDomain(Domain domain) {
        transactionDefinition = new DefaultTransactionDefinition();
        //创建新的事务
        transactionDefinition.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        transactionStatus = transactionManager.getTransaction(transactionDefinition);
        Result result = new Result(500, "删除失败", null);
        User user = TokenUtil.getTokenUser();
        if (user == null) {
            result.setErr("用户为空，请检查Token");
            return result;
        }
        //判断待删除的域中是否含有子域，有则不允许删除
        if (domainMapper.getSubDomainByDomain(domain.getDomnId()).size() > 0) {
            result.setErr("待删除的域中存在有子域的情况，请删除其子域后再操作");
            return result;
        }
        //判断待删除的域中是否含有场景，有则不运行删除
        if (sceneMapper.getSceneListByDomain(domain.getDomnId()).size() > 0) {
            result.setErr("待删除的域中存在有场景的情况，请删除其关联的场景后再操作");
            return result;
        }
        //将以逗号隔开的字符串转换为list集合
        List<String> idList = Arrays.asList(domain.getDomnId().split(","));
        if (idList == null) {
            result.setErr("id不能为空");
            return result;
        }
        // 删除minio中的文件
        List<String> storePathList = domainMapper.selectDomainPathById(idList);
        if (storePathList == null) {
            result.setErr("文件路径为空");
            return result;
        }
        //数据删除成功
        if (domainMapper.deleteDomain(idList) > 0) {
            //删除下载的资源信息
            objectLibMapper.deleteDownCnt(idList);
            minIOUtils = new MinIOUtils(clientConfig.getEndpoint(), clientConfig.getAccessKey(), clientConfig.getSecretKey());
            try {
                minIOUtils.removeFiles(BucketLibType.DOMAIN_BUCKET.toString(), storePathList);
                transactionManager.commit(transactionStatus);
                result.setOk(true);
            } catch (Exception e) {
                e.printStackTrace();
                transactionManager.rollback(transactionStatus);
                result.setErr(e.getMessage());
            }
        }
        return result;
    }

    /**
     * @return java.util.List<java.util.Map> || created at 2023/8/30 10:32
     * @author LQ
     * @Describe 获取行业类型的下拉列表
     * @params [pcode]
     */
    public List<Map> getDomnTypeCombServ(String pcode) throws Exception {
        try {
            return domainMapper.getDomnTypeComb(pcode);
        } catch (Exception e) {
            throw new Exception("查询异常，请联系管理员");
        }
    }

    /**
     * @return java.util.List<java.util.Map> || created at 2023/8/30 10:32
     * @author LQ
     * @Describe 获取域分类树
     * @params [pcode]
     */
    public List<Tree<Object>> getDomnTypeTree() throws Exception {
        List<Tree<Object>> trees = null;
        try {
            TreeNodeConfig treeNodeConfig = new TreeNodeConfig();
            treeNodeConfig.setIdKey("code");
            treeNodeConfig.setParentIdKey("pcode");
            treeNodeConfig.setDeep(10);
            treeNodeConfig.setWeightKey("code");
            trees = TreeUtil.build(domainMapper.selectDomnType(), null, treeNodeConfig, ((object, tree) -> {
                tree.setId(object.getCode());// 必填属性
                tree.setParentId(object.getPcode());// 必填属性
                tree.setName(object.getText());
                // 扩展属性 ...
                tree.putAll(BeanUtil.beanToMap(object));
            }));
            return trees;
        } catch (Exception e) {
            throw new Exception("查询异常，请联系管理员");
        }
    }

    /**
     * @return boolean || created at 2023/9/27 9:48
     * @author LQ
     * @Describe 新增域类型
     * @params [domnType]
     */
    public boolean addDomnType(DomnType domnType) throws Exception {
        try {
            //父类型code不存在
            if (domainMapper.selectDomnTypeByCode(domnType.getPcode()) == null) {
                throw new Exception("新增域的父类型不存在，请检查");
            }
            //域类型code已存在
            if (domainMapper.selectDomnTypeByCode(domnType.getCode()) != null) {
                throw new Exception("新增域类型编码已存在，请检查");
            }
            return domainMapper.addDomnType(domnType) > 0;
        } catch (Exception e) {
            e.printStackTrace();
            throw new Exception(e.getMessage());
        }
    }

    /**
     * @return boolean || created at 2023/9/27 9:48
     * @author LQ
     * @Describe 新增域类型
     * @params [domnType]
     */
    public boolean editDomnType(DomnType domnType) throws Exception {
        //检查域类型的code是否传入且在库中
        if (StrUtil.isEmpty(domnType.getCode()) || (domainMapper.selectDomnTypeByCode(domnType.getCode()) == null)) {
            throw new Exception("待编辑域类型的编码不存在，请检查");
        }
        //除了code以外没有编辑的信息
        if (StrUtil.isEmpty(domnType.getPcode()) && StrUtil.isEmpty(domnType.getText()) && StrUtil.isEmpty(domnType.getMemo())) {
            throw new Exception("待编辑域类型的信息缺失，请检查");
        }
        try {
            //父类型code不存在
            if (domainMapper.selectDomnTypeByCode(domnType.getPcode()) == null) {
                throw new Exception("编辑域的父类型不存在，请检查");
            }
            return domainMapper.editDomnType(domnType) > 0;
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    /**
     * @return boolean || created at 2023/9/27 9:48
     * @author LQ
     * @Describe 新增域类型
     * @params [code]
     */
    public boolean delDomnType(String code) throws Exception {
        //删除的分类下是否有域
        if (domainMapper.getDomanListByType(code).size() > 0) {
            throw new Exception("待编辑域类型的下含有域，请更换目录后再删除");
        }
        try {
            return domainMapper.delDomnType(code) > 0;
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

}
