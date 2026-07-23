package cn.caijiajia.htestcoverage.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

import java.io.File;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ClassIncrementalBo {
    Boolean status;
    String className;
    Integer totalLines = 0;
    Integer totalChanges = 0;
    Integer effectChanges = 0;
    Integer coveredChanges = 0;
    Integer missedChanges = 0;
    Integer coveredRate = 0;
    File sourceHtml;
    String incrementalHtml;
}
