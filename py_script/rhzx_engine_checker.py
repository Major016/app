import requests
import json
import math

# 基础配置


# 预定义的字典数据
# 人行征信参数
rhzx_info_dic = {
	"crt2_crt2_p_declarativeinfor": {
		"addDate": {},
		"declarations": {},
		"declarationsType": {},
		"statementContent": {}
	},
	"crt2_crt2_p_postpaymentbusiness": {
		"businessOpeningDate": {},
		"businessType": {},
		"currentArrearsAmount": {},
		"currentPaymentStatus": {},
		"organizationName": {},
		"paymentAccountType": {},
		"paymentRecord": {},
		"yearOfAccount": {}
	},
	"crt2_p_accfund": {
		"area": {},
		"comPercent": {},
		"firstMonth": {},
		"getTime": {},
		"organname": {},
		"ownPercent": {},
		"pay": {},
		"registerDate": {},
		"state": {},
		"toMonth": {}
	},
	"crt2_p_accfunddeclinfor": {
		"addDate": {},
		"declarations": {},
		"declarationsType": {},
		"statementContent": {}
	},
	"crt2_p_acyclicloan": {
		"accountNumber": {},
		"averageRepayment": {},
		"balance": {},
		"managementAgency": {},
		"totalLoan": {}
	},
	"crt2_p_adminaward": {
		"beginDate": {},
		"content": {},
		"endDate": {},
		"organname": {}
	},
	"crt2_p_adminawarddeclinfo": {
		"addDate": {},
		"declarations": {},
		"declarationsType": {},
		"statementContent": {}
	},
	"crt2_p_adminpunishdeclinfor": {
		"declarationsType": {}
	},
	"crt2_p_adminpunishment": {
		"beginDate": {},
		"content": {},
		"endDate": {},
		"money": {},
		"organname": {},
		"result": {}
	},
	"crt2_p_arrears": {
		"amountOfArrears": {},
		"arrearsAccount": {},
		"postPaymentBusiness": {},
		"typeOfPaymentBusiness": {}
	},
	"crt2_p_baddebt": {
		"accountNumber": {},
		"accountNumber3": {},
		"balance": {},
		"businessType3": {},
		"businessTypeNumber3": {},
		"maximumOverdue": {},
		"monthNumber": {},
		"theLongestOverdue": {}
	},
	"crt2_p_civiljudgement": {
		"caseReason": {},
		"caseResult": {},
		"caseValidatedate": {},
		"closedType": {},
		"court": {},
		"registerDate": {},
		"suitObject": {},
		"suitObjectMoney": {}
	},
	"crt2_p_civiljudgementdeclInfo": {
		"declarationsType": {}
	},
	"crt2_p_civiljudgementdeclinfo": {
		"addDate": {},
		"declarations": {},
		"statementContent": {}
	},
	"crt2_p_competence": {
		"area": {},
		"awardDate": {},
		"competencyName": {},
		"endDate": {},
		"grade": {},
		"organname": {},
		"revokeDate": {}
	},
	"crt2_p_competencedeclinfo": {
		"addDate": {},
		"declarations": {},
		"declarationsType": {},
		"statementContent": {}
	},
	"crt2_p_creditagreement": {
		"amountUsed": {},
		"businessManagement": {},
		"businessManagementType": {},
		"creditAgreementMark": {},
		"creditAgreementNumber": {},
		"creditAgreementStatus": {},
		"creditLimit": {},
		"creditLimitNumber": {},
		"creditLine": {},
		"creditLineUsage": {},
		"currency": {},
		"effectiveDate": {},
		"expirationDate": {}
	},
	"crt2_p_creditdeclarativeoinfo": {
		"addDate": {},
		"declarations": {},
		"declarationsType": {},
		"statementContent": {}
	},
	"crt2_p_credittransaction": {
		"accountNumber": {},
		"businessClass": {},
		"businessType": {},
		"businessTypeNumber": {},
		"firstBusiness": {},
		"totalAccountNumber": {}
	},
	"crt2_p_debitcard": {
		"accountNumber": {},
		"amountUsed": {},
		"averageRepayment": {},
		"highestCredit": {},
		"managementAgency": {},
		"minimumCredit": {},
		"totalCredit": {}
	},
	"crt2_p_essentialinformation": {
		"accLmt": {},
		"accLmtRatio": {},
		"accountIdentification": {},
		"accountNumber": {},
		"accountType": {},
		"avgAmt": {},
		"avgAmtRatio": {},
		"blc": {},
		"businessCode": {},
		"businessInstitutions": {},
		"businessTypes": {},
		"commonBorrowingMark": {},
		"creditAgreementNumbers": {},
		"creditLineOfAccount": {},
		"currency": {},
		"eduLevel": {},
		"eduRate": {},
		"eduRateLabel": {},
		"expirationDate": {},
		"expireToNow": {},
		"filterRangeSum": {},
		"guaranteeMethod": {},
		"isMaxTimeAfterExpire": {},
		"isMinTimeAfterExpire": {},
		"isXXHB": {},
		"issuanceDate": {},
		"loanAmount": {},
		"loanAmount2": {},
		"loanAmount3": {},
		"loanAmt": {},
		"loanIssuance": {},
		"maxAmt": {},
		"monthPayActAmt": {},
		"monthPayAmt": {},
		"oriPrice": {},
		"price": {},
		"recent12Month": {},
		"recent18Month": {},
		"recent24Month": {},
		"recent6Month": {},
		"repaymentFrequency": {},
		"repaymentMethod": {},
		"repaymentPeriod": {},
		"repaymentState": {},
		"sharedCreditLine": {},
		"limitAmt=": {}
	},
	"crt2_p_forceexecution": {
		"alreadyEnforceObject": {},
		"alreadyEnforceObjectMoney": {},
		"caseReason": {},
		"caseState": {},
		"closedDate": {},
		"closedType": {},
		"court": {},
		"enforceObject": {},
		"enforceObjectMoney": {},
		"registerDate": {}
	},
	"crt2_p_forceexecutiondeclinfo": {
		"addDate": {},
		"declarations": {},
		"declarationsType": {},
		"statementContent": {}
	},
	"crt2_p_identification": {
		"antiFraudSign": {},
		"antiFraudTelephone": {},
		"certNo": {},
		"certType": {},
		"closingDate": {},
		"dissentingAnnotation": {},
		"effectiveDate": {},
		"name": {},
		"queryOrg": {},
		"reasonCode": {},
		"reportCreateTime": {},
		"reportSN": {}
	},
	"crt2_p_identity": {
		"birthday": {},
		"eduDegree": {},
		"eduLevel": {},
		"email": {},
		"employmentStatus": {},
		"gender": {},
		"householdAddress": {},
		"nationality": {},
		"postAddress": {}
	},
	"crt2_p_largeamountspecial": {
		"amountUsed": {},
		"effectiveDate": {},
		"expirationDate": {},
		"installmentQuota": {},
		"stagingPenNumber": {}
	},
	"crt2_p_lastfiveyears": {
		"accountNumber": {},
		"actRepayAmount": {},
		"actRepayAmountRate": {},
		"aggProgress": {},
		"beginningYear": {},
		"endYear": {},
		"hisOvd": {},
		"mom": {},
		"month": {},
		"monthRange": {},
		"processedBalance": {},
		"repaymentState": {},
		"repaymentStateLevel": {},
		"termIndex": {},
		"toRepayAmount": {},
		"totalOverdue": {},
		"totalOverdue2": {},
		"totalOverdueRate": {},
		"totalProgress": {}
	},
	"crt2_p_lastmonthly": {
		"accountNumber": {},
		"accountState": {},
		"amountOfUse": {},
		"amountUsed": {},
		"averageOverdraftBalance": {},
		"averageUsageQuota": {},
		"balance": {},
		"balance2": {},
		"classification": {},
		"currentOverduePeriod": {},
		"currentOverdueTotal": {},
		"dateOfReport": {},
		"lastRepaymentDate": {},
		"month": {},
		"overdraftBalance": {},
		"overdraftDay": {},
		"overdue31To60Amount": {},
		"overdue61To90Amount": {},
		"overdue91To180Amount": {},
		"overdueOver180Amount": {},
		"overdueOver180Amount2": {},
		"reimbursement": {},
		"reimbursement2": {},
		"remainingRepayment": {},
		"remainingRepaymentToNow": {},
		"repayments": {},
		"settlementDay": {},
		"stagingBalance": {},
		"usedHighestAmount": {}
	},
	"crt2_p_lastquery": {
		"lastQueryCode": {},
		"lastQueryDate": {},
		"lastQueryOrganizationType": {},
		"lastQueryReason": {}
	},
	"crt2_p_lasttwentyfourmonth": {
		"accountNumber": {},
		"beginningYear": {},
		"endYear": {},
		"month": {},
		"repaymentState": {}
	},
	"crt2_p_latest60monthrepaymentstate": {
		"latestTermIndex": {},
		"loanType": {},
		"maxRepaymentState": {},
		"month": {},
		"overdueMonth": {},
		"repaymentState": {}
	},
	"crt2_p_otherannotations": {
		"addDate": {},
		"declarationTypeNumber": {},
		"declarations": {},
		"declarationsType": {},
		"objectIdentification": {},
		"objectType": {}
	},
	"crt2_p_otherdocuments": {
		"documentType": {},
		"identificationNumber": {},
		"identityIdentification": {}
	},
	"crt2_p_phone": {
		"getTime": {},
		"mobile": {},
		"numberMobile": {}
	},
	"crt2_p_postpaymentbusiness": {
		"addDate": {},
		"declarations": {},
		"declarationsType": {},
		"statementContent": {}
	},
	"crt2_p_professional": {
		"duty": {},
		"employer": {},
		"employerAddress": {},
		"getTime": {},
		"industry": {},
		"occupation": {},
		"startYear": {},
		"title": {},
		"unitProperties": {},
		"workStatus": {},
		"workTelephone": {}
	},
	"crt2_p_publicinformation": {
		"amountInvolved": {},
		"publicInformation": {},
		"recordNumber": {},
		"typeOfPublicInformation": {}
	},
	"crt2_p_queryrecord": {
		"inquiringOrganization": {},
		"inquiringOrganizationType": {},
		"inquiryCause": {},
		"maxDayDiff": {},
		"monthDiff": {},
		"queryDate": {}
	},
	"crt2_p_queryrecordsummary": {
		"creditCardApproval": {},
		"creditCardApprovalNumber": {},
		"enquiryAfterLoanManagement": {},
		"guaranteeQualificationExamination": {},
		"iqueryTimes": {},
		"loanApproval": {},
		"loanApprovalNumber": {},
		"specialMerchantEnquiries": {}
	},
	"crt2_p_recourse": {
		"accountNumber": {},
		"balance": {},
		"balanceOfBalance": {},
		"businessType": {},
		"businessTypeNumber1": {},
		"totalAccountNumber1": {}
	},
	"crt2_p_relrepayliabilities": {
		"accountType": {},
		"balance": {},
		"businessManagement": {},
		"businessManagementType": {},
		"businessTypes": {},
		"currency": {},
		"dateOfReport": {},
		"expirationDate": {},
		"fiveLevelClassification": {},
		"guaranteeNumber": {},
		"issuanceDate": {},
		"overdueMonths": {},
		"principalBorrowerStatus": {},
		"relateRepayAmount": {},
		"repaymentLimit": {},
		"repaymentState": {},
		"repaymentType": {}
	},
	"crt2_p_residence": {
		"address": {},
		"addressUpdateDateDiff": {},
		"city": {},
		"cityUpdateDateDiff": {},
		"cityUpdateDateDiffFix": {},
		"getTime": {},
		"homePhone": {},
		"maxGetTime": {},
		"minGetTime": {},
		"residenceType": {},
		"rptEndDateDaysDiff": {}
	},
	"crt2_p_revolvingloan": {
		"accountNumber": {},
		"averageRepayment": {},
		"balance": {},
		"managementAgency": {},
		"totalCredit": {}
	},
	"crt2_p_revolvingloanaccount": {
		"totalCredit": {}
	},
	"crt2_p_salvation": {
		"area": {},
		"getTime": {},
		"money": {},
		"organname": {},
		"passDate": {},
		"personnelType": {},
		"registerDate": {}
	},
	"crt2_p_salvationdeclinfo": {
		"addDate": {},
		"declarations": {},
		"declarationsType": {},
		"statementContent": {}
	},
	"crt2_p_sch_repay": {
		"account": {},
		"actualAmount": {},
		"endDate": {},
		"historyLatestDays": {},
		"interestPayable": {},
		"loanAmount": {},
		"neighbourDelta": {},
		"neighbourType": {},
		"openDate": {},
		"ovdAmount": {},
		"principalAmount": {},
		"schDate": {},
		"settlementDay": {},
		"totalAmountPayable": {},
		"yearMonth": {}
	},
	"crt2_p_score": {
		"digitalInterpretation": {},
		"fractionalExplanationNumber": {},
		"pC010D01": {},
		"relativePosition": {}
	},
	"crt2_p_semicreditcard": {
		"accountNumber": {},
		"amountUsed": {},
		"averageRepayment": {},
		"balance": {},
		"borrowerIdentityCategory": {},
		"cardIssuer": {},
		"highestCredit": {},
		"minimumCredit": {},
		"relatedRepayment": {},
		"repaymentLiabilityLimit": {},
		"repaymentResponsibility": {},
		"totalCredit": {}
	},
	"crt2_p_specialevents": {
		"specialEventDescription": {},
		"specialEventType": {},
		"specialEventsMonth": {}
	},
	"crt2_p_specialtransaction": {
		"expirationDate": {},
		"specialTransactionAmount": {},
		"specialTransactionDate": {},
		"specialTransactionDetails": {},
		"specialTransactionNumber": {},
		"specialTransactionType": {}
	},
	"crt2_p_spouse": {
		"certno": {},
		"certtype": {},
		"employer": {},
		"maritalStatus": {},
		"name": {},
		"telephoneNo": {}
	},
	"crt2_p_taxarrear": {
		"organname": {},
		"revenuedate": {},
		"taxArreaAmount": {}
	},
	"crt2_p_taxarreardeclinfo": {
		"addDate": {},
		"declarations": {},
		"declarationsType": {},
		"statementContent": {}
	},
	"crt2_p_thelatestperformance": {
		"accountNumber": {},
		"accountState": {},
		"accountState2": {},
		"balance": {},
		"classification": {},
		"classificationNo": {},
		"closingDate": {},
		"dateOfReport": {},
		"lastRepaymentDate": {},
		"latestRepaymentAmount": {},
		"repay_amt": {},
		"repaymentState": {},
		"transferMonth": {}
	},
	"crt3_p_adminpunishdeclinfor": {
		"statementContent": {}
	},
	"crt3_p_creditDeclarativeInfo": {
		"statementContent": {}
	},
	"crt3_p_revolvingloanaccount": {
		"balance": {}
	},
	"crt4_p_adminpunishdeclinfor": {
		"addDate": {}
	},
	"crt4_p_creditDeclarativeInfo": {
		"addDate": {}
	},
	"crt4_p_revolvingloanaccount": {
		"averageRepayment": {}
	},
	"crt5_p_adminpunishdeclinfor": {
		"declarations": {}
	},
	"crt5_p_creditDeclarativeInfo": {
		"declarations": {}
	},
	"crt5_p_revolvingloanaccount": {
		"managementAgency": {}
	},
	"crt6_p_revolvingloanaccount": {
		"accountNumber": {}
	}
}

