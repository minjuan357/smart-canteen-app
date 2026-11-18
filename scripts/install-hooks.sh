#!/bin/sh
# 安装本地 git 钩子，防止误操作直接 push main
# 用法（在仓库根目录执行）：sh scripts/install-hooks.sh
set -e

ROOT="$(git rev-parse --show-toplevel)"
HOOK_DIR="$(git rev-parse --git-dir)/hooks"

cp "$ROOT/scripts/pre-push" "$HOOK_DIR/pre-push"
chmod +x "$HOOK_DIR/pre-push"

echo "已安装 pre-push 钩子：$HOOK_DIR/pre-push"
