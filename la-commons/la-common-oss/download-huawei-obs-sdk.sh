#!/bin/bash
# 华为云OBS SDK下载和安装脚本

echo "正在下载华为云OBS SDK..."

# 下载SDK
wget https://github.com/huaweicloud/huaweicloud-sdk-java-obs/releases/download/3.25.10/esdk-obs-java-3.25.10.zip -O esdk-obs-java-3.25.10.zip

# 解压
unzip -q esdk-obs-java-3.25.10.zip

# 查找jar文件
JAR_FILE=$(find . -name "esdk-obs-java-3.25.10.jar" -o -name "esdk-obs-java-bundle-3.25.10.jar" | head -1)

if [ -z "$JAR_FILE" ]; then
    echo "错误：未找到jar文件"
    exit 1
fi

echo "找到jar文件：$JAR_FILE"

# 安装到本地Maven仓库
mvn install:install-file \
  -Dfile="$JAR_FILE" \
  -DgroupId=com.huaweicloud \
  -DartifactId=esdk-obs-java \
  -Dversion=3.25.10 \
  -Dpackaging=jar

# 清理临时文件
rm -rf esdk-obs-java-3.25.10.zip esdk-obs-java-3.25.10 lib

echo "华为云OBS SDK安装完成！"