# 计算对函数
compute_object_dic = {
    "cal_avg": "",
    "cal_avg_af_group": "",
    "cal_avg_af_group_state": "",
    "cal_avg_af_grp_sum": "",
    "cal_avg_af_grp_sum_div": "",
    "cal_avg_nan": "",
    "cal_avg_with_card": "",
    "cal_avg2": "",
    "cal_avg6m_record_sum": "",
    "cal_conti_max": "",
    "cal_conti_normal_status": "",
    "cal_conti_overdue_max_status": "",
    "cal_conti_overdue_status": "",
    "cal_count": "",
    "cal_count_dist_with_multi": "",
    "cal_count_distinct": "",
    "cal_count_distinct_with_null": "",
    "cal_count_distinct2": "",
    "cal_count_nan": "",
    "cal_count_var": "",
    "cal_count_with_card": "",
    "cal_cum_bias": "",
    "cal_cum_bias_with_card": "",
    "cal_cum_cv": "",
    "cal_cum_cv_with_card": "",
    "cal_cum_sk": "",
    "cal_cum_sk_with_card": "",
    "cal_cum_trend": "",
    "cal_cum_trend_with_card": "",
    "cal_datediff_af_desc1": "",
    "cal_datediff_af_max": "",
    "cal_datediff_af_min": "",
    "cal_datediff_avg": "",
    "cal_datediff_max": "",
    "cal_datediff_min": "",
    "cal_datediff_std": "",
    "cal_datediff_sum": "",
    "cal_datediff_variance": "",
    "cal_div": "",
    "cal_div_without_zero": "",
    "cal_interval_day_max": "",
    "cal_interval_day_min": "",
    "cal_join_str": "",
    "cal_jxhj_fea_avg": "",
    "cal_jxhj_fea_cnt": "",
    "cal_jxhj_fea_max": "",
    "cal_jxhj_fea_min": "",
    "cal_jxhj_fea_sum": "",
    "cal_jxhj_yinghuan_fea_sum": "",
    "cal_last": "",
    "cal_latest": "",
    "cal_latest_af_grp_sum": "",
    "cal_latest_af_grp_sum_div": "",
    "cal_loanCard_conti_overdue_max_status": "",
    "cal_loanCard_conti_overdue_status": "",
    "cal_max": "",
    "cal_max_af_group": "",
    "cal_max_af_grp_cnt": "",
    "cal_sum_af_grp_max": "",
    "cal_max_af_grp_sum": "",
    "cal_max_af_grp_sum_div": "",
    "cal_max_nan": "",
    "cal_max_with_card": "",
    "cal_max2": "",
    "cal_min": "",
    "cal_min_af_group": "",
    "cal_min_af_group_keep_count_fill_0": "",
    "cal_min_af_group_neednot": "",
    "cal_min_af_grp_sum": "",
    "cal_min_af_grp_sum_div": "",
    "cal_min_nan": "",
    "cal_min_score": "",
    "cal_min_with_bus_sort": "",
    "cal_min_with_card": "",
    "cal_min_with_ge_zero": "",
    "cal_min2": "",
    "cal_monthdiff_af_desc1": "",
    "cal_monthdiff_af_max": "",
    "cal_monthdiff_max": "",
    "cal_monthdiff_min": "",
    "cal_oldest": "",
    "cal_repay_detail": "",
    "cal_repay_progress_avg": "",
    "cal_sta_max_count": "",
    "cal_sta_max_count_count": "",
    "cal_std": "",
    "cal_std_af_grp_sum": "",
    "cal_std_af_grp_sum_div": "",
    "cal_std_ddof": "",
    "cal_std_with_card": "",
    "cal_sum": "",
    "cal_sum_af_grp_sum": "",
    "cal_sum_af_grp_sum_div": "",
    "cal_sum_after_distinct": "",
    "cal_sum_nan": "",
    "cal_sum_with_card": "",
    "cal_sum2": "",
    "cal_typ_cvt": "",
    "cal_typ_cvt_lower": "",
    "cal_variance": "",
    "cal_with_card": "",
    "cal_yeardiff_max": "",
    "conti_max_count": "",
    "max_consecutive_nonzero_months": "",
    "neighbor_day_diff_avg": "",
    "open_conti_max_count": "",
    "open_neighbor_day_diff_avg": "",
    "query_conti_max_count": "",
    "query_neighbor_day_diff_avg": ""
}

