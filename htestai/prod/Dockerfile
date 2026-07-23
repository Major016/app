FROM python:3.11.9

COPY . /var/htestai

WORKDIR /var/htestai

RUN pip install -r requirements.txt -i http://registry.caijj.net/repository/pypi-hosted/simple/ --trusted-host registry.caijj.net --extra-index-url https://pypi.tuna.tsinghua.edu.cn/simple

RUN chmod 755 prod/start.sh

EXPOSE 8080

VOLUME ["/var/htestai/logs"]

ENTRYPOINT ["prod/start.sh"]


