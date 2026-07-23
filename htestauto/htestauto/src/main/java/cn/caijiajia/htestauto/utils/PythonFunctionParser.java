package cn.caijiajia.htestauto.utils;

/**
 * @Author hanmei
 * @Description
 * @Date 2025/3/19 13:51
 **/
import org.apache.commons.lang.StringUtils;

import java.util.Collections;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.ArrayList;
import java.util.List;

public class PythonFunctionParser {

    public static void main(String[] args) {
        String pythonCode = "# -*- coding: UTF-8 -*-\n" +
                "from atBasicFun.mysqlLib import *\n" +
                "from atBasicFun import mysqlBasic\n" +
                "import time\n" +
                "from atBasicFun.requestLib import at_http_post_json, at_http_get\n" +
                "import json\n" +
                "import random\n" +
                "import ast\n" +
                "from atBasicFun import requestLib\n" +
                "import uuid\n" +
                "\n" +
                "def waitRepayResult(serial,status,interval=2,time_out=120):\n" +
                "    deductStatus = 'SELECT count(*) as cnt FROM repayengine.deduct_bill WHERE repay_apply_no=\\'%s\\' AND deduct_status=\\'%s\\';' % (serial,status)\n" +
                "    start_time = time.time() #执行开始时间\n" +
                "    end_time = start_time + time_out  #结束时间\n" +
                "    while time.time() < end_time: #未到达结束时间一直循环\n" +
                "        result = mysqlBasic.query_mysql_only_one_data('SIT_ALI', deductStatus, 'repayengine')\n" +
                "        time.sleep(interval) #休眠指定时间\n" +
                "        if result['cnt']==2:\n" +
                "            break\n" +
                "    else:\n" +
                "        return result['cnt']\n" +
                "    return result['cnt']\n" +
                "\n" +
                "def channelCredit(channel, apiName,reqParams):\n" +
                "    headers = {\"Content-Type\": \"application/json;charset=UTF-8\"}\n" +
                "    uri = 'http://channelcore.apps01.ali-bj-sit03.shuheo.net/channelcore/openapi/test/'+ channel +'/' + apiName\n" +
                "    jsonstr=reqParams\n" +
                "    response = at_http_post_json(uri, headers=headers, json=jsonstr)\n" +
                "    resp = response['resp']\n" +
                "    body_all = resp['body']\n" +
                "    return body_all\n" +
                "\n" +
                "#apiDXM绑卡\n" +
                "def channelBindCard():\n" +
                "    headers = {\"Content-Type\": \"application/json;charset=UTF-8\"}\n" +
                "    #payment绑卡发短信\n" +
                "    url = 'http://channelcore.apps01.ali-bj-sit03.shuheo.net/channelcore/openapi/test/DXM/tradeSms?r_c=DXM'\n" +
                "    jsonstr = {\"data\":{\"reqSn\":\"11111\",\"timestamp\":\"22222\",\"bizMsg\":{\"customerId\":202503091438001,\"smsType\":1,\"phone\":\"18738525500\",\"prcid\":\"420101199905164239\",\"bankcard\":\"6222023605477761792\",\"name\":\"邬建林\",\"ip\":\"11111111\"}}}\n" +
                "    response = at_http_post_json(url, headers=headers, json=jsonstr)\n" +
                "    resp = response['resp']\n" +
                "    body_all = json.loads(resp['body'])\n" +
                "    serialNo = body_all['data']['bizMsg']['serialNo']\n" +
                "    time.sleep(6)\n" +
                "    #payment绑卡签约\n" +
                "    url = 'http://channelcore.apps01.ali-bj-sit03.shuheo.net/channelcore/openapi/test/DXM/signingCard?r_c=DXM'\n" +
                "    jsonstr = '{\"data\": {\"reqSn\": \"11111\", \"timestamp\": \"22222\",\"bizMsg\": {\"customerId\": 202503091438001, \"phone\": \"18738525500\", \"prcid\": \"420101199905164239\",\"bankcard\": \"6222023605477761792\", \"name\": \"邬建林\",\"serialNo\": \"'+ serialNo+ '\", \"smsCode\": \"123456\"}}}'\n" +
                "    response = at_http_post_json(url, headers=headers, json=jsonstr)\n" +
                "    resp = response['resp']\n" +
                "    body_all = resp['body']\n" +
                "    time.sleep(2)\n" +
                "    #资方绑卡前先调用借款试算\n" +
                "    url = 'http://channelcore.apps01.ali-bj-sit03.shuheo.net/channelcore/openapi/test/DXM/dxmLendTrial?r_c=DXM'\n" +
                "    jsonstr = {\"data\":{\"reqSn\":\"11111\",\"timestamp\":\"22222\",\"bizMsg\":{\"customerId\":202503091438001,\"transactionId\":\"dxmtest202503091438001\",\"prcid\":\"420101199905164239\",\"principalAmount\":200000,\"loanTrialSheets\":[{\"repaymentMethod\":22,\"periods\":6}]}}}\n" +
                "    response = at_http_post_json(url, headers=headers, json=jsonstr)\n" +
                "    time.sleep(2)\n" +
                "    #资方绑卡发短信\n" +
                "    url = 'http://channelcore.apps01.ali-bj-sit03.shuheo.net/channelcore/openapi/test/DXM/tradeSms?r_c=DXM'\n" +
                "    jsonstr = {\"data\":{\"reqSn\":\"11111\",\"timestamp\":\"22222\",\"bizMsg\":{\"customerId\":202503091438001,\"smsType\":2,\"phone\":\"18738525500\",\"prcid\":\"420101199905164239\",\"bankcard\":\"6222023605477761792\",\"name\":\"邬建林\",\"ip\":\"11111111\"}}}\n" +
                "    response = at_http_post_json(url, headers=headers, json=jsonstr)\n" +
                "    resp = response['resp']\n" +
                "    body_all = json.loads(resp['body'])\n" +
                "    serialNo = body_all['data']['bizMsg']['serialNo']\n" +
                "    time.sleep(6)\n" +
                "    #资方绑卡签约\n" +
                "    url = 'http://channelcore.apps01.ali-bj-sit03.shuheo.net/channelcore/openapi/test/DXM/tradeSmsVerify?r_c=DXM'\n" +
                "    jsonstr = '{\"data\":{\"reqSn\":\"11111\",\"timestamp\":\"22222\",\"bizMsg\":{\"customerId\":202503091438001,\"smsType\":2,\"phone\":\"18738525500\",\"serialNo\":\"'+ serialNo + '\",\"smsCode\":\"123456\"}}}'\n" +
                "    response = at_http_post_json(url, headers=headers, json=jsonstr)\n" +
                "    resp = response['resp']\n" +
                "    body_all = resp['body']\n" +
                "    return  body_all\n" +
                "\n" +
                "#api查询银行卡\n" +
                "def channelQueryCard(channel, apiName,reqParams):\n" +
                "    headers = {\"Content-Type\": \"application/json;charset=UTF-8\"}\n" +
                "    uri = 'http://channelcore.apps01.ali-bj-sit03.shuheo.net/channelcore/openapi/test/'+ channel +'/' + apiName\n" +
                "    jsonstr=reqParams\n" +
                "    response = at_http_post_json(uri, headers=headers, json=jsonstr)\n" +
                "    resp = response['resp']\n" +
                "    body_all = json.loads(resp['body'])\n" +
                "    bankcard = body_all['data']['bizMsg']['bankcardList'][0]['bankcard']\n" +
                "    return bankcard\n" +
                "\n" +
                "#查询channelcore.bus_lend_order表借款中的订单\n" +
                "def queryWaitOrder(uid,channel,status):\n" +
                "    sql = 'select * from channelcore.bus_lend_order where uid=\\'%s\\' and channel=\\'%s\\' and loan_status in (\\'%s\\') ORDER BY created_at ASC LIMIT 0,1;' % (uid, channel,status)\n" +
                "    result = mysqlBasic.query_mysql_only_one_data('SIT_ALI', sql, 'channelcore')\n" +
                "    return result\n" +
                "\n" +
                "#生成随机流水号\n" +
                "def getUUID():\n" +
                "    return str(uuid.uuid1())\n" +
                "\n" +
                "#apiDXM借款\n" +
                "def dxmLendSubmit(uid):\n" +
                "    headers = {\"Content-Type\": \"application/json;charset=UTF-8\"}\n" +
                "    if uid == '81815a86-01a2-4d71-98a4-e6e7b03e7ed4':\n" +
                "        # 借款自动化uid发起借款\n" +
                "        url = 'http://channelcore.apps01.ali-bj-sit03.shuheo.net/channelcore/openapi/test/DXM/lendSubmit?r_c=DXM'\n" +
                "        jsonstr = '{\"data\":{\"reqSn\":\"' + getUUID() + '\",\"timestamp\":\"1692778536216\",\"bizMsg\":{\"loanOrderId\":\"' + getUUID() + '\",\"transactionId\":\"dxmtest202503141628001\",\"customerId\":202503141628001,\"principalAmount\":100000,\"periods\":6,\"repaymentMethod\":22,\"sessionId\":\"' + getUUID() + '\",\"payBankcardInfo\":{\"bankcard\":\"6222023605477761793\",\"bankName\":\"工商银行\",\"name\":\"乐益冉\"},\"basicInfo\":{\"customerId\":202503141628001,\"prcid\":\"420101199508153317\",\"bankcard\":\"6222023605477761793\",\"name\":\"乐益冉\",\"phone\":\"18738525488\"},\"expanding\":{\"idpicture0\":\"4A4C0FB91E3CFD550FC421642F302FDD\",\"idpicture1\":\"BAC9BC0D10CEFA709339953A0D4C2189\",\"livingPhoto\":\"A211428A01EE05E33F9A01105B2E6933\",\"certTypeF\":\"身份证\",\"ocrExpdate\":\"20300405\",\"userOcrSignDateNew\":\"20100405\",\"userOcrAddressNew\":\"江苏省宿迁市宿豫区浦东国际花园南79111\",\"userOcrSignOrgNew\":\"南京市公安局江宁分局79\",\"dcOCREthnicity\":\"汉\",\"sexF\":\"1\",\"nationalityF\":\"CHN\",\"unionLoanUsed\":\"01\",\"contactPhone\":\"13718888888\",\"contactName\":\"张三1\",\"contactRalation\":\"父亲\",\"userSecondContactPhone\":\"13718888888\",\"userSecondContactName\":\"李四1\",\"userSecondContactRelation\":\"03\",\"userHomeAddress\":\"江苏省宿迁市宿豫区浦东国际花园南02\",\"customerCompanyName\":\"度小满科技有限公司02\",\"companyDetailAddress\":\"湖南省长沙市雨花区时代阳光大道中航城47栋900111111\",\"careerType\":\"03\",\"userHighestEducation\":\"05\",\"userMarriageStatus\":\"01\"}}}}'\n" +
                "        response = at_http_post_json(url, headers=headers, json=jsonstr)\n" +
                "        resp = response['resp']\n" +
                "        body_all = json.loads(resp['body'])\n" +
                "    else:\n" +
                "        #还款自动化uid发起借款\n" +
                "        url = 'http://channelcore.apps01.ali-bj-sit03.shuheo.net/channelcore/openapi/test/DXM/lendSubmit?r_c=DXM'\n" +
                "        jsonstr = '{\"data\":{\"reqSn\":\"' + getUUID() + '\",\"timestamp\":\"1692778536216\",\"bizMsg\":{\"loanOrderId\":\"' + getUUID() + '\",\"transactionId\":\"dxmtest202503171658001\",\"customerId\":202503171658001,\"principalAmount\":100000,\"periods\":6,\"repaymentMethod\":22,\"sessionId\":\"' + getUUID() + '\",\"payBankcardInfo\":{\"bankcard\":\"6222023605477761794\",\"bankName\":\"工商银行\",\"name\":\"顾淑华\"},\"basicInfo\":{\"customerId\":202503171658001,\"prcid\":\"420101198902179940\",\"bankcard\":\"6222023605477761794\",\"name\":\"顾淑华\",\"phone\":\"18738525502\"},\"expanding\":{\"idpicture0\":\"4A4C0FB91E3CFD550FC421642F302FDD\",\"idpicture1\":\"BAC9BC0D10CEFA709339953A0D4C2189\",\"livingPhoto\":\"A211428A01EE05E33F9A01105B2E6933\",\"certTypeF\":\"身份证\",\"ocrExpdate\":\"20300405\",\"userOcrSignDateNew\":\"20100405\",\"userOcrAddressNew\":\"江苏省宿迁市宿豫区浦东国际花园南79111\",\"userOcrSignOrgNew\":\"南京市公安局江宁分局79\",\"dcOCREthnicity\":\"汉\",\"sexF\":\"1\",\"nationalityF\":\"CHN\",\"unionLoanUsed\":\"01\",\"contactPhone\":\"13718888888\",\"contactName\":\"张三1\",\"contactRalation\":\"父亲\",\"userSecondContactPhone\":\"13718888888\",\"userSecondContactName\":\"李四1\",\"userSecondContactRelation\":\"03\",\"userHomeAddress\":\"江苏省宿迁市宿豫区浦东国际花园南02\",\"customerCompanyName\":\"度小满科技有限公司02\",\"companyDetailAddress\":\"湖南省长沙市雨花区时代阳光大道中航城47栋900111111\",\"careerType\":\"03\",\"userHighestEducation\":\"05\",\"userMarriageStatus\":\"01\"}}}}'\n" +
                "        response = at_http_post_json(url, headers=headers, json=jsonstr)\n" +
                "        resp = response['resp']\n" +
                "        body_all = json.loads(resp['body'])\n" +
                "    return body_all\n" +
                "\n" +
                "#api借款订单在资金表插入分期计划并修改状态为成功，使最终放款成功\n" +
                "def apiModifyOrderStaus(uid,channel,status):\n" +
                "    headers = {\"Content-Type\": \"application/json;charset=UTF-8\"}\n" +
                "    url='http://172.19.9.167:5900/tradetools/apiOrderLend'\n" +
                "    jsonstr='{\"orderNo\": \"'+queryWaitOrder(uid,channel,status)['order_no']+'\",\"lendStatus\": \"S\"}'\n" +
                "    response = at_http_post_json(url, headers=headers, json=jsonstr)\n" +
                "    resp = response['resp']\n" +
                "    body_all = json.loads(resp['body'])\n" +
                "    return  body_all\n" +
                "\n" +
                "#apiDxm还款\n" +
                "def dxmRepaySubmit(channel,uid,status):\n" +
                "    headers = {\"Content-Type\": \"application/json;charset=UTF-8\"}\n" +
                "    if uid == '81815a86-01a2-4d71-98a4-e6e7b03e7ed4':\n" +
                "        # 自动化借款uid发起还款\n" +
                "        url = 'http://channelcore.apps01.ali-bj-sit03.shuheo.net/channelcore/openapi/test/DXM/repaySubmit?r_c=DXM'\n" +
                "        jsonstr = '{\"data\":{\"reqSn\":\"11111\",\"timestamp\":\"1741932137000\",\"bizMsg\":{\"repayOrderId\":\"' + getUUID() + '\",\"instLoanId\":\"' + queryWaitOrder(uid, channel, status)['serial'] + '\",\"customerId\":202503141628001,\"repaymentType\":1,\"realRepaymentAmount\":112512,\"serialNo\":\"111111\",\"period\":1,\"bankcardInfo\":{\"bankcard\":\"6222023605477761793\",\"bankName\":\"工商银行\",\"name\":\"乐益冉\"}}}}'\n" +
                "        response = at_http_post_json(url, headers=headers, json=jsonstr)\n" +
                "        resp = response['resp']\n" +
                "        body_all = json.loads(resp['body'])\n" +
                "    else:\n" +
                "        #自动化还款uid发起还款\n" +
                "        url = 'http://channelcore.apps01.ali-bj-sit03.shuheo.net/channelcore/openapi/test/DXM/repaySubmit?r_c=DXM'\n" +
                "        jsonstr = '{\"data\":{\"reqSn\":\"11111\",\"timestamp\":\"1741932137000\",\"bizMsg\":{\"repayOrderId\":\"' + getUUID() + '\",\"instLoanId\":\"' + queryWaitOrder(uid, channel, status)['serial'] + '\",\"customerId\":202503171658001,\"repaymentType\":1,\"realRepaymentAmount\":112512,\"serialNo\":\"111111\",\"period\":1,\"bankcardInfo\":{\"bankcard\":\"6222023605477761794\",\"bankName\":\"工商银行\",\"name\":\"顾淑华\"}}}}'\n" +
                "        response = at_http_post_json(url, headers=headers, json=jsonstr)\n" +
                "        resp = response['resp']\n" +
                "        body_all = json.loads(resp['body'])\n" +
                "    return body_all";

        String pythonCode1 = "function contains_js(main_string, sub_string){\n" +
                "\t/*\n" +
                "    判断字符串sub_string是否包含在字符串main_string中\n" +
                "\n" +
                "    参数:\n" +
                "    main_string (str): 被检查的主字符串\n" +
                "    sub_string (str): 需要检查的子字符串\n" +
                "\n" +
                "    返回:\n" +
                "    bool: 如果sub_string是main_string的子串则返回True，否则返回False\n" +
                "    */\n" +
                "\t// return main_string.includes(sub_string)\n" +
                "\tindex = main_string.indexOf(sub_string)\n" +
                "\tif(index == -1){\n" +
                "\t\treturn false\n" +
                "\t}\n" +
                "\treturn true\n" +
                "}\n" +
                "\n" +
                "function getArrayDataSize(array_string){\n" +
                "\t/*\n" +
                "    获取array的大小\n" +
                "\n" +
                "    参数:\n" +
                "    array_string (str): JSONArray字符串\n" +
                "\n" +
                "    返回:\n" +
                "    number: 返回JSONArray的size\n" +
                "    */\n" +
                "\tvar jsonValue = JSON.parse(array_string);\n" +
                "\tif (jsonValue && jsonValue.length >=0) {\n" +
                "\t\treturn jsonValue.length\n" +
                "\t} else {\n" +
                "\t\tconsole.log(\"解析异常\")\n" +
                "\t}\n" +
                "}\n" +
                "\n" +
                "function formatDateTime(datetime_str, format_str){\n" +
                "\t/*\n" +
                "    获取array的大小\n" +
                "\n" +
                "    参数:\n" +
                "    array_string (str): JSONArray字符串\n" +
                "\n" +
                "    返回:\n" +
                "    number: 返回JSONArray的size\n" +
                "    */\n" +
                "\tDate.prototype.Format = function(fmt) {\n" +
                "\t\tvar o = {\n" +
                "\t\t\t\"M+\": this.getMonth() + 1, //月份 \n" +
                "\t\t\t\"d+\": this.getDate(), //日 \n" +
                "\t\t\t\"h+\": this.getHours(), //小时 \n" +
                "\t\t\t\"m+\": this.getMinutes(), //分 \n" +
                "\t\t\t\"s+\": this.getSeconds(), //秒 \n" +
                "\t\t\t\"q+\": Math.floor((this.getMonth() + 3) / 3), //季度 \n" +
                "\t\t\t\"S\": this.getMilliseconds() //毫秒 \n" +
                "\t\t};\n" +
                "\t\tif (/(y+)/.test(format_str)) {\n" +
                "\t\t\tformat_str = format_str.replace(RegExp.$1, (this.getFullYear() + \"\").substr(4 - RegExp.$1.length))\n" +
                "\t\t}\n" +
                "\t\tfor (var k in o) {\n" +
                "\t\t\tif (new RegExp(\"(\" + k + \")\").test(format_str)) {\n" +
                "\t\t\t\tformat_str = format_str.replace(RegExp.$1, (RegExp.$1.length == 1) ? (o[k]) : ((\"00\" + o[k]).substr((\"\" + o[k]).length)))\n" +
                "\t\t\t}\n" +
                "\t\t}\n" +
                "\t\treturn format_str;\n" +
                "\t}\n" +
                "\tif (datetime_str == \"now\") {\n" +
                "\t\treturn new Date().Format(format_str);\n" +
                "\t}else{\n" +
                "\t\treturn new Date(datetime_str).Format(format_str);\n" +
                "\t}\n" +
                "}";

        List<FunctionInfo> functions = parsePythonFunctions(pythonCode);
        List<FunctionInfo> functions1 = parseJsFunctions(pythonCode1);

        // 输出解析结果
        for (FunctionInfo function : functions) {
            System.out.println("Function Name: " + function.getName());
            System.out.println("Function Body:\n" + function.getBody());
            System.out.println();
        }
    }

