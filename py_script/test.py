def get_transfer(transfer_name):
    """调用HTestAuto获取传值接口，获取传值
    :param transfer_name: 传值名称
    :return: 值
    """
    import requests
    base_url = 'http://openapi.api.huanbeiapi.com'
    run_url = f'{base_url}/htestengine/web/get_transfer?r_c=SHUHE_SIT'
    run_params = {
        'caseId': '4066',
        'transferName': transfer_name
    }
    try:
        reponse = requests.post(url=run_url, params=run_params)
        reponse.raise_for_status()
        return reponse.text
    except Exception as e:
        raise ValueError('Failed to get transfer:' + str(e))

print(get_transfer('node_ids'))
