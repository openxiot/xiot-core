#!/usr/bin/env bash
# 用 GraalVM native-image 把 xiot-codegen 编译成独立可执行文件（不依赖 JVM 即可运行）。
#
# 流程：
#   1. 用 JDK8 构建 installDist（拿到运行时 classpath）
#   2. 用 native-image agent 对"全部 spec 目录"跑一遍，捕获 FreeMarker/Vert.x/Picocli
#      的反射与资源配置，写入模块的 META-INF/native-image（可提交，便于复现）
#   3. native-image 编译 → build/native/nativeCompile/xiot-codegen
#   4. 再运行 ./xiot-support-codegen-cli-install.sh 即可装进系统
#
# 环境：需已安装 Oracle GraalVM 25.x（含 native-image）。可用软链或修改下方 GRAAL_HOME。
set -euo pipefail

repo="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
name="xiot-codegen"
module="$repo/xiot-support-codegen-cli"
jdk8="${JAVA_HOME_8:-/Library/Java/JavaVirtualMachines/jdk1.8.0_501.jdk/Contents/Home}"
graal_home="${GRAAL_HOME:-$(/usr/libexec/java_home -v 25 2>/dev/null)}"
native_image="$graal_home/bin/native-image"
main_class="cn.geekcity.xiot.support.codegen.cli.Main"
cfg_dir="$module/src/main/resources/META-INF/native-image/cc.openxiot/xiot-support-codegen-cli"
out_bin="$module/build/native/nativeCompile/$name"
spec_dir="$repo/resources/spec/instance/device"
agent_out="$(mktemp -d /tmp/xiot-agent-out.XXXX)"

if [ ! -x "$native_image" ]; then
    echo "未找到 native-image: $native_image" >&2
    echo "请安装 Oracle GraalVM 25 或设置 GRAAL_HOME。" >&2
    exit 1
fi

# 1. 用 JDK8 构建/打包（把 src/main/resources 里的 native 配置并入 jar，拿运行时 classpath）
echo "[1/4] 构建 installDist（用 JDK8：${jdk8}) ..."
JAVA_HOME="$jdk8" "$repo/gradlew" -p "$repo" :xiot-support-codegen-cli:jar installDist --console=plain

lib="$module/build/install/$name/lib"
cp=""
for j in "$lib"/*.jar; do
    cp="${cp:+$cp:}$j"
done

# 配置已提交到源码 → 跳过 agent 捕获；否则运行 agent 生成
if [ ! -f "$cfg_dir/reachability-metadata.json" ]; then
    echo "[2/4] 用 native-image agent 捕获反射/资源配置（全部 spec）..."
    mkdir -p "$cfg_dir"
    set +e
    JAVA_HOME="$graal_home" "$graal_home/bin/java" \
        "-agentlib:native-image-agent=config-output-dir=$cfg_dir" \
        -cp "$cp" "$main_class" \
        --spec "$spec_dir" --lang java,python,ts,c --role both --out "$agent_out"
    set -e
    rm -rf "$agent_out"
else
    echo "[2/4] 已存在提交的 native 配置，跳过 agent 捕获。"
fi

echo "[3/4] native-image 编译（首次较久）..."
mkdir -p "$(dirname "$out_bin")"
# shellcheck disable=SC2086
"$native_image" \
    -cp "$cp" \
    -H:+ReportExceptionStackTraces \
    -H:IncludeResources='openxiot/controlled/template/.*' \
    --no-fallback \
    -o "$out_bin" \
    "$main_class"

echo "[4/4] 完成：$out_bin"
echo "安装进系统：./xiot-support-codegen-cli-install.sh"