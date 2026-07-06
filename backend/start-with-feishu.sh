#!/bin/zsh

set -euo pipefail

KEYCHAIN_ACCOUNT="ecommerce-demo"
KEYCHAIN_SERVICE="ecommerce-erp-feishu-report-feishu-webhook"
SCRIPT_DIR="${0:A:h}"

FEISHU_WEBHOOK="$(security find-generic-password \
  -a "$KEYCHAIN_ACCOUNT" \
  -s "$KEYCHAIN_SERVICE" \
  -w)"

if [[ -z "$FEISHU_WEBHOOK" ]]; then
  print -u2 "未在 macOS 钥匙串中找到飞书 Webhook。"
  exit 1
fi

export FEISHU_WEBHOOK
cd "$SCRIPT_DIR"
exec java -jar target/ecommerce-erp-feishu-report-0.1.0.jar
