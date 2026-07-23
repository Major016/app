package cn.caijiajia.htestauto.service;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestauto.common.req.OrgInfoQueryReq;
import cn.caijiajia.htestauto.common.resp.EmployeeResp;
import cn.caijiajia.htestauto.common.resp.NodeResp;
import cn.caijiajia.htestauto.common.resp.OrgInfoResp;
import cn.caijiajia.htestauto.common.resp.OrgResp;
import cn.caijiajia.htestauto.common.vo.UserOrgVO;
import cn.caijiajia.htestauto.configuration.Configs;
import cn.caijiajia.htestauto.delegator.IdaasFeignClient;
import cn.caijiajia.innersso.feignclient.InnerssoUserFeignClientV2;
import cn.caijiajia.web.vo.TreeNode;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author chenxiao
 * @date 2024/2/22
 */
@Service
@Slf4j
public class InnerSsoCacheService implements ApplicationListener<ApplicationReadyEvent> {

    @Autowired
    private IdaasFeignClient idaasFeignClient;

    @Autowired
    private InnerssoUserFeignClientV2 innerssoUserFeignClientV2;

    @Autowired
    private Configs configs;

    private static final String SHUHE ="shuhe";

    private static final String DING_TALK_LABEL = "dingtalkId";

    private final Cache<String, List<EmployeeResp>> employeesCache = CacheBuilder.newBuilder()
            .maximumSize(10)
            .expireAfterWrite(4, TimeUnit.HOURS)
            .build();

    private final Map<String, EmployeeResp> usernameMap = new HashMap<>(10000);

    final Cache<String, NodeResp> orgCache = CacheBuilder.newBuilder()
            .maximumSize(10)
            .expireAfterWrite(1, TimeUnit.HOURS)
            .build(new CacheLoader<String, NodeResp>() {
                @Override
                public NodeResp load(String s) throws Exception {
                    return rootOrg();
                }
            });


    /** 查询用户信息 */
    public List<UserOrgVO> listOrgUsers(String searchName){
        List<EmployeeResp> employeeList = this.getAllEmployee();
        List<UserOrgVO> list = new ArrayList<>(employeeList.size());
        for (EmployeeResp user : employeeList) {
            UserOrgVO userOrgVO = null;
            if (StringUtils.isBlank(searchName)) {
                userOrgVO = this.convert(user);
            } else {
                if (user.getUsername().contains(searchName) || user.getCommonName().contains(searchName)){
                    userOrgVO = this.convert(user);
                }
            }
            if (userOrgVO != null) {
                list.add(userOrgVO);
                if(user.getName().equals(ParameterThreadLocal.getName())){
                    Collections.swap(list, list.size()-1, 0);
                }
            }
        }
        return list;
    }

    private NodeResp getRootOrg(){
        NodeResp nodeResp=null;
        try {
            nodeResp=this.orgCache.get("root",  ()->rootOrg());
        }catch (Exception e){
            nodeResp=rootOrg();
        }
        return nodeResp;
    }


    public List<OrgInfoResp> listOrg(OrgInfoQueryReq queryReq){

        List<OrgInfoResp> orgInfoResps = Lists.newArrayList();
        //获取根节点
        NodeResp rootNode=this.getRootOrg();
        if(Objects.isNull(rootNode)){
            return null;
        }
        //获取所有子节点
        List<NodeResp> finalNodes=rootNode.findAllFinalNode();
        String orgName=queryReq.getOrgName();
        for (NodeResp finalNode : finalNodes) {
            if(StringUtils.isBlank(orgName) || StringUtils.indexOf(finalNode.getTitle(),orgName) > -1){
                OrgInfoResp resp=new OrgInfoResp();
                resp.setOrgId(finalNode.getKey());
                resp.setOrgName(finalNode.getTitle());
                orgInfoResps.add(resp);
            }
        }
        return orgInfoResps;
    }

    private UserOrgVO convert(EmployeeResp employeeResp) {
        return UserOrgVO.builder()
                .userId(employeeResp.getUserId())
                .orgName(employeeResp.getOrgPathLabel())
                .employeeNo(employeeResp.getEmployeeNo())
                .orgId(employeeResp.getOrgId())
                .pinyin(employeeResp.getUsername())
                .userName(employeeResp.getCommonName())
                .build();
    }

    private List<EmployeeResp> getAllEmployee()  {
        try {
            List<EmployeeResp> result = this.employeesCache.get(SHUHE, () -> idaasFeignClient.employees(SHUHE));
            new Thread(() -> result.forEach(employeeResp -> usernameMap.put(employeeResp.getCommonName(), employeeResp))).start();
            return result;
        } catch (Exception e) {
            return idaasFeignClient.employees(SHUHE);
        }
    }

    /** 根据中文名获取用户信息 */
    public EmployeeResp getByCommonName(String commonName) {
        return usernameMap.get(commonName);
    }

    /** 根据中文名获取所在组 */
    public String getOrgByCommonName(String commonName) {
        EmployeeResp employeeResp = this.getByCommonName(commonName);
        if (employeeResp == null) {
            return null;
        }
        String orgPathLabel = employeeResp.getOrgPathLabel();
        if (StringUtils.isEmpty(orgPathLabel)) {
            return null;
        }
        String[] arr = orgPathLabel.split(" / ");
        return arr[arr.length - 1];
    }

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        List<EmployeeResp> employeeRespList = idaasFeignClient.employees(SHUHE);
        this.employeesCache.put(SHUHE, employeeRespList);
        new Thread(() -> employeeRespList.forEach(employeeResp -> usernameMap.put(employeeResp.getCommonName(), employeeResp))).start();
    }

    public String getDingTalk(String userId) {
        log.info("获取用户DingTalkId,userId:{}", userId);
        TreeNode treeNode = innerssoUserFeignClientV2.showUser(userId, null);
        return treeNode == null ? StringUtils.EMPTY : treeNode.getAttribute(DING_TALK_LABEL);
    }

    Function<OrgResp, NodeResp> convertNodeFunction= po ->{
        NodeResp resp=NodeResp.builder()
                .key(po.getOrgId())
                .title(po.getOrgName())
                .build();
        return resp;
    };

    private NodeResp rootOrg(){
        List<OrgResp> orgResps= idaasFeignClient.listOrg();
        if(CollectionUtils.isEmpty(orgResps)){
            return null;
        }
        //获取根节点
        NodeResp rootNode=orgResps.stream().filter(item->isRootOrg(item.getOrgId())).map(convertNodeFunction).findFirst().orElse(null);
        if(null == rootNode){
            return null;
        }
        //设置子节点
        this.setChildren(rootNode,orgResps);
        return rootNode;
    }

    private void setChildren(NodeResp rootNode,List<OrgResp> orgResps){
        List<NodeResp> childrenNode = orgResps.stream().filter(item->StringUtils.equals("NORMAL",item.getStatus())&&StringUtils.equals(rootNode.getKey(),item.getParentId())).map(convertNodeFunction).collect(Collectors.toList());
        if(CollectionUtils.isEmpty(childrenNode)){
            return;
        }
        rootNode.setChildren(childrenNode);
        for (NodeResp nodeResp : childrenNode) {
            this.setChildren(nodeResp,orgResps);
        }
    }

    private boolean isRootOrg(String orgId){
        return StringUtils.equals(configs.getRootOrgId(),orgId);
    }
}
