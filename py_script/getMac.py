def get_mac():
    """返回机器MAC地址
    :return: MAC地址
    """
    import psutil
    for interface, addrs in psutil.net_if_addrs().items():
        for addr in addrs:
            if addr.family == psutil.AF_LINK:
                return addr.address


print(get_mac())