# 时间范围函数
time_range_dic = {
    "fl_total": "",
    "dt_datediff_ge_day": "",
    "dt_datediff_gec_day": "",
    "dt_datediff_gt_day": "",
    "dt_datediff_le_day": "",
    "dt_datediff_lt_day": "",
    "dt_monthdiff_le_month": "",
    "dt_monthdiff_le_month_wrong_py": "",
    "dt_monthdiff_lt_month": "",
    "dt_timediff_ge_day": "",
    "dt_timediff_le_day": "",
    "dt_yeardiff_le_year": "",
    "dt_yeardiff_lt_year": ""
}

# 过滤条件函数
filter_condition_dic = {
	"FLOAT" : {
		"filter_range_sum" : "",
		"filter_range_sum_act_pay" : "",
		"fl_total" : "",
		"fl_eq" : "//${var} 等于(=) ${lit}",
		"fl_ne" : "//${var} 不等于(!=) ${lit}",
		"fl_in" : "//${var} 属于(in) ${arr_lit}",
		"fl_not_in" : "//${var} 不属于(not in) ${arr_lit}",
		"fl_not_null" : "//${var} 有值(is not null or empty)",
		"fl_null" : "//${var} 没值(is null or empty)",
		"fl_gt" : "//${var} 大于(>) ${lit}",
		"fl_lt" : "//${var} 小于(<) ${lit}",
		"fl_ge" : "//${var} 大于等于(>=) ${lit}",
		"fl_le" : "//${var} 小于等于(<=) ${lit}",
		"fl_between" : "//${var} 在范围内(>=v1 and <= v2) ${lit1} - ${lit2}",
		"fl_not_between" : "//${var} 在范围外(<v1 or >v2) ${lit1} - ${lit2}"
	},
	"INT" : {
		"filter_range_sum" : "",
		"filter_range_sum_act_pay" : "",
		"fl_total" : "",
		"fl_eq" : "//${var} 等于(=) ${lit}",
		"fl_ne" : "//${var} 不等于(!=) ${lit}",
		"fl_in" : "//${var} 属于(in) ${arr_lit}",
		"fl_not_in" : "//${var} 不属于(not in) ${arr_lit}",
		"fl_not_null" : "//${var} 有值(is not null or empty)",
		"fl_null" : "//${var} 没值(is null or empty)",
		"fl_gt" : "//${var} 大于(>) ${lit}",
		"fl_lt" : "//${var} 小于(<) ${lit}",
		"fl_ge" : "//${var} 大于等于(>=) ${lit}",
		"fl_le" : "//${var} 小于等于(<=) ${lit}",
		"fl_between" : "//${var} 在范围内(>=v1 and <= v2) ${lit1} - ${lit2}",
		"fl_not_between" : "//${var} 在范围外(<v1 or >v2) ${lit1} - ${lit2}"
	},
	"STRING" : {
		"fl_total" : "",
		"fl_pass_param" : "",
		"fl_eq" : "//${var} 等于(=) ${lit}",
		"fl_ne" : "//${var} 不等于(!=) ${lit}",
		"fl_in" : "//${var} 属于(in) ${arr_lit}",
		"fl_not_in" : "//${var} 不属于(not in) ${arr_lit}",
		"fl_not_null" : "//${var} 有值(is not null or empty)",
		"fl_null" : "//${var} 没值(is null or empty)",
		"fl_like" : "//${var} 包含(like) ${lit}",
		"fl_not_like" : "//${var} 不包含(not like) ${lit}",
		"filter_rc_range" : ""
	},
	"BOOLEAN" : {
		"fl_total" : "",
		"groovy" : "",
		"fl_not_null" : "//${var} 有值(is not null or empty)",
		"fl_null" : "//${var} 没值(is null or empty)",
		"fl_true" : "//${var} 为是(is true)",
		"fl_false" : "//${var} 为否(is false)"
	},
	"DATE" : {
		"fl_weekend" : "",
		"dt_datediff_le_day" : "",
		"dt_datediff_gt_day" : ""
	},
	"DATETIME" : {}
}

