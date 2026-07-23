package cn.caijiajia.htestengine.utils;

import cn.caijiajia.htestauto.dto.enums.InternalOperatorLogicEnum;

/**
 * @author chenxiao
 * @date 2024/4/8
 */
public class ComputeUtils {

    /** 用例中的检查点计算
     * @param actualValue 实际值
     * @param expectValue 预期值
     * @param computeSymbol 内置的计算逻辑，例如：等于、不等于、大于等于、小于等于
     * @see cn.caijiajia.htestauto.dto.enums.InternalOperatorLogicEnum
     *
     * @return 是否符合预期，例如：实际值>预期值，实际值>=预期值，实际值<预期值，实际值<=预期值
     * */
    public static boolean computeCaseCheck(Object actualValue, Object expectValue, String computeSymbol) {
        if (InternalOperatorLogicEnum.EQUAL.getName().equals(computeSymbol)) {
            return EngineStringUtils.objectEquals(actualValue, expectValue);
        } else if (InternalOperatorLogicEnum.NOT_EQUAL.getName().equals(computeSymbol)) {
            return !EngineStringUtils.objectEquals(actualValue, expectValue);
        } else if (InternalOperatorLogicEnum.GREAT_THEN.getName().equals(computeSymbol)) {
            float actualValueFloat = Float.parseFloat(String.valueOf(actualValue));
            float expectValueFloat = Float.parseFloat(String.valueOf(expectValue));
            return actualValueFloat > expectValueFloat;
        } else if (InternalOperatorLogicEnum.GREAT_EQUAL_THEN.getName().equals(computeSymbol)) {
            float actualValueFloat = Float.parseFloat(String.valueOf(actualValue));
            float expectValueFloat = Float.parseFloat(String.valueOf(expectValue));
            return actualValueFloat >= expectValueFloat;
        } else if (InternalOperatorLogicEnum.LESS_THEN.getName().equals(computeSymbol)) {
            float actualValueFloat = Float.parseFloat(String.valueOf(actualValue));
            float expectValueFloat = Float.parseFloat(String.valueOf(expectValue));
            return actualValueFloat < expectValueFloat;
        } else if (InternalOperatorLogicEnum.LESS_EQUAL_THEN.getName().equals(computeSymbol)) {
            float actualValueFloat = Float.parseFloat(String.valueOf(actualValue));
            float expectValueFloat = Float.parseFloat(String.valueOf(expectValue));
            return actualValueFloat <= expectValueFloat;
        } else if (InternalOperatorLogicEnum.CONTAINS.getName().equals(computeSymbol)) {
            return EngineStringUtils.objectContains(actualValue, expectValue);
        } else if (InternalOperatorLogicEnum.NOT_CONTAINS.getName().equals(computeSymbol)) {
            return !EngineStringUtils.objectContains(actualValue, expectValue);
        } else if (InternalOperatorLogicEnum.IN.getName().equals(computeSymbol)) {
            return EngineStringUtils.objectIn(actualValue, expectValue);
        } else if (InternalOperatorLogicEnum.NOT_IN.getName().equals(computeSymbol)) {
            return !EngineStringUtils.objectIn(actualValue, expectValue);
        } else if (InternalOperatorLogicEnum.STARTS_WITH.getName().equals(computeSymbol)) {
            return EngineStringUtils.objectStartsWith(actualValue, expectValue);
        } else if (InternalOperatorLogicEnum.NOT_STARTS_WITH.getName().equals(computeSymbol)) {
            return !EngineStringUtils.objectStartsWith(actualValue, expectValue);
        } else if (InternalOperatorLogicEnum.ENDS_WITH.getName().equals(computeSymbol)) {
            return EngineStringUtils.objectEndsWith(actualValue, expectValue);
        } else if (InternalOperatorLogicEnum.NOT_ENDS_WITH.getName().equals(computeSymbol)) {
            return !EngineStringUtils.objectEndsWith(actualValue, expectValue);
        } else if (InternalOperatorLogicEnum.REGEX.getName().equals(computeSymbol)) {
            return EngineStringUtils.objectRegexPatternMatcher(actualValue,expectValue);
        } else if (InternalOperatorLogicEnum.NOT_REGEX.getName().equals(computeSymbol)) {
            return !EngineStringUtils.objectRegexPatternMatcher(actualValue,expectValue);
        } else {
            return actualValue.equals(expectValue);
        }
    }

    public static void main(String[] args) {
        Object actualValue = "2223cc";
        Object expectValue = "\\d+";
        String symbol = "正则匹配";
        System.out.println(computeCaseCheck(actualValue, expectValue, symbol));
    }
}
