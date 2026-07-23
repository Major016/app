package cn.caijiajia.htestauto.operator;

import com.ql.util.express.Operator;

import java.util.Arrays;
import java.util.List;

public class InsOperator extends Operator {
    private static final long serialVersionUID = 1L;

    public InsOperator() {
        this.name = "ins";
    }

    public InsOperator(String name) {
        this.name = name;
    }

    @Override
    public Object executeInner(Object[] objects) throws Exception {
        if (objects.length != 2) {
            throw new Exception("操作符 " + this.name + " 需要两个参数");
        }
        String str = objects[0].toString();
        String target = objects[1].toString();

        switch (this.name) {
            case "ins":
                // 判断str是否在target列表中
                List<String> list = Arrays.asList(target.split(","));
                return list.contains(str);
            case "not_ins":
                // 判断str是否在target列表中
                List<String> list2 = Arrays.asList(target.split(","));
                return !list2.contains(str);
        }
        throw new Exception("不支持的操作符: " + this.name);
    }
}