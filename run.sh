#!/usr/bin/env bash

set -euo pipefail

mvn compile

CLASSPATH="target/classes:$(cat target/classpath.txt)"

exec java -cp "$CLASSPATH" aoc2026.Calendar "$@"
