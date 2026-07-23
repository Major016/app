package cn.caijiajia.htestauto.controller;

import cn.caijiajia.htestauto.common.req.AddDatasourceParamReq;
import cn.caijiajia.htestauto.common.req.AddDatasourceReq;
import cn.caijiajia.htestauto.common.req.QueryConfDatasourceReq;
import cn.caijiajia.htestauto.common.resp.CommonResp;
import cn.caijiajia.htestauto.common.vo.ConfDatasourceVO;
import cn.caijiajia.htestauto.domain.ConfDatasource;
import cn.caijiajia.htestauto.domain.ConfDatasourceConnect;
import cn.caijiajia.htestauto.dto.enums.DatasourceTypeEum;
import cn.caijiajia.htestauto.service.ConfDatasourceConnectService;
import cn.caijiajia.htestauto.service.ConfDatasourceService;
import cn.caijiajia.htestauto.utils.CommonRespUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.ImmutableList;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author chenxiao
 * @date 2024/2/29
 */
@RestController
public class ConfDatasourceController {

    @Resource
    private ConfDatasourceService confDatasourceService;

    @Resource
    private ConfDatasourceConnectService confDatasourceConnectService;

    /** 查询所有数据源 */
    @PostMapping("/conf/datasource/all")
    public CommonResp<List<ConfDatasource>> queryAll(@RequestBody(required = false) QueryConfDatasourceReq req) {
        if (req == null) {
            req = new QueryConfDatasourceReq();
        }
        if (CollectionUtils.isEmpty(req.getTypeList())) {
            req.setTypeList(ImmutableList.of(DatasourceTypeEum.MYSQL.getName()));
        }
        return CommonRespUtils.success(confDatasourceService.queryConfDatasource(req));
    }

    /** 数据源列表，分页 */
    @PostMapping("/conf/datasource/list")
    public CommonResp<PageInfo<ConfDatasource>> queryList(@RequestBody(required = false) QueryConfDatasourceReq req) {
        if (req == null) {
            req = new QueryConfDatasourceReq();
        }
        PageHelper.startPage(req.getPageNum(), req.getPageSize());
        List<ConfDatasource> result = confDatasourceService.queryConfDatasource(req);
        return CommonRespUtils.success(CommonRespUtils.buildPageResult(result));
    }

    /** 获取数据源详情，包含其中的连接信息 */
    @GetMapping("/conf/datasource/detail/{id}")
    public CommonResp<ConfDatasourceVO> getDatasourceDetail(@PathVariable Long id) {
        return CommonRespUtils.success(confDatasourceService.getDatasourceDetail(id));
    }

    /** 新增数据源 */
    @PostMapping("/conf/datasource/add")
    public CommonResp<Long> saveConfDatasource(@RequestBody AddDatasourceReq req) {
        return CommonRespUtils.success(confDatasourceService.saveConfDatasource(req));
    }

    /** 更新数据源 */
    @PutMapping("/conf/datasource/{id}")
    public CommonResp<String> updateConfDatasource(@PathVariable Long id, @RequestBody AddDatasourceReq req) {
        confDatasourceService.updateConfDatasource(id, req);
        return CommonRespUtils.success();
    }

    /** 新增连接信息 */
    @PostMapping("/conf/datasource/param")
    public CommonResp<Long> addDatasourceConnect(@RequestBody AddDatasourceParamReq req) {
        return CommonRespUtils.success(confDatasourceConnectService.addConnectInfo(req));
    }

    /** 修改连接信息 */
    @PutMapping("/conf/datasource/param/{id}")
    public CommonResp<String> addDatasourceConnect(@PathVariable Long id, @RequestBody AddDatasourceParamReq req) {
        confDatasourceConnectService.updateConnectInfo(id, req);
        return CommonRespUtils.success();
    }

    /** 删除连接信息 */
    @DeleteMapping("/conf/datasource/param/{id}")
    public CommonResp<String> deleteDatasourceConnect(@PathVariable Long id) {
        confDatasourceConnectService.deleteConnectInfo(id);
        return CommonRespUtils.success();
    }

}