def post_query_request(token, instance_name, schema_name, sql):
	"""
	封装POST请求，用于查询生产环境数据
    :param token: token
    :param instance_name: 实例名
    :param schema_name: 数据库名
    :param sql: sql查询语句
    :return: sql单页查询结果
	"""
	headers = {"X-TOKEN": token}
	body = {
		"instanceName": instance_name,
		"schemaName": schema_name,
		"queryStatement": sql
	}
	try:
		url = 'http://moka.dmz.prod.caijj.net/midwareopr/firekylin/exec-query'
		response = requests.post(url, headers=headers, json=body, timeout=30)
		response.raise_for_status()
		return response.json()
	except requests.exceptions.RequestException as e:
		print(f"请求失败: {e}")
		return None


def get_query_request_records(token, instance_name, schema_name, count_sql, query_sql_template):
	"""
	根据总数和查询语句模板，分页获取所有记录
    :param token: token
    :param instance_name: 实例名
    :param schema_name: 数据库名
    :param count_sql: sql计数查询语句
    :param query_sql_template: sql结果查询语句模板
    :return: 所有页查询结果
	"""
	count_response = post_query_request(token, instance_name, schema_name, count_sql)
	if not count_response or count_response.get("queryStatus") != "SUCCESS":
		print("获取记录总数失败")
		return None

	row_count = count_response["result"][0]["row_count"]
	print(f"总记录数：{row_count}")
	query_pages = math.ceil(int(row_count) / 1000)
	all_records = []

	for i in range(query_pages):
		offset = i * 1000
		query_sql = query_sql_template.format(offset=offset)
		query_response = post_query_request(token, instance_name, schema_name, query_sql)
		if query_response and query_response.get("queryStatus") == "SUCCESS":
			all_records.extend(query_response["result"])
		else:
			print(f"分页查询第 {i + 1} 页失败")
			return None
	return all_records


