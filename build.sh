#!/usr/bin/env bash
# 编译 src → WebContent/WEB-INF/classes，并打出 GradeManager.war
# 用法: CATALINA_BASE=/opt/tomcat9 ./build.sh
set -e

CATALINA_BASE=${CATALINA_BASE:-/opt/tomcat9}
JAVA_HOME=${JAVA_HOME:-/usr/lib/jvm/java-11-openjdk-amd64}
export PATH="$JAVA_HOME/bin:$PATH"

if ! command -v javac >/dev/null 2>&1; then
  echo "[ERROR] 找不到 javac，只装了 JRE？执行: sudo apt-get install -y openjdk-11-jdk-headless" >&2
  exit 1
fi
if [ ! -f "$CATALINA_BASE/lib/servlet-api.jar" ]; then
  echo "[ERROR] 找不到 $CATALINA_BASE/lib/servlet-api.jar，请设置 CATALINA_BASE 指向 Tomcat 9" >&2
  exit 1
fi

CP="WebContent/WEB-INF/lib/*:$CATALINA_BASE/lib/servlet-api.jar:$CATALINA_BASE/lib/jsp-api.jar"

echo "[1/3] 清理并编译"
rm -rf WebContent/WEB-INF/classes
mkdir -p WebContent/WEB-INF/classes
find src -name '*.java' > /tmp/grade_src_list.txt
javac -encoding UTF-8 -source 8 -target 8 -nowarn -cp "$CP" \
      -d WebContent/WEB-INF/classes @/tmp/grade_src_list.txt
echo "      编译类文件 $(find WebContent/WEB-INF/classes -name '*.class' | wc -l) 个"

echo "[2/3] 打包 war"
rm -f GradeManager.war
jar cf GradeManager.war -C WebContent .

echo "[3/3] 完成: $(du -h GradeManager.war | cut -f1)  GradeManager.war"
echo "      部署: cp GradeManager.war $CATALINA_BASE/webapps/ && $CATALINA_BASE/bin/startup.sh"
