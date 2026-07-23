package cn.caijiajia.htestauto.operator;

import com.ql.util.express.Operator;

public class WithsOperator extends Operator {
    private static final long serialVersionUID = 1L;

    public WithsOperator() {
        this.name = "startsWith";
    }

    public WithsOperator(String name) {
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
            case "startsWith":
                return str.startsWith(target);
            case "not_startsWith":
                return !str.startsWith(target);
            case "endsWith":
                return str.endsWith(target);
            case "not_endsWith":
                return !str.endsWith(target);
        }
        throw new Exception("不支持的操作符: " + this.name);
    }
}