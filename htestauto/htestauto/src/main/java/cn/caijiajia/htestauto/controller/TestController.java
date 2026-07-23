package cn.caijiajia.htestauto.controller;

import cn.caijiajia.apicenter.common.dto.ApiDocInfo;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.htestauto.common.resp.CommonResp;
import cn.caijiajia.htestauto.domain.CaseData;
import cn.caijiajia.htestauto.domain.CaseDataAssert;
import cn.caijiajia.htestauto.domain.CaseInfoDO;
import cn.caijiajia.htestauto.domain.RunLogDetail;
import cn.caijiajia.htestauto.dto.api.change.ApiDiffReportDetailDto;
import cn.caijiajia.htestauto.dto.enums.LogDetailTypeEnum;
import cn.caijiajia.htestauto.mapper.CaseDataAssertMapper;
import cn.caijiajia.htestauto.mapper.CaseDataMapper;
import cn.caijiajia.htestauto.mapper.CaseInfoMapper;
import cn.caijiajia.htestauto.service.ApiCenterService;
import cn.caijiajia.htestauto.service.ApiChangeNoticeService;
import cn.caijiajia.htestauto.service.RunLogDetailService;
import cn.caijiajia.htestauto.service.mock.MockChangeNoticeService;
import cn.caijiajia.htestauto.service.mock.MockTestService;
import cn.caijiajia.htestauto.utils.CommonRespUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.*;

/**
 * @author chenxiao
 * @date 2024/5/8
 */
@RestController
@Slf4j
public class TestController {

    @Resource
    private CaseDataMapper caseDataMapper;

    @Resource
    private CaseDataAssertMapper caseDataAssertMapper;

    @Resource
    private ApiCenterService apiCenterService;

    @Resource
    private ApiChangeNoticeService apiChangeNoticeService;

    @Resource
    private RunLogDetailService runLogDetailService;

    @Resource
    private MockChangeNoticeService mockChangeNoticeService;

    @Resource
    private MockTestService mockTestService;


    /** 临时删除case_data所有数据 */
    @DeleteMapping("/case/data/clean/all")
    public CommonResp<String> removeAllCaseData() {
        Condition<CaseData> condition = new Condition<>(CaseData.class);
        condition.and().andIsNotNull(CaseData::getParamKey);
        caseDataMapper.delete(condition);
        return CommonRespUtils.success();
    }

    /** 临时删除case_data_assert所有数据 */
    @DeleteMapping("/case/assert/clean/all")
    public CommonResp<String> removeAllCaseAssert() {
        Condition<CaseDataAssert> condition = new Condition<>(CaseDataAssert.class);
        condition.and().andIsNotNull(CaseDataAssert::getCaseId);
        caseDataAssertMapper.delete(condition);
        return CommonRespUtils.success();
    }

    @GetMapping("/apis/{apiId}")
    public CommonResp<ApiDocInfo> getApiWithDiff(@PathVariable("apiId") String apiId,
                                                 @RequestParam(name = "apiVersion",required = false,defaultValue = "") String apiVersion) {


        try{
            ApiDocInfo apiDetail = apiCenterService.getApiDetail(apiId, apiVersion);
            System.out.println(JSON.toJSON(apiDetail));
            if(apiDetail == null){
                log.error("1_apiId:{} not found", apiId);
            }else if (apiDetail.getApiId()==null){
                log.error("2_apiId:{} not found", apiId);
            }else {
                return CommonRespUtils.success(apiDetail);
            }
            return CommonRespUtils.success(apiDetail);
        }catch (Exception e){
            log.error("Exception_apiId:{} not found", apiId);
        }

        return CommonRespUtils.success(null);
    }

    @GetMapping("/test/apis/{apiId}:diff")
    public CommonResp<ApiDocInfo> getApiWithDiff(@PathVariable("apiId") String apiId,
                                                 @RequestParam(name = "preVersion",required = false,defaultValue = "") String preVersion,
                                                 @RequestParam(name = "currVersion",required = false,defaultValue = "") String currVersion,
                                                 @RequestParam(name = "onlyChg",required = false,defaultValue = "false") Boolean onlyChg) {

        ApiDocInfo apiWithDiff = apiCenterService.getApiWithDiff(apiId, preVersion, currVersion, onlyChg);
        System.out.println(JSON.toJSON(apiWithDiff));
        ApiDocInfo apiDetail = apiCenterService.getApiDetail(apiId, currVersion);
        System.out.println(JSON.toJSON(apiDetail));
        return CommonRespUtils.success(apiWithDiff);
    }

    @PostMapping("/test/handle")
    public CommonResp handle(@RequestParam(name = "apiDesignStr",required = false) String apiDesignStr,
                             @RequestParam(name = "preVersion",required = false,defaultValue = "") String preVersion,
                             @RequestBody String dto) {

        apiChangeNoticeService.handle(dto);
        return CommonRespUtils.success();
    }
    @PostMapping("/test/handlePubish")
    public CommonResp handle2(@RequestBody ApiDiffReportDetailDto dto) {

        apiChangeNoticeService.handlePubish(dto);
        return CommonRespUtils.success();
    }

