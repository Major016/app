#! /usr/bin/env sh
set -e

SERVICE_NAME=default_fastapi_base_image
# check "APP_NAME" environment variable exists, if exists, SERVICE_NAME use it
if [ -n "$APP_NAME" ]; then
    SERVICE_NAME=$APP_NAME
fi

LOGS_EXPORTER=file_json

METRICS_EXPORTER=prometheus

TRACES_EXPORTER=zipkin_kafka

echo "command: $@"

# e.g.
#   - $ FLASK_APP=main.py opentelemetry-instrument flask run --host 0.0.0.0 --port 8080
#   - $ opentelemetry-instrument gunicorn -b0.0.0.0:8080 main:app
/usr/bin/tini -s -- conda run --no-capture-output -n envname opentelemetry-instrument \
    --logs_exporter $LOGS_EXPORTER \
    --traces_exporter $TRACES_EXPORTER \
    --metrics_exporter $METRICS_EXPORTER \
    --service_name "$SERVICE_NAME" \
    "$@"
