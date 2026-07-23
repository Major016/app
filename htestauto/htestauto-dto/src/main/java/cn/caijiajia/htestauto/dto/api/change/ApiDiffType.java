package cn.caijiajia.htestauto.dto.api.change;

import lombok.Getter;

import java.util.HashSet;
import java.util.Set;


/**
 * 对比差异类型
 */
@Getter
public enum ApiDiffType {

    // 与正式版对比
    /**
     * 新增
     */
    ADD("新增API"),
    /**
     * 删除
     */
    DEL("下线API"),
//    /**
//     * 将废弃
//     */
//    DEPRECATED("将废弃"),
    /**
     * 破坏性变更
     */
    BREAKING("破坏性变更"),
    /**
     * 非破坏性变更
     */
    NON_BREAKING("兼容性变更"),


    /**
     * 编码与设计不一致, 设计阶段专用
     */
    CODE_DS_DIFF("编码与设计不一致");

    ApiDiffType(String desc) {
        this.desc = desc;
    }

    private String desc;

    public static Set<ApiDiffType> getDesignChangeTypes() {
        Set<ApiDiffType> needChangeTypes = new HashSet<>();
        needChangeTypes.add(BREAKING);
        needChangeTypes.add(NON_BREAKING);
        return needChangeTypes;

    }

}
