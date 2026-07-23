import psutil

def get_mac_address():
    for interface, addrs in psutil.net_if_addrs().items():
        for addr in addrs:
            if addr.family == psutil.AF_LINK:
                return addr.address
    return None

mac = get_mac_address()
print(mac) #00-16-3E-38-A3-9B
