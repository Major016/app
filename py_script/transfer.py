# http://openapi.api.huanbeiapi.com/htestengine/web/set_transfer?r_c=SHUHE_SIT&caseId=${case_id}&transferName=JOB执行开始时间&transferValue=2024-10-31 23:41:11

import requests



def set_transfer(transfer_name, transfer_value):
    """调用HTestAuto设置传值接口，设置传值
    :param transfer_name: 传值名称
    :param transfer_value: 值
    :return: 无
    """
    run_url = 'http://openapi.api.huanbeiapi.com/htestengine/web/set_transfer?r_c=SHUHE_SIT'
    run_params = {
        'caseId': '${case_id}',
        'transferName': transfer_name,
        'transferValue': transfer_value
    }
    try:
        reponse = requests.post(url=run_url, params=run_params)
    except Exception as e:
        raise ValueError('Failed to set transfer:' + str(e))


def get_transfer(transfer_name):
    """调用HTestAuto获取传值接口，获取传值
    :param transfer_name: 传值名称
    :return: 值
    """
    run_url = 'http://openapi.api.huanbeiapi.com/htestengine/web/get_transfer?r_c=SHUHE_SIT'
    run_params = {
        'caseId': '${case_id}',
        'transferName': transfer_name
    }
    try:
        reponse = requests.post(url=run_url, params=run_params)
        reponse.raise_for_status()
        return reponse.text
    except Exception as e:
        raise ValueError('Failed to get transfer:' + str(e))
        
        
set_transfer('JOB执行开始时间', '2024-10-31 23:41:11')
ss = get_transfer('JOB执行开始时间')
print(ss)