#!/usr/bin/env bash
set -e

mkdir -p persist/{mysql,cassandra,minio,rocketmq}
mkdir -p persist/minio/data persist/rocketmq/store persist/rocketmq/logs persist/nginx/cache persist/nginx/vhost/ssl

chown -R 101:101 persist/nginx    # nginx inside alpine runs as uid 101
chown -R 999:999 persist/mysql    # mysql uses uid 999

chmod -R 755 persist
chmod -R 750 persist/mysql persist/cassandra persist/rocketmq
chmod -R 770 persist/nginx/cache


echo "✅ persist folders ready with dev-safe permissions"
