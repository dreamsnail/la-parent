#! /bin/sh
/usr/local/maven/apache-maven-3.8.1/bin/mvn -s "/usr/local/maven/apache-maven-3.8.1/conf/settings-aliyun.xml" versions:set -DnewVersion=2.6.0
/usr/local/maven/apache-maven-3.8.1/bin/mvn -s "/usr/local/maven/apache-maven-3.8.1/conf/settings-aliyun.xml" versions:commit



# 发布
#/usr/local/maven/apache-maven-3.8.1/bin/mvn -s "/usr/local/maven/apache-maven-3.8.1/conf/settings-aliyun.xml" deploy