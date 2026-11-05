# DEPLOY.md 部署说明（班级学生成绩管理系统）

从零部署到一台干净的 Linux 机器，按顺序执行即可。技术基线：**JavaEE 8（`javax.*`）+ Tomcat 9 + MySQL 8 + JDK 11**。

## 一、环境前提

| 组件 | 版本要求 | 检查命令 | 说明 |
|---|---|---|---|
| 操作系统 | Ubuntu 22.04 / CentOS 8 均可 | `cat /etc/os-release` | 本文以 Ubuntu 22.04 为例 |
| JDK | 11（8 也可） | `javac -version` | 只装 JRE 会报 `javac: command not found`，见故障分支 5 |
| Tomcat | **9.0.x**（实测 9.0.124） | `$CATALINA_BASE/bin/version.sh` | **不可用 Tomcat 10+**，见故障分支 6 |
| MySQL | 8.0（实测 8.0.46） | `mysql --version` | 8.x 默认 `caching_sha2_password` |
| Maven | 不需要 | — | 本工程用 `build.sh` 直接调用 `javac` + `jar` |

> 端口约定：本文默认 HTTP `18095`、SHUTDOWN `18096`、上下文 `/GradeManager`。端口按自己机器改 `conf/server.xml`，两处都要改。

## 二、建库建账号

```bash
# 1. 导入库表与测试数据（脚本会 DROP 并重建 grade_manager）
sudo mysql < sql/init.sql
# 期望输出：user 13 行 / class_info 2 / course 4 / student 10 / score 50

# 2. 建应用专用账号（不要用 root 跑应用）
sudo mysql -e "CREATE USER IF NOT EXISTS 'grade_app'@'localhost' IDENTIFIED BY 'Grade#2026'; \
               GRANT ALL PRIVILEGES ON grade_manager.* TO 'grade_app'@'localhost'; FLUSH PRIVILEGES;"

# 3. 用 TCP 验证账号可用（socket 认证能过、TCP 不一定能过）
mysql -h 127.0.0.1 -u grade_app -p'Grade#2026' -N -e "use grade_manager; select count(*) from score;"
```

## 三、安装 Tomcat 9

```bash
cd /opt
sudo curl -fLO https://archive.apache.org/dist/tomcat/tomcat-9/v9.0.124/bin/apache-tomcat-9.0.124.tar.gz
sudo tar xzf apache-tomcat-9.0.124.tar.gz
sudo ln -sfn /opt/apache-tomcat-9.0.124 /opt/tomcat9
sudo chown -R $USER:$USER /opt/tomcat9

# 改端口（1. HTTP 端口 2. SHUTDOWN 端口，两处都改，否则 8005 冲突）
sudo sed -i 's/Connector port="8080" protocol="HTTP\/1.1"/Connector port="18095" protocol="HTTP\/1.1"/' /opt/tomcat9/conf/server.xml
sudo sed -i 's/<Server port="8005" shutdown="SHUTDOWN">/<Server port="18096" shutdown="SHUTDOWN">/' /opt/tomcat9/conf/server.xml
```

## 四、配置数据库连接（环境变量）

`DBUtil` 的配置优先级是 **环境变量 > `-D` 系统属性 > 源码默认值**，所以换机器不用改代码、不用重编译：

| 变量 | 必填 | 示例 |
|---|---|---|
| `GRADE_DB_URL` | 是 | `jdbc:mysql://127.0.0.1:3306/grade_manager?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true` |
| `GRADE_DB_USER` | 是 | `grade_app` |
| `GRADE_DB_PASSWORD` | 是 | 你的数据库口令 |

写进 Tomcat 的 `bin/setenv.sh`（Tomcat 启动时自动 source，**不要**写进 `catalina.sh`）：

```bash
sudo tee /opt/tomcat9/bin/setenv.sh >/dev/null <<'EOF'
export GRADE_DB_URL='jdbc:mysql://127.0.0.1:3306/grade_manager?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true'
export GRADE_DB_USER='grade_app'
export GRADE_DB_PASSWORD='Grade#2026'
EOF
sudo chmod +x /opt/tomcat9/bin/setenv.sh
```

## 五、构建与部署

