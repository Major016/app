package cn.caijiajia.htestauto.service;

import cn.caijiajia.apicenter.common.dto.ApiDocBase;
import cn.caijiajia.apicenter.common.dto.ApiDocInfo;
import cn.caijiajia.apicenter.common.dto.ApiVerisonDto;
import cn.caijiajia.apicenter.feignclient.ApiCenterFeignClient ;
import cn.caijiajia.htestauto.common.req.QueryApiListReq;
import cn.caijiajia.htestauto.utils.HTestAutoUtils;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author chenxiao
 * @date 2024/3/4
 */
@Service
public class ApiCenterService {

    @Autowired
    private ApiCenterFeignClient  apiFeignClient;

    /** 根据apiId和apiVersion查询详情 */
    public ApiDocInfo getApiDetail(String apiId, String apiVersion) {
        return apiFeignClient.getApiInfo(apiId, apiVersion);
    }

    /** 根据应用搜索api列表，每个api包含2个版本，设计中 + 最新的正式版本 */
    public PageInfo<ApiDocBase> queryApiListV3(QueryApiListReq req) {
        if (HTestAutoUtils.containsZh(req.getApiName())) {
            return apiFeignClient.listByPageWithHistory(req.getContext(), req.getApiName(), null, Boolean.TRUE,
                    req.getPageNum(), req.getPageSize());
        } else {
            return apiFeignClient.listByPageWithHistory(req.getContext(), null, req.getApiName(), Boolean.TRUE,
                    req.getPageNum(), req.getPageSize());
        }
    }

    /**
     * 根据API ID查询API文档信息，并附带差异对比。
     * 此接口提供了一个方式来获取特定API的文档信息，并且可以针对不同版本进行差异比较。
     * 用户可以通过指定参数来控制比较的细节，比如只显示变化的部分或者只显示破坏性变更。
     *
     * @param apiId API的唯一标识符，用于定位具体的API文档。
     * @param preVersion 对比的前置版本，可选参数，用于指定要与之比较的旧版本。
     * @param currVersion 对比的当前版本，必需参数，用于指定要与之比较的新版本。
     * @param onlyChg 是否只显示变化的部分，可选参数，默认为false，表示显示所有信息。
     * @return ApiDocInfo 对象，包含API的详细信息以及版本间的差异信息。
     */
    public ApiDocInfo getApiWithDiff(String apiId, String preVersion,String currVersion,Boolean onlyChg) {
        return apiFeignClient.getApiWithDiff(apiId, preVersion, currVersion, onlyChg);
    }

    /**
     * 根据应用搜索api列表
     * @param req 查询参数
     * @return api列表
     */
    public PageInfo<ApiDocBase> listByPage(QueryApiListReq req) {
        if (HTestAutoUtils.containsZh(req.getApiName())) {
            return apiFeignClient.listByPage(
                    req.getContext(),
                    req.getApiId(),
                    req.getApiName(),
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    req.getPageNum(),
                    req.getPageSize()
            );
        } else {
            return apiFeignClient.listByPage(
                    req.getContext(),
                    req.getApiId(),
                    null,
                    req.getApiName(),
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    req.getPageNum(),
                    req.getPageSize()
            );
        }

    }

    /**
     * 获取API所有版本
     * @param apiId
     * @param findHistory true:所有接口的历史版本，
     *                    false:当前接口的最新版本+最新上线版本+所有（DESIGN_COMPLEMENT）版本，过滤了历史上线版本
     * @return
     */
    public List<ApiVerisonDto> getApiVersions(String apiId, Boolean findHistory) {
        return apiFeignClient.getApiVersions(apiId, findHistory);
    }



}