    public static List<FunctionInfo> parsePythonFunctions(String funcScript, String codeType) {

        if("Python".equals(codeType)){
            return parsePythonFunctions(funcScript);
        }else if ("JavaScript".equals(codeType)){
            return parseJsFunctions(funcScript);
        }else{
            return Collections.emptyList();
        }
    }

    /**
     * 解析Python代码中的函数名和完整的函数体
     *
     * @param code Python代码
     * @return 包含函数名和函数体的列表
     */
    public static List<FunctionInfo> parsePythonFunctions(String code) {
        List<FunctionInfo> functions = new ArrayList<>();

        // 正则表达式匹配函数定义和函数体

        String regex = "(?m)^def\\s+\\w+\\s*\\([^)]*\\):\\s*(?:\\n(?:\\s{4}.*|\\s*#.*)*)";
        //String regey = "(?m)^def\\s+\\w+\\s*\\(([^)]*)\\)\\s*(?:→\\s*[^:]+)?\\s*";


        Pattern pattern = Pattern.compile(regex, Pattern.MULTILINE);
        Matcher matcher = pattern.matcher(code);

        while (matcher.find()) {
            String functionBody = matcher.group(0); // 完整的函数体
            String functionName = extractFunctionName(functionBody); // 提取函数名
            functions.add(new FunctionInfo(functionName, functionBody.trim()));
        }

        return functions;
    }

