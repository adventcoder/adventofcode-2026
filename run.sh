#!/usr/bin/env bash

set -euo pipefail

mvn -q compile

CLASSPATH="target/classes:$(cat target/classpath.txt)"

exec java -cp "$CLASSPATH" aoc2026.Calendar "$@"
