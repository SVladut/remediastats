#!/usr/bin/env bash
set -euo pipefail

port=${PORT:-10000}
if [[ ! $port =~ ^[0-9]{1,5}$ ]] || (( 10#$port < 1024 || 10#$port > 65535 || 10#$port == 8080 || 10#$port == 8090 )); then
    printf 'PORT must be an unprivileged port other than 8080 and 8090.\n' >&2
    exit 1
fi

: "${DB_URL:?}" "${DB_USERNAME:?}" "${DB_PASSWORD:?}"
: "${STATS_DB_URL:?}" "${STATS_DB_USERNAME:?}" "${STATS_DB_PASSWORD:?}"
sed "s/@PORT@/$port/g" /app/nginx.conf > /tmp/remedia-nginx.conf
nginx -t -c /tmp/remedia-nginx.conf

pids=()
cleanup() {
    if (( ${#pids[@]} )); then
        kill -TERM "${pids[@]}" 2>/dev/null || true
        wait "${pids[@]}" 2>/dev/null || true
    fi
}
trap cleanup EXIT
trap 'exit 143' TERM
trap 'exit 130' INT

java_options=(
    -Xms12m -Xss512k -XX:+UseSerialGC -XX:ActiveProcessorCount=1
    -XX:ReservedCodeCacheSize=20m -XX:TieredStopAtLevel=1 -XX:MaxDirectMemorySize=16m
    -XX:MinHeapFreeRatio=5 -XX:MaxHeapFreeRatio=15
)
java "${java_options[@]}" "-Xmx${WEBSITE_JAVA_HEAP:-76m}" -jar /app/website.jar \
    --server.address=127.0.0.1 --server.port=8080 --server.tomcat.threads.min-spare=2 --server.tomcat.threads.max=20 &
pids+=("$!")
java "${java_options[@]}" "-Xmx${STATS_JAVA_HEAP:-96m}" -jar /app/gestiuni.jar &
pids+=("$!")

printf 'Waiting for the website and management readiness checks.\n'
application_ready() {
    timeout 3 bash -c '
        exec 3<>"/dev/tcp/127.0.0.1/$1" || exit 1
        printf "GET /actuator/health/readiness HTTP/1.1\r\nHost: localhost\r\nConnection: close\r\n\r\n" >&3
        read -r protocol status rest <&3
        [[ $status == 200 ]]
    ' bash "$1" 2>/dev/null
}
until application_ready 8080 && application_ready 8090; do
    for pid in "${pids[@]}"; do
        if ! kill -0 "$pid" 2>/dev/null; then
            printf 'Java process %s exited before the service was ready.\n' "$pid" >&2
            wait "$pid" || exit "$?"
            exit 1
        fi
    done
    sleep 1
done

printf 'Both applications are ready. Starting NGINX.\n'
nginx -c /tmp/remedia-nginx.conf -g 'daemon off;' &
pids+=("$!")

status=0
wait -n "${pids[@]}" || status=$?
if (( status == 0 )); then status=1; fi
exit "$status"
