FROM ali-hb-acr01-registry-vpc.cn-beijing.cr.aliyuncs.com/ailab-system/python-cuda:py3.10-cuda12-4 AS downloader

RUN pip install git+http://gitlab.caijj.net/tml/tml-patch.git@latest s3fs
WORKDIR /root/wts/GPT-SoVITS-main

COPY download.py .
RUN python download.py

### ====================================
###  BetterCDS build failure
### ====================================
### Running: [conda run -n envname /bin/bash -c **** -m pip install -r requirements_1.txt]
###  error building image: error building stage: failed to execute command: starting command: exec: "conda": executable file not found in $PATH
### ∨∨∨∨∨∨∨∨ Workaround BetterCDS build failure: 
### 1. Comment the following \/ code! After building the basic image on GitLab's CI/CD.
# FROM ali-hb-acr01-registry-vpc.cn-beijing.cr.aliyuncs.com/ailab-apps/gpt-sovits:2503071147
# # 添加日志打印的配置
# RUN mkdir -p /usr/local/tomcat/logs
# COPY entrypoint.sh /entrypoint.sh
# RUN chmod +x /entrypoint.sh
# ENTRYPOINT [ "/entrypoint.sh" ]

# # Install Logs Environment
# ENV PATH="/opt/conda/bin:${PATH}"
# SHELL ["conda", "run", "-n", "envname", "/bin/bash", "-c"]
# COPY requirements_1.txt /tmp/requirements-otel.txt
# RUN python -m pip install -r /tmp/requirements-otel.txt
### -- Comment on the above /\ code! --
### 2. uncomment the following \/ code! Change base image(TAG) after gitlab CI/CD success
FROM ali-hb-acr01-registry-vpc.cn-beijing.cr.aliyuncs.com/ailab-apps/gpt-sovits:2508121624
### ∧∧∧∧∧∧∧∧ Workaround BetterCDS build failure                   update TAG => ~~~~~~~~~~

# 设置工作目录
WORKDIR /root/wts/GPT-SoVITS-main
COPY . ./

#COPY --from=downloader /root/wts/GPT-SoVITS-main/oss_file/pretrained_models /root/wts/GPT-SoVITS-main/GPT_SoVITS/pretrained_models
COPY --from=downloader /root/wts/GPT-SoVITS-main/oss_file/data /root/wts/GPT-SoVITS-main/data
COPY --from=downloader /root/wts/GPT-SoVITS-main/oss_file/text /root/wts/GPT-SoVITS-main/GPT_SoVITS/text
COPY --from=downloader /root/wts/GPT-SoVITS-main/oss_file/uvr5/uvr5_weights /root/wts/GPT-SoVITS-main/tools/uvr5/uvr5_weights

# Exclude the BetterCDS URLs from tracing
ENV OTEL_PYTHON_FASTAPI_EXCLUDED_URLS=".*/home,.*/prometheus,.*/exportedmetrics"
# SHUHE Traces is based on Zipkin
ENV OTEL_PROPAGATORS="b3,b3multi"
# Enable OpenTelemetry logs export
ENV OTEL_PYTHON_LOGGING_AUTO_INSTRUMENTATION_ENABLED="True"
ENV OTEL_EXPORTER_FILELOG_ALLOWED_LOGGERS="__main__,app,api_v3_ws,jie_tong_script,settings"


EXPOSE 9880

CMD ["python", "api_v3_ws.py", "-a", "0.0.0.0", "-p", "9880", "-c", "GPT_SoVITS/configs/tts_infer.yam"]