def validate_express_context(record, rhzx_info_dic, compute_object_dic, time_range_dic, filter_condition_dic):
    """
    检查 express_context 字段的正确性
    """
    express_context = record.get("po.express_context")
    param_type = record.get("pd.param_type")

    try:
        data = json.loads(express_context)
    except json.JSONDecodeError:
        return f"featurestore.param_option 表达式定义非法: id {record['id']} 记录表达式定义不是合法的JSON, 表达式定义: {express_context}"

    express_type = record.get("po.express_type")

    if express_type == 'SINGLE':
        # 检查 templateCode
        template_code = data.get("templateCode")
        data_type = data.get("dataType").upper()
        if param_type == "COMPUTE_OBJECT" and template_code not in compute_object_dic:
            return f"featurestore.param_option 函数非法: id {record['po.id']} 记录使用的 {param_type} 函数 '{template_code}' 非法, 表达式定义: {express_context}"
        elif param_type == "TIME_RANGE" and template_code not in time_range_dic:
            return f"featurestore.param_option 函数非法: id {record['po.id']} 记录使用的 {param_type} 函数 '{template_code}' 非法, 表达式定义: {express_context}"
        elif param_type == "FILTER_CONDITION" and filter_condition_dic.get(data_type, {}).get(template_code) is None:
                return f"featurestore.param_option 函数非法: id {record['po.id']} 记录使用的 {param_type} 函数 '{template_code}' 非法或数据类型不匹配, 表达式定义: {express_context}"

        # 检查 placeholderMap 中的变量
        placeholder_map = data.get("placeholderMap", {})
        for key, value in placeholder_map.items():
            if key.startswith("var") and isinstance(value, str):
                parts = value.split('.')
                if len(parts) == 2:
                    table_name, field_name = parts
                    if table_name not in rhzx_info_dic:
                        return f"featurestore.param_option 函数参数非法: id {record['po.id']} 记录使用的 {param_type} 函数 '{template_code}' 的入参 {key} '{table_name}' 非法, 表达式定义: {express_context}"
                    if field_name not in rhzx_info_dic[table_name]:
                        return f"featurestore.param_option 函数参数非法: id {record['po.id']} 记录使用的 {param_type} 函数 '{template_code}' 的入参 {key} '{table_name}.{field_name}' 非法, 表达式定义: {express_context}"

    elif express_type == 'COMBO':
        filter_expr_list = data.get("filterExprList", [])
        for expr in filter_expr_list:
            template_code = expr.get("templateCode")
            data_type = expr.get("dataType").upper()
            if param_type == "COMPUTE_OBJECT" and template_code not in compute_object_dic: # 计算对象一般不会出现COMBO型表达式
                return f"featurestore.param_option 函数非法: id {record['po.id']} 记录使用的 {param_type} 函数 '{template_code}' 非法, 表达式定义: {express_context}"
            elif param_type == "TIME_RANGE" and template_code not in time_range_dic:
                return f"featurestore.param_option 函数非法: id {record['po.id']} 记录使用的 {param_type} 函数 '{template_code}' 非法, 表达式定义: {express_context}"
            elif param_type == "FILTER_CONDITION" and filter_condition_dic.get(data_type, {}).get(template_code) is None:
                return f"featurestore.param_option 函数非法: id {record['po.id']} 记录使用的 {param_type} 函数 '{template_code}' 非法或数据类型不匹配, 表达式定义: {express_context}"

            placeholder_map = expr.get("placeholderMap", {})
            for key, value in placeholder_map.items():
                if key.startswith("var") and isinstance(value, str):
                    parts = value.split('.')
                    if len(parts) == 2:
                        table_name, field_name = parts
                        if table_name not in rhzx_info_dic:
                            return f"featurestore.param_option 函数参数非法: id {record['po.id']} 记录使用的 {param_type} 函数 '{template_code}' 的入参 {key} '{table_name}' 非法, 表达式定义: {express_context}"
                        if field_name not in rhzx_info_dic[table_name]:
                            return f"featurestore.param_option 函数参数非法: id {record['po.id']} 记录使用的 {param_type} 函数 '{template_code}' 的入参 {key} '{table_name}.{field_name}' 非法, 表达式定义: {express_context}"
    return ''