    //前端可以直接根据URL：/image/{图片id} 来获取图片   注意:资源文件ID最好进行加密和设置有效期
    @GetMapping(value = "/log/detail/step/img2/{runLogId}/{stepId}", produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<String> getImageBase64(@PathVariable Long runLogId, @PathVariable Long stepId) throws IOException {
        RunLogDetail runLogDetail = runLogDetailService.findOneRunLogDetail(runLogId, stepId,LogDetailTypeEnum.STEP_RUN_RESULT);
        if (Objects.isNull(runLogDetail)) {
            return null;
        }
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        InputStream url = runLogDetailService.getContentFromOss1(runLogId, LogDetailTypeEnum.STEP_RUN_RESULT.getCode(), stepId);
        byte[] buffer = new byte[1024];
        int len ;
        while((len = url.read(buffer)) != -1){
            outputStream.write(buffer, 0, len);
        }
        try {
            BufferedImage bufferedImage = ImageIO.read(new ByteArrayInputStream(outputStream.toByteArray()));
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            ImageIO.write(bufferedImage, "png", byteArrayOutputStream);
            byte[] imageBytes =byteArrayOutputStream.toByteArray(); // 读取图片数据的字节数组
            // 将图片字节数组转换为Base64编码的字符串
            String base64Image = Base64.getEncoder().encodeToString(imageBytes);

            // 创建包含Base64编码的响应体的ResponseEntity对象，并设置正确的媒体类型和内容长度
            return ResponseEntity.ok()
                    .contentType(MediaType.IMAGE_PNG)
                    .body(base64Image);
        }catch (Exception e) {
            e.printStackTrace();
        }
        return ResponseEntity.ok().body(null);
    }
    //前端可以直接根据URL：/image/{图片id} 来获取图片   注意:资源文件ID最好进行加密和设置有效期
    @GetMapping(value = "/image/{id}", produces = MediaType.IMAGE_JPEG_VALUE)
    public ResponseEntity<InputStreamResource> getImage(@PathVariable String id) {
        // 在实际开发中 一般先通过图片id查看数据库有没有这条记录

        String imageFilePath = "C:/Users/admin/Downloads/a_download/aa.png";
        File file = new File(imageFilePath);
        try {
            BufferedImage bufferedImage = ImageIO.read(file);
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            ImageIO.write(bufferedImage, "jpg", byteArrayOutputStream);
            byte[] imageBytes = byteArrayOutputStream.toByteArray(); // 读取图片数据的字节数组
            InputStream inputStream = new ByteArrayInputStream(imageBytes);
            // 创建InputStreamResource对象，该对象将用作响应体
            InputStreamResource resource = new InputStreamResource(inputStream);
            // 创建包含响应体的ResponseEntity对象，并设置正确的媒体类型和内容长度
            return ResponseEntity.ok()
                    .contentType(MediaType.IMAGE_JPEG)
                    .header("Content-Disposition\", \"inline; filename=image.jpg")
                    .body(resource);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return ResponseEntity.ok().body(null);
    }


    @DeleteMapping("/test01")
    public CommonResp handle1(@RequestParam(name = "apiDesignStr") String apiDesignStr,
                              @RequestParam(name = "preVersion",required = false,defaultValue = "") String preVersion,
                              @RequestParam(name="hostList") List<String> hostList) {

        List<String> list = hostList;
        System.out.println(list);
        List<String> list1 = new ArrayList<>();
        list1.add("x");
        list1.add("y");
        list1.add("z");
        System.out.println(list1);
        log.info("list={}", list);
        log.info("list1={}", list1);
        return CommonRespUtils.success();
    }

    //测试一下俩个接口
    @Resource
    private CaseInfoMapper caseInfoMapper;

    @GetMapping("/test/caseInfo")
    public CommonResp testCase(@RequestParam(name = "entityId",required = false) String entityId,
                             @RequestParam(name = "type",required = false) Integer type,
                             @RequestParam(name = "owner",required = false) String owner,
                             @RequestParam(name="ids",required = false) List<Long> ids) {

        List<CaseInfoDO> caseInfosByEntity = caseInfoMapper.getCaseInfosByEntity(entityId, type,owner);

        List<CaseInfoDO> byIdsAndOwner = caseInfoMapper.getByIdsAndOwner(ids, owner, entityId);
        System.out.println(JSON.toJSONString(byIdsAndOwner));
        return CommonRespUtils.success();
    }

    @GetMapping("/test/scene/change/notice")
    public CommonResp testSceneChangeNotice() {
        mockChangeNoticeService.sceneChangeNotice();
        return CommonRespUtils.success();
    }

    @GetMapping("/test/clean/mock/isDel")
    public CommonResp cleanMockIsdel() {
        mockTestService.deleteDirtyData();
        return CommonRespUtils.success();
    }

    @GetMapping("/test/clean/mock/updateBy/{userName}")
    public CommonResp cleanMockUpdateBy(@PathVariable String userName) {
        mockTestService.deleteInterfacesByUpdatedBy(userName);
        return CommonRespUtils.success();
    }

    @GetMapping("/test/clean/mock/scene/invalidInterfaceId")
    public CommonResp cleanMockSceneWithInvalidInterfaceId() {
        mockTestService.deleteScenesWithInvalidInterfaceId();
        return CommonRespUtils.success();
    }

    @GetMapping("/test/clean/mock/interface/invalidApplicationId")
    public CommonResp cleanMockInterfaceWithInvalidApplicationId() {
        mockTestService.deleteInterfacesWithInvalidApplicationId();
        return CommonRespUtils.success();
    }


}
