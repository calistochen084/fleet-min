#!/usr/bin/env bash
set -euo pipefail
export NO_PROXY=127.0.0.1,localhost
export no_proxy=127.0.0.1,localhost
alias curnp='curl --noproxy "*"'

echo "1) HTTP..."
curnp -I http://127.0.0.1:8080/ || true

echo "2) TCP AUTH+LOCATION+DB..."
python3 ./test_ingest.py || true

echo "3) DB check..."
mysql -p -D fleet -e "SELECT * FROM vehicle_latest ORDER BY ts DESC LIMIT 1\G" || true