```bash
git clone https://github.com/qqqq0414/GradeManager.git && cd GradeManager
export CATALINA_BASE=/opt/tomcat9
./build.sh                                   # 编译 src → WebContent/WEB-INF/classes，并打出 GradeManager.war
cp GradeManager.war $CATALINA_BASE/webapps/
$CATALINA_BASE/bin/startup.sh
grep -E "Server startup" $CATALINA_BASE/logs/catalina.out | tail -1
```

`build.sh` 做了三件事：用 `javac -source 8 -target 8` 编译全部源码到 `WEB-INF/classes`、用 `jar` 把 `WebContent` 打成 war、输出 war 大小。war 名即上下文路径，所以访问地址是 `http://<host>:18095/GradeManager/`。

## 六、部署后自检

```bash
curl -s -o /dev/null -w "%{http_code}\n" http://127.0.0.1:18095/GradeManager/login.jsp   # 期望 200
curl -s -c c.txt -o /dev/null -w "%{http_code}\n" -d "username=teacher01&password=123456" \
     http://127.0.0.1:18095/GradeManager/login                                          # 期望 302
curl -s -b c.txt "http://127.0.0.1:18095/GradeManager/teacher/warn" | grep -o "当前共 [0-9]* 条成绩"  # 期望「当前共 5 条成绩」
```

四项全通才算部署成功：登录页 200 → 登录 302 → 带会话访问教师页 200 → 预警页能读出低于 60 分的记录。

## 七、故障分支

| # | 现象 | 原因 | 处理 |
|---|---|---|---|
| 1 | 启动成功但 `curl` 连不上，端口无监听 | HTTP 端口被占（本机 8080 常被别的服务占用） | 改 `server.xml` 的 `Connector port`，同时改 `setenv.sh`/防火墙；`ss -ltnp \| grep 1809` 确认 |
| 2 | `javac: command not found` | 只装了 JRE | `sudo apt-get install -y openjdk-11-jdk-headless` |
| 3 | 登录报 500，日志 `Access denied for user 'xxx'@'localhost'` | 口令不对或账号没授权 | 用 `mysql -h 127.0.0.1` 走 TCP 复测；重新 `GRANT`；确认 `setenv.sh` 里没有多余引号/空格 |
| 4 | 日志 `Public Key Retrieval is not allowed` | MySQL 8 `caching_sha2_password` 未允许取公钥 | JDBC 串加 `allowPublicKeyRetrieval=true`（本文串已带） |
| 5 | 日志 `Unknown database 'grade_manager'` | 没导入 `sql/init.sql` 或导入了别的库 | 重新 `sudo mysql < sql/init.sql`，再用第 2 步验证行数 |
| 6 | 部署后访问 404，日志 `ClassNotFoundException: javax.servlet.http.HttpServlet` | 用了 Tomcat 10+（只提供 `jakarta.servlet`） | 换回 Tomcat 9.0.x；本项目不迁移 jakarta |
| 7 | war 放进去但上下文路径不对，访问 404 | war 名与 URL 路径不一致（解压目录残留） | 清空 `webapps/` 只留 `GradeManager.war`，删掉同名解压目录后重启 |
| 8 | 页面中文乱码 | 编译未指定编码 / 容器 URI 编码 | `build.sh` 已带 `-encoding UTF-8`；`server.xml` 的 Connector 加 `URIEncoding="UTF-8"` |
| 9 | 图表空白 | ECharts 走 CDN，机器不联网 | 下载 `echarts.min.js` 放 `WebContent/js/`，改 `stat.jsp` 引用为本地路径 |
| 10 | Excel 导出报 `NoClassDefFoundError: org/apache/poi/...` | 只放了 `poi.jar`，缺依赖 | 确认 `WEB-INF/lib` 内有 `commons-io`、`commons-collections4`、`log4j-api` |

## 八、部署工件清单

| 工件 | 仓库路径 |
|---|---|
| 构建脚本（编译 + 打包 war） | `build.sh` |
| 部署说明（本文，含 10 类故障分支） | `DEPLOY.md` |
| 数据库初始化脚本（建库建表 + 种子数据） | `sql/init.sql` |
| 配置入口（环境变量读取） | `src/util/DBUtil.java` |
| 依赖包 | `WebContent/WEB-INF/lib/*.jar` |
| 配对部署记录 | `docs/partner-deploy.md` |
