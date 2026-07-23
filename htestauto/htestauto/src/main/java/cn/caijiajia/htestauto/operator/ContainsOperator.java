package cn.caijiajia.htestauto.operator;

import com.ql.util.express.Operator;

public class ContainsOperator extends Operator {
    private static final long serialVersionUID = 1L;

    public ContainsOperator() {
        this.name = "contain";
    }

    public ContainsOperator(String name) {
        this.name = name;
    }

    @Override
    public Object executeInner(Object[] objects) throws Exception {
        if (objects.length != 2) {
            throw new Exception("操作符 " + this.name + " 需要两个参数");
        }
        String str = objects[0].toString();
        String target = objects[1].toString();

        if (this.name.equals("contain")) {
            return str.contains(target);
        } else if (this.name.equals("not_contain")) {
            return !str.contains(target);
        }
        throw new Exception("不支持的操作符: " + this.name);
    }
}