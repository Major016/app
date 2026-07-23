package cn.caijiajia.htestauto.utils;

import cn.caijiajia.htestauto.dto.CaseDataBasicVo;
import cn.caijiajia.htestauto.dto.enums.ValueTypeEnum;
import com.google.common.collect.ImmutableList;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;

import java.util.*;

/**
 * @author chenjincheng@lattebank.com
 * @version 1.0
 * @date 2024/7/4 10:52
 */
public class CaseDataItemParseUtils {

    private static final List<String> CASE_DATA_TYPE_BASIC_LIST = ImmutableList.of("string", "integer", "number", "boolean", "long", "float", "double", "decimal", "date-time", "date");
    public static Map<String, CaseDataBasicVo> buildCaseDataItems(String start, CaseDataBasicVo data) {
        Map<String, CaseDataBasicVo> resultMap = new LinkedHashMap<>();
        generateNestedPathMap("", start, false, data, resultMap);
        return resultMap;
    }

    private static void generateNestedPathMap(String prefix, String start, boolean addAllNodes, CaseDataBasicVo data, Map<String, CaseDataBasicVo> resultMap) {
        String key = "";

        if ("ITEMS".equals(data.getName())) {
            key = prefix.isEmpty() ? "/" + 0 : prefix + "/" + 0;
        } else {
            key = prefix.isEmpty() ? "/" + data.getName() : prefix + "/" + data.getName();
        }
        if (data.getParamKey().equals(start)) {
            addAllNodes = true;
        }
        if ("array".equals(data.getType())) {
            System.out.println(key);
            if (data.getChildren() != null) {
                resultMap.put(key, data.getChildren().get(0));
            }
        }

        if (data.getChildren() != null) {
            for (CaseDataBasicVo child : data.getChildren()) {
                generateNestedPathMap(key, start, addAllNodes, child, resultMap);
            }
        }
    }

    static String getString(CaseDataBasicVo node, long current, CaseDataBasicVo parent) {
        int underscoreIndex = node.getParentKey().indexOf('_');
        if (!"ITEMS".equals(node.getName()) || "array".equals(parent.getType())) {
            return underscoreIndex != -1 ? node.getParentKey().substring(0, underscoreIndex) + "_" + current : node.getParentKey();
        } else {
            return node.getParentKey();
        }
    }

    public static String splitParentKey(CaseDataBasicVo node, long current, CaseDataBasicVo parent) {
        if (StringUtils.isNotEmpty(node.getParentKey())) {
            return "";
        }
        return getString(node, current, node);
    }

    public static void buildAddItems(CaseDataBasicVo data) {
        List<CaseDataBasicVo> newItemsData = new ArrayList<>();
        long current = new Date().getTime();

        if ("ITEMS".equals(data.getName())) {
            if (CASE_DATA_TYPE_BASIC_LIST.contains(data.getType())) {
                newItemsData.add(createNewNode(data, current, data.getParentKey()));
            } else {
                dfs(data, current, null, newItemsData);
            }
        } else {
            System.out.println("当前节点不是Item");
        }
    }

    private static CaseDataBasicVo createNewNode(CaseDataBasicVo node, long current, String parentKey) {
        CaseDataBasicVo newNode = new CaseDataBasicVo();
        BeanUtils.copyProperties(node, newNode);
        newNode.setParamSeq(current);
        newNode.setChildren(null);
        newNode.setParamValue(null);
        newNode.setValueType(ValueTypeEnum.CONSTANT.getCode());
        newNode.setValueDetail(null);
        return newNode;
    }

    private static void dfs(CaseDataBasicVo node, long current, CaseDataBasicVo parent, List<CaseDataBasicVo> newItemsData) {
        String parentKey = splitParentKey(node, current, parent);
        CaseDataBasicVo newNode = createNewNode(node, current, parentKey);
        newItemsData.add(newNode);
        if (node.getChildren() != null) {
            if (!"array".equals(node.getType())) {
                for (CaseDataBasicVo child : node.getChildren()) {
                    dfs(child, current, node, newItemsData);
                }
            } else {
                CaseDataBasicVo child = node.getChildren().get(0);
                dfs(child, current, node, newItemsData);
            }
        }
    }
}
