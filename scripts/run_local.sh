#!/usr/bin/env bash
set -euo pipefail
export NO_PROXY=${NO_PROXY:-127.0.0.1,localhost}
export no_proxy=${no_proxy:-127.0.0.1,localhost}
./mvnw -q -DskipTests package
java -jar target/fleet-min-0.0.1.jar --app.ingest.min-interval-ms=1
