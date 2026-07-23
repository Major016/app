package cn.caijiajia.htestcoverage.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ChangedFileBo {
    private String mode;
    private String index;
    /**
     * 旧文件地址
     */
    private String aPath;
    /**
     * 新文件地址
     */
    private String bPath;
    /**
     * diff片段列表
     */
    private List<Section> sections;

    @Data
    public static class Section{
        /**
         * e.g.:@@ -0,0 +1,30 @@
         */
        public Integer startLineNum;
        public Integer changedLineCount;
        /**
         * +package cn.caijiajia.tdcore.common.dto;
         * +
         * +import lombok.AllArgsConstructor;
         * +import lombok.Builder;
         * +import lombok.Data;
         * +import lombok.NoArgsConstructor;
         * +
         * +import java.util.Map;
         * +
         * +/**
         * + * 租户配置支持
         * + *
         * + * @author caozhen
         * + * @date 2022/10/24 3:50 下午
         * + */
        public String content;

    }
}

