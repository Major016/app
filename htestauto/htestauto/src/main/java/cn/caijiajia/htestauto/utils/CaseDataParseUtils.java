package cn.caijiajia.htestauto.utils;

import cn.caijiajia.htestauto.dto.CaseDataBasicVo;
import cn.caijiajia.htestauto.exception.HTestAutoException;
import com.google.common.collect.ImmutableList;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.BeanUtils;

import java.util.*;

/**
 * @author chenjincheng@lattebank.com
 * @version 1.0
 * @date 2024/6/30 10:07
 */

public class CaseDataParseUtils {
    private static void parseCaseData(String prefix, String start, CaseDataBasicVo data, List<CaseDataBasicVo> dataList, Map<String, Integer> indexMap, boolean addAllNodes) {
        if (data.getName() != null && data.getParamKey() != null) {
            String key;
            if ("ITEMS".equals(data.getName())) {
                // 如果是节点为Array,Object时，defaultValue为0
                int defaultValue = ImmutableList.of("array", "object").contains(data.getType()) ? 0 : 1;
                // 获取当前路径的索引
                int index = indexMap.getOrDefault(prefix, defaultValue);
                key = prefix + "/" + index;
                // 更新索引
                indexMap.put(prefix, index + 1);
            } else {
                key = prefix.isEmpty() ? "/" + data.getName() : prefix + "/" + data.getName();
            }
            // 如果当前节点的paramKey等于start，设置标志为true
            String startFlag = data.getParamSeq() != null ? data.getParamKey() + '_' + data.getParamSeq() + '_' + data.getParentKey() : data.getParamKey();

            if (addAllNodes || start.equals(startFlag)) {
                CaseDataBasicVo caseDataBasicVo = new CaseDataBasicVo();
                BeanUtils.copyProperties(data, caseDataBasicVo);
                caseDataBasicVo.setName(key);
                if (data.getParamSeq() != null) {
                    caseDataBasicVo.setParamSeq(data.getParamSeq());
                }
                if (data.getParentKey() != null) {
                    caseDataBasicVo.setParentKey(data.getParentKey());
                }
                dataList.add(caseDataBasicVo);

                if (start.equals(startFlag)) {
                    addAllNodes = true;
                }
            }
        }

        if (data.getChildren() != null && CollectionUtils.isNotEmpty(data.getChildren())) {
            for (int i = 0; i < data.getChildren().size(); i++) {
                CaseDataBasicVo child = data.getChildren().get(i);
                String newPrefix;
                if ("ITEMS".equals(data.getName())) {
                    // 如果是节点为Array,Object时，defaultValue为0
                    int defaultValue = ImmutableList.of("array", "object").contains(data.getType()) ? 0 : 1;
                    // 获取当前路径的索引
                    int index = indexMap.getOrDefault(prefix, defaultValue);
                    newPrefix = prefix + "/" + index;
                } else {
                    newPrefix = prefix.isEmpty() ? "/" + data.getName() : prefix + "/" + data.getName();
                }
                parseCaseData(newPrefix, start, child, dataList, indexMap, addAllNodes);
            }
        }
    }

    public static List<CaseDataBasicVo> parseCaseDataToArray(String start, CaseDataBasicVo caseData) {

        if (Objects.isNull(caseData)) {
            throw new HTestAutoException("CaseData数据不能为空！");
        }

        List<CaseDataBasicVo> caseDataList = new ArrayList<>();

        if ("body".equals(caseData.getName()) && caseData.getParamKey().equals(start)) {
            for (CaseDataBasicVo data : caseData.getChildren()) {
                // 如果当前节点的paramKey等于start，设置标志为true
                String startFlag = data.getParamSeq() != null ? data.getParamKey() + '_' + data.getParamSeq() + '_' + data.getParentKey() : data.getParamKey();
                parseCaseData("", startFlag, data, caseDataList, new HashMap<>(), false);
            }
        } else {
            for (CaseDataBasicVo data : caseData.getChildren()) {
                // 如果当前节点的paramKey等于start，设置标志为true
                parseCaseData("", start, data, caseDataList, new HashMap<>(), false);
            }
        }
        return caseDataList;
    }
}
