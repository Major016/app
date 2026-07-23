from tmlpatch.s3fs import get_s3fs
fs = get_s3fs(
    key = 'xxxxxxxxxxxxxx',
    secret = 'xxxxxxxxxxxxxx',
) # 使用模型AI实验室权限

fs.get(
    "lattebank-bigdata-ailab/aimodel/GPT_SoVITS",
    "/root/wts/GPT-SoVITS-main/oss_file",
    recursive = True,  # 等价于 cp -r
)