def validate_group_logic_content(record, param_dict):
    """
    检查 logic_content 字段的合法性
    """
    # 检查 logic_content
    logic_content = record.get("gl.logic_content")
    try:
        data = json.loads(logic_content)
    except json.JSONDecodeError:
        return f"featurestore.group_logic 逻辑配置非法: group_code {record['fg.group_code']} 记录逻辑配置不是合法的JSON, 配置内容为: {logic_content}"

    template_group_code = data.get("templateGroupCode")
    # 检查 templateGroupCode
    if template_group_code not in param_dict:
        return f"featurestore.group_logic 特征模板检查失败: group_code {record['fg.group_code']} 记录特征模板 '{template_group_code}' 不存在, 配置内容为: {logic_content}"

    # 检查 computeObject
    compute_obj = data.get("computeObject", {})
    param_code = compute_obj.get("paramCode")
    if param_code and (param_code not in param_dict[template_group_code].get("COMPUTE_OBJECT", {})):
        return f"featurestore.group_logic 计算对象检查失败: group_code {record['fg.group_code']} 记录 COMPUTE_OBJECT '{param_code}' 不存在, 配置内容为: {logic_content}"

    # 检查 timeRange
    time_range = data.get("timeRange", {})
    param_code = time_range.get("paramCode")
    option_codes = time_range.get("optionCodes", [])
    if param_code and (param_code not in param_dict[template_group_code].get("TIME_RANGE", {})):
        return f"featurestore.group_logic 时间范围检查失败: group_code {record['fg.group_code']} 记录 TIME_RANGE '{param_code}' 不存在, 配置内容为: {logic_content}"

    # 检查 timeRange 选项值
    if param_code:
        for oc in option_codes:
            if oc not in param_dict[template_group_code]["TIME_RANGE"][param_code]:
                return f"featurestore.group_logic 时间范围检查失败: group_code {record['fg.group_code']} 记录 TIME_RANGE '{param_code}' 的选项值 '{oc}' 不存在, 配置内容为: {logic_content}"

    # 检查 filterCondition
    filter_conditions = data.get("filterCondition", [])
    for fc in filter_conditions:
        param_code = fc.get("paramCode")
        option_codes = fc.get("optionCodes", [])
        if param_code and (param_code not in param_dict[template_group_code].get("FILTER_CONDITION", {})):
            return f"featurestore.group_logic 过滤条件检查失败: group_code {record['fg.group_code']} 记录 FILTER_CONDITION '{param_code}' 不存在, 配置内容为: {logic_content}"

        # 检查 filterCondition 选项值
        if param_code:
            for oc in option_codes:
                if oc not in param_dict[template_group_code]["FILTER_CONDITION"][param_code]:
                    return f"featurestore.group_logic 过滤条件检查失败: group_code {record['fg.group_code']} 记录 FILTER_CONDITION '{param_code}' 的选项值 '{oc}' 不存在, 配置内容为: {logic_content}"
    return ''