    /**
     * 从函数体中提取函数名
     *
     * @param functionBody 完整的函数体
     * @return 函数名
     */
    private static String extractFunctionName(String functionBody) {
        // 正则表达式匹配函数名
        String regex = "def\\s+(\\w+)\\s*\\(";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(functionBody);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }

    /**
     * 解析Python代码中的函数名和完整的函数体
     *
     * @param code Python代码
     * @return 包含函数名和函数体的列表
     */
    public static List<FunctionInfo> parseJsFunctions(String code) {
        List<FunctionInfo> functions = new ArrayList<>();

        // 正则表达式匹配函数定义和函数体

        //String regex = "function\\s+(\\w+)\\s*\\([^)]*\\)\\s*\\{([^}]*)\\}";
//        String regex = "function\\s+\\w+\\s*\\([^)]*\\)\\s*\\{([^{}]*(?:\\{[^{}]*\\}[^{}]*)*)\\}";
//        Pattern pattern = Pattern.compile(regex, Pattern.MULTILINE);
//        Matcher matcher = pattern.matcher(code);
//
//        while (matcher.find()) {
//            String functionBody = matcher.group(0); // 完整的函数体
//            String functionName = extractJsFunctionName(functionBody); // 提取函数名
//
//            functions.add(new FunctionInfo(functionName, functionBody));
//        }

        String[] functionS = code.split("function ");

        for (String s : functionS) {
            if (StringUtils.isNotBlank(s)) {
                String functionBody = "function "+s; // 完整的函数体
                String functionName = extractJsFunctionName(functionBody); // 提取函数名
                functions.add(new FunctionInfo(functionName, functionBody));
            }
        }

        return functions;

    }

    private static String extractJsFunctionName(String functionBody) {
        // 正则表达式匹配函数名
        String regex = "function\\s+(\\w+)\\s*\\(";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(functionBody);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }


    /**
     * 用于存储函数名和函数体的类
     */
    public static class FunctionInfo {
        private final String name;
        private final String body;

        public FunctionInfo(String name, String body) {
            this.name = name;
            this.body = body;
        }

        public String getName() {
            return name;
        }

        public String getBody() {
            return body;
        }
    }
}
