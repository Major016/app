package cn.caijiajia.htestauto.service.handle;

import cn.caijiajia.htestauto.dto.ApiRespInfo;
import cn.caijiajia.htestauto.dto.CaseDataWithActualVO;
import cn.caijiajia.htestauto.dto.api.OpType;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Author hanmei
 * @Description
 * @Date 2025/5/23 15:36
 *
 * 请求组装，apicenter获取接口详情，使用计算出的实际参数值，组装为响应json
 **/

@Component
@Slf4j
public class AssembleRespHandle {

    private static final String HOST = "host";
    public static final String NULL_SYMBOL = "[NULL]";
    public static final String EMPTY_SYMBOL = "[EMPTY]";

    public ApiRespInfo assembleResp(Long sceneId, List<CaseDataWithActualVO> actualVOList){

        log.info("响应参数过滤前实际值，actualVOList={}", JSON.toJSONString(actualVOList));
        //过滤OP:DEL的数据
        actualVOList.stream().forEach(actualVO -> {
            filterDelParam(actualVO);
        });

        log.info("响应参数过滤后实际值，actualVOList={}", JSON.toJSONString(actualVOList));

        //获取httpCode
//        CaseDataWithActualVO httpCodeActualVO = actualVOList.stream().filter(actualVO -> "httpCode".equals(actualVO.getName()))
//                .findFirst()
//                .orElse(null);

        //1.解析header
//        Map<String, String> finalHeadMap = new HashMap<>();
//        List<CaseDataWithActualVO> headActualVOList = actualVOList.stream().filter(item -> "header".equals(item.getName())).collect(Collectors.toList());
//        if (CollectionUtils.isNotEmpty(headActualVOList)) {
//            //存在header
//            CaseDataWithActualVO headActualVO = headActualVOList.get(0);
//            List<CaseDataWithActualVO> headParams = headActualVO.getChildren();
//            for (CaseDataWithActualVO headParam : headParams) {
//                if (!HOST.equals(headParam.getName()) && headParam.getActualValue() != null) {
//                    finalHeadMap.put(headParam.getName(), String.valueOf(headParam.getActualValue()));
//                }
//            }
//        }

        //2、组装body，特别关注参数类型为items、array等情况
        //请求body可能需要类型转换，例如：type=boolean, integer, float
        JSONObject body = new JSONObject();
        List<CaseDataWithActualVO> bodyActualVOList = actualVOList.stream().filter(item -> "body".equals(item.getName())).collect(Collectors.toList());
        CaseDataWithActualVO bodyActualDataVO = null;
        if (CollectionUtils.isNotEmpty(bodyActualVOList)) {
            CaseDataWithActualVO bodyActualVO = bodyActualVOList.get(0);
            bodyActualDataVO = bodyActualVO;
            //body是array或者是object，然后直接设置
            if (bodyActualDataVO != null && bodyActualVO.getActualValue() != null) {
                if("array".equals(bodyActualVO.getType())){
                    if(bodyActualVO.getActualValue()!=null){
                        //需要反序列化为数组存储，不然一律为字符串类型
                        Object actualValue = bodyActualVO.getActualValue();
                        //数组不能设置为[EMPTY]=“”
                        body.put("ITEMS",NULL_SYMBOL.equals(actualValue)?null:JSON.parseArray(String.valueOf(actualValue)));
                    }
                }else if("object".equals(bodyActualVO.getType())){
                    //考虑[NULL]
                    if(bodyActualVO.getActualValue()!=null||"map".equals(bodyActualVO.getType())){
                        //需要反序列化为数组存储，不然一律为字符串类型
                        Object actualValue = bodyActualVO.getActualValue();
                        //对象不能设置为[EMPTY]=“”
                        body=NULL_SYMBOL.equals(actualValue)?null:JSON.parseObject(String.valueOf(actualValue));
                    }

                }

            } else {
                List<CaseDataWithActualVO> bodyParams = bodyActualVO.getChildren();
                if (CollectionUtils.isNotEmpty(bodyParams)) {
                    body = this.buildObjectBody(bodyParams);
                }
            }
        }

        ApiRespInfo apiRespInfo = new ApiRespInfo();

        apiRespInfo.setSceneId(sceneId);
//        apiRespInfo.setHttpCode(httpCodeActualVO == null ? null : Integer.valueOf(httpCodeActualVO.getActualValue().toString()));
//        apiRespInfo.setRespHeaders(finalHeadMap);

        if (bodyActualDataVO == null||body==null) {

            apiRespInfo.setRespText(null);
            return apiRespInfo;
        }

        if ("object".equals(bodyActualDataVO.getType())) {
            apiRespInfo.setRespText(JSON.toJSONString(body, SerializerFeature.WriteMapNullValue));
            return apiRespInfo;
        }

        //请求body为array
        if ("array".equals(bodyActualDataVO.getType())) {
            //1、如果array为空
            if(body.get("ITEMS")==null){
                apiRespInfo.setRespText(null);
            }else {
                JSONArray finalResult = body.getJSONArray("ITEMS");
                apiRespInfo.setRespText(JSON.toJSONString(finalResult, SerializerFeature.WriteMapNullValue));
            }
            return apiRespInfo;
        }
        apiRespInfo.setRespText(JSON.toJSONString(body, SerializerFeature.WriteMapNullValue));
        return apiRespInfo;
    }