def main(token, instance_name, schema_name):
	"""
	主函数
	"""
	print("#################### 开始检查 param_option 表达式定义记录 ####################")
	count_sql_param = "select count(po.id) as row_count from param_option po left join param_def_group pg on pg.param_def_group_code=po.param_def_group_code left join param_def pd on pd.param_code=po.param_code;"
	query_sql_param_template = """
							   select po.id,
									  po.param_def_group_code,
									  pg.param_def_group_name,
									  pd.param_type,
									  po.param_code,
									  pd.param_name,
									  po.option_code,
									  po.option_name,
									  po.express_type,
									  po.express_context
							   from param_option po
										left join
									param_def_group pg on pg.param_def_group_code = po.param_def_group_code
										left join
									param_def pd on pd.param_code = po.param_code
							   limit 1000 offset {offset};
							   """

	param_list = get_query_request_records(token, instance_name, schema_name, count_sql_param, query_sql_param_template)
	# print(param_list)
	if not param_list:
		return

	print(f"成功获取 {len(param_list)} 条 param_option 记录")

	# 检查 express_context 字段
	valid_count = 0
	all_err_msg = ''
	for record in param_list:
		# print(record)
		err_msg = validate_express_context(record, rhzx_info_dic, compute_object_dic, time_range_dic,
										   filter_condition_dic)
		if err_msg == '':
			valid_count += 1
		else:
			all_err_msg = all_err_msg + err_msg + '\n'
	print(f"检查完毕，通过校验的记录数：{valid_count}, 未通过校验的记录数：{len(param_list) - valid_count}")
	if all_err_msg:
		print(f"未通过校验的记录明细如下：\n{all_err_msg}")

	print("\n#################### 开始检测 group_logic 人行模板特征组逻辑配置记录 ####################")
	count_sql_group = """
					  select count(gl.id) as row_count
					  from group_logic gl
							   inner join feature_group fg on fg.group_code = gl.group_code
					  where gl.del_status = 0
						and fg.register_type = 'RH_TEMPLATE'
						and gl.version_status in ('INIT', 'DRYRUN', 'DRYFINISH', 'RUN', 'HRUN');
					  """
	query_sql_group_template = """
							   select fg.group_code,
									  fg.group_name,
									  fg.group_state,
									  gl.logic_version,
									  gl.version_status,
									  gl.logic_content
							   from group_logic gl
										inner join
									feature_group fg on fg.group_code = gl.group_code
							   where gl.del_status = 0
								 and fg.register_type = 'RH_TEMPLATE'
								 and gl.version_status in ('INIT', 'DRYRUN', 'DRYFINISH', 'RUN', 'HRUN')
							   limit 1000 offset {offset};
							   """

	group_list = get_query_request_records(token, instance_name, schema_name, count_sql_group, query_sql_group_template)
	if not group_list:
		return
	print(f"成功获取 {len(group_list)} 条人行模板特征组记录")

	# 转换为字典以便快速查找
	param_dict = {}
	for p in param_list:
		if p["po.param_def_group_code"] not in param_dict:
			param_dict[p["po.param_def_group_code"]] = {}
		if p["pd.param_type"] not in param_dict[p["po.param_def_group_code"]]:
			param_dict[p["po.param_def_group_code"]][p["pd.param_type"]] = {}
		if p["po.param_code"] not in param_dict[p["po.param_def_group_code"]][p["pd.param_type"]]:
			param_dict[p["po.param_def_group_code"]][p["pd.param_type"]][p["po.param_code"]] = set()
		param_dict[p["po.param_def_group_code"]][p["pd.param_type"]][p["po.param_code"]].add(p["po.option_code"])
	# print(param_dict)

	# 检查 logic_content 字段
	valid_group_count = 0
	all_err_msg = ''
	for record in group_list:
		err_msg = validate_group_logic_content(record, param_dict)
		if err_msg == '':
			valid_group_count += 1
		else:
			all_err_msg = all_err_msg + err_msg + '\n'
	print(f"检查完毕，通过校验的记录数：{valid_group_count}, 未通过校验的记录数：{len(group_list) - valid_group_count}")
	if all_err_msg:
		print(f"未通过校验的记录明细如下：\n{valid_group_count}")


if __name__ == "__main__":
	token = '0cb02f76-c3b0-41b3-b929-957b0bbeb2be'
	instance_name = 'dsfeaturebacktrack'
	schema_name = 'featurestore'
	main(token, instance_name, schema_name)