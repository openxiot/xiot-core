#!/usr/bin/env bash
# 把 xiot-codegen 安装到系统 PATH。
#
# 用法:
#   ./xiot-support-codegen-cli-install.sh [安装目录]          默认 /usr/local/bin
#
# 安装优先级:
#   1. 若存在 GraalVM native 编译产物 → 直接复制独立二进制
#   2. 否则回退到 JVM 启动脚本       → 符号链接（脚本自身会解析链接找到 lib/）
#
# 构建（项目 target Java 7/8，新版 JDK 已不支持 -source 7，需用 JDK8 编译）:
#   JAVA_HOME=/Library/Java/JavaVirtualMachines/jdk1.8.0_501.jdk/Contents/Home \
#       ./gradlew :xiot-support-codegen-cli:installDist
#   或 native:  ... ./gradlew :xiot-support-codegen-cli:nativeCompile
set -euo pipefail

repo="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
name="xiot-codegen"
prefix="${1:-/usr/local/bin}"

native_bin="$repo/xiot-support-codegen-cli/build/native/nativeCompile/$name"

mkdir -p "$prefix"
target="$prefix/$name"

if [ -x "$native_bin" ]; then
    # 目标可能是旧版安装的符号链接；先删除，避免 cp 跟随链接
    # 把 build/install 下的 JVM 启动脚本覆盖成二进制
    rm -f "$target"
    cp "$native_bin" "$target"
    chmod +x "$target"
    echo "已安装 native 版本: $target"
else
    dist_dir="$repo/xiot-support-codegen-cli/build/install/$name"
    script="$dist_dir/bin/$name"
    if [ ! -f "$script" ]; then
        echo "找不到 $script" >&2
        echo "请先构建（项目需 JDK8）:" >&2
        echo "  JAVA_HOME=<jdk8> ./gradlew :xiot-support-codegen-cli:installDist" >&2
        echo "若已装 GraalVM，想要独立可执行文件:" >&2
        echo "  JAVA_HOME=<jdk8> ./gradlew :xiot-support-codegen-cli:nativeCompile" >&2
        exit 1
    fi
    ln -sf "$script" "$target"
    echo "已安装 JVM 版本（符号链接）: $target -> $script"
fi

echo "完成。运行: $name --help"