    //将op=del的字段值设为null
    private void filterDelParam(CaseDataWithActualVO actualVO) {

        String name=actualVO.getOp()==null?null:actualVO.getOp().name();
        if(OpType.DEL.name().equals(name)){
            actualVO.setActualValue(null);
        }
        List<CaseDataWithActualVO> children = actualVO.getChildren();
        if (CollectionUtils.isNotEmpty(children)) {
            for (CaseDataWithActualVO child : children) {
                filterDelParam(child);
            }
        }
    }

    /**
     * 请求body类型为object, 组装最终的请求body
     */
    public JSONObject buildObjectBody(List<CaseDataWithActualVO> actualVOList) {
        JSONObject result = new JSONObject(true);
        JSONArray itemArray = new JSONArray();
        for (CaseDataWithActualVO actualVO : actualVOList) {
            if ("array".equals(actualVO.getType()) && CollectionUtils.isNotEmpty(actualVO.getChildren())) {
                //2、检查是否数组有值
                Object value = actualVO.getActualValue();
                if(value!=null){
                    //需要反序列化为数组存储，不然一律为字符串类型
                    result.put(actualVO.getName(),NULL_SYMBOL.equals(value)? null :JSON.parseArray(String.valueOf(value)));
                    continue;
                }
                //数组的item
                List<CaseDataWithActualVO> children = actualVO.getChildren();
                JSONArray jsonArray = new JSONArray();
                for (CaseDataWithActualVO item : children) {
                    if (CollectionUtils.isEmpty(item.getChildren())) {
                        //说明array中为基本类型，例如：int、string等。
                        // array类型，但其中又没有填写输入值，则不组装该字段。避免出现该情况: ids: [null] [EMPTY]
                        //array中为基本类型，当item为null,则不加入该项，避免出现该情况, ids:[1, null]
                        if (EMPTY_SYMBOL.equals(item.getActualValue())) {
                            jsonArray.add("");
                        }else if(item.getActualValue() != null && !NULL_SYMBOL.equals(item.getActualValue())){
                            jsonArray.add(item.getActualValue());
                        }
                    } else {
                        //item的name为“ITEMS”，循环的直接是“ITEMS”的children
                        //此处，从调用函数的入口那里可以进行优化，进入方法就判断是否有值

                        //如果数组的孩子item是对象，数组还是数组的概率小
                        if("array".equals(item.getType())){
                            Object actualValue = item.getActualValue();
                            if(actualValue!=null){
                                //需要反序列化为数组存储，不然一律为字符串类型
                                JSONArray arrayItem = NULL_SYMBOL.equals(actualValue)?null:JSON.parseArray(String.valueOf(actualValue));
                                jsonArray.add(arrayItem);
                                continue;
                            }
                        }else if("object".equals(item.getType())){

                            if(item.getActualValue()!=null){
                                //需要反序列化为数组存储，不然一律为字符串类型
//                                JSONObject objItem = JSON.parseObject(item.getParamValue());
                                JSONObject objItem = NULL_SYMBOL.equals(item.getActualValue())?null:JSON.parseObject(String.valueOf(item.getActualValue()));
                                jsonArray.add(objItem);
                                continue;
                            }

                        }
                        //又循环数组的孩子了
                        List<CaseDataWithActualVO> itemChild = item.getChildren();
                        JSONObject childObject = buildObjectBody(itemChild);
                        if (childObject != null && !childObject.isEmpty()) {
                            //当childObject为空，不加入数组中
                            jsonArray.add(childObject);
                        }
                    }
                }
                //数组不为空，才组装json
                if (!jsonArray.isEmpty()) {
                    result.put(actualVO.getName(), jsonArray);
                }

                //---start Map -------------------------------
            } else if ("map" .equals(actualVO.getType())&& CollectionUtils.isNotEmpty(actualVO.getChildren())) {

                //1、检查是否map有值
                Object value = actualVO.getActualValue();
                if(value!=null){
                    //map:{} 对象
                    value=NULL_SYMBOL.equals(value)? null :JSON.parseObject(String.valueOf(value));
                    result.put(actualVO.getName(),value);
                    continue;
                }
                JSONObject resultMap = new JSONObject(true);

                //map 的item 所在的节点
                List<CaseDataWithActualVO> childrenItem = actualVO.getChildren();
                List<CaseDataWithActualVO> children=null;
                //map也是一个item
                JSONArray mapItemArray = new JSONArray();
                //老逻辑，稳定后可删除该段逻辑，key,value
                //childrenItem.get(0).getChildren()==null

                if(CollectionUtils.isNotEmpty(childrenItem)&&childrenItem.size()==2){
                    children=childrenItem;
                    //key
                    CaseDataWithActualVO itemKeyVO = children.get(0);

                    //value
                    CaseDataWithActualVO itemValueVO = children.get(1);

                    //当存在KEY，VALUE颠倒时
                    if("KEY".equals(itemValueVO.getName()) && "VALUE".equals(itemKeyVO.getName())){
                        CaseDataWithActualVO temp=itemKeyVO;
                        itemKeyVO=itemValueVO;
                        itemValueVO=temp;

                    }

                    if(itemKeyVO.getChildren()==null){
                        Object keyActualValue = itemKeyVO.getActualValue();
                        keyActualValue= EMPTY_SYMBOL.equals(keyActualValue)? "" :keyActualValue;
                        if(keyActualValue==null){
                            continue;
                        }

                        if(CollectionUtils.isEmpty(itemValueVO.getChildren())){
                            //value为常值
                            Object valueActualValue = itemValueVO.getActualValue();
                            valueActualValue= EMPTY_SYMBOL.equals(keyActualValue)? "" :(NULL_SYMBOL.equals(valueActualValue)?null:valueActualValue);
                            resultMap.put(String.valueOf(keyActualValue),valueActualValue);
                        }else{
                            //当itemValueVO为数组时，itemValueVO.getChildren() 为ITEMS
                            //当itemValueVO为object，itemValueVO.getChildren()为属性列表
                            JSONObject jsonObject = buildObjectBody(itemValueVO.getChildren());
                            if("array".equals(itemValueVO.getType())){
                                if(jsonObject!=null&&!jsonObject.isEmpty()){
                                    if(jsonObject.get("ITEMS")!=null){
                                        JSONArray finalResult = jsonObject.getJSONArray("ITEMS");
                                        resultMap.put(String.valueOf(keyActualValue),finalResult);
                                    }else {
                                        resultMap.put(String.valueOf(keyActualValue),null);
                                    }
                                }else {
                                    resultMap.put(String.valueOf(keyActualValue),null);
                                }
                            }else {
                                resultMap.put(String.valueOf(keyActualValue),jsonObject);
                            }

                        }
                    }

                }
                //新逻辑 key,value被包裹在item里
                if(CollectionUtils.isNotEmpty(childrenItem)&&CollectionUtils.isNotEmpty(childrenItem.get(0).getChildren())&&childrenItem.get(0).getChildren().size()==2){
                    //多个item
                    children=childrenItem;
                    JSONObject itemJsonObject = buildObjectBody(children);
                    if(itemJsonObject.get("ITEMS")!=null){
                        mapItemArray = itemJsonObject.getJSONArray("ITEMS");
                        for(Object o:mapItemArray){
                            String jsonString = JSON.toJSONString(o);
                            JSONObject jsonObject = JSON.parseObject(jsonString);
                            Object key_1 = jsonObject.get("KEY");
                            Object value_1 = jsonObject.get("VALUE");
                            if(key_1!=null){
                                resultMap.put(String.valueOf(key_1),value_1);
                            }
                        }
                    }else {
//                        resultMap.put(String.valueOf(keyActualValue),null);
                    }

                }

                if(resultMap != null && !resultMap.isEmpty()){
                    result.put(actualVO.getName(),resultMap);
                }

                //---end Map -------------------------------
            } else {

                //基本类型的判断，搬下来
                Object value = actualVO.getActualValue();
                if (value != null) {
                    Object value2=null;
                    if("object".equals(actualVO.getType())){
                        if(NULL_SYMBOL.equals(value)){
                            value2=null;
                        } else if (EMPTY_SYMBOL.equals(value)) {
                            value2="";
                        } else {
                            //请求参数中存在泛型：类型为Object,但没属性
                            // {}、[]、基本类型
                            try {
                                value2 = JSON.parseObject(String.valueOf(value));
                            }catch (Exception e){
                                try{
                                    value2 = JSON.parseArray(String.valueOf(value));
                                }catch (Exception e1){
                                    value2=getValueByType(value,actualVO.getType());
                                }

                            }
                        }
                    }else {
                        //基本类型
                        value2 = NULL_SYMBOL.equals(value) ? null :(EMPTY_SYMBOL.equals(value)? "" : getValueByType(value,actualVO.getType()));
                    }
                    result.put(actualVO.getName(), value2);
                    if ("ITEMS".equals(actualVO.getName()) && value2 != null) {
                        itemArray.add(value2);
                    }
                    continue;
                }
                if (CollectionUtils.isEmpty(actualVO.getChildren())) {
                    //是基本类型，但没有ActualValue
                    continue;
                }

                //3、数组的子节点或者是object
                //为object,检查对象是否有值
             /*   if("object".equals(actualVO.getType())){
                    //检查是否数组有值
                    Object value = actualVO.getActualValue();
                    if(value!=null){
                        result.put(actualVO.getName(),NULL_SYMBOL.equals(value)?null:JSON.parseObject(String.valueOf(value)));
                        continue;
                    }
                }*/
                if ("ITEMS".equals(actualVO.getName())) {
                    JSONObject childObject = buildObjectBody(actualVO.getChildren());
                    if (childObject != null && !childObject.isEmpty()) {
                        //当childObject为空，不加入数组中
                        itemArray.add(childObject);
                    }
                } else {
                    JSONObject childObject = buildObjectBody(actualVO.getChildren());
                    if(childObject != null && !childObject.isEmpty()){
                        result.put(actualVO.getName(), childObject);
                    }
                }

            }
        }
        if (!itemArray.isEmpty()) {
            result.put("ITEMS", itemArray);
        }
        log.info("请求报文的组装结果: {}",result);
        return result;
    }

    public static Object getValueByType(Object value,String type){
        //整形的：int、integer、long、float、double、decimal、number
        if(("integer".equals(type)||"int".equals(type))&&String.valueOf(value).length()!=0){
            return Integer.valueOf(String.valueOf(value));
        } else if ("long".equals(type)&&String.valueOf(value).length()!=0) {
            return Long.valueOf(String.valueOf(value));
        }else if ("float".equals(type)&&String.valueOf(value).length()!=0){
            return Float.valueOf(String.valueOf(value));
        } else if ("double".equals(type)&&String.valueOf(value).length()!=0) {
            return Double.valueOf(String.valueOf(value));
        } else if ("decimal".equals(type)&&String.valueOf(value).length()!=0) {
            return new BigDecimal(String.valueOf(value));
        } else if ("boolean".equals(type)||"Boolean".equals(type)) {
            return Boolean.valueOf(String.valueOf(value));
        } else {
            return value;
        }

    }

}
