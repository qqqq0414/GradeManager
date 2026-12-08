# 配对部署记录（搭档侧）

## 一、部署者与部署环境

| 项目 | 内容 |
| --- | --- |
| 部署者 | 潘华美（本课程配对搭档；本人项目为 ClubSignMVP 校园社团活动报名与签到） |
| 部署日期 | 2026-12-08 |
| 操作系统 | Windows 11 24H2 |
| JDK | OpenJDK 1.8.0_504（Temurin），编译目标 1.8 |
| 构建 | Maven 3.8.6，`mvn clean package` 打出 `GradeManager.war` |
| Tomcat | Apache Tomcat 9.0.121，解压目录 `D:\apache-tomcat-9.0.121` |
| MySQL | MySQL 8.0.46，库 `grade_manager`，业务账号 `grade_app` |
| 端口 | HTTP 18095、SHUTDOWN 18096（本机 8080 已被其他服务占用） |
| 部署方式 | 本机直接部署，WAR 放入 `webapps` |

## 二、执行步骤

| 步骤 | 命令 | 结果 |
| --- | --- | --- |
| 1 取源码 | `git clone https://github.com/qqqq0414/GradeManager.git` | 成功 |
| 2 建库 | `mysql -u root -p < sql\init.sql` | 5 张表建成，种子数据入库 |
| 3 建账号 | `CREATE USER 'grade_app'@'localhost'` + 授权 `grade_manager.*` | 业务账号可用 |
| 4 构建 | `mvn clean package` | 打出 `GradeManager.war` |
| 5 放包 | 复制 WAR 到 `webapps` | 自动解包，无部署异常 |
| 6 注入连接 | 系统环境变量 `GRADE_DB_URL` / `GRADE_DB_USER` / `GRADE_DB_PASSWORD` | 三者齐备，未改代码 |
| 7 改端口 | `conf\server.xml`：8080→18095、8005→18096 | 一次通过 |
| 8 启动 | `bin\startup.bat` | 无报错，服务起在 18095 |

## 三、四项自检

| 自检 | 命令 | 期望 | 实际 |
| --- | --- | --- | --- |
| 登录页可访问 | `curl -o NUL -w "%{http_code}" .../GradeManager/login.jsp` | 200 | 200 |
| 教师登录跳转 | `curl -d "username=teacher01&password=123456" .../GradeManager/login` | 302 | 302 → `/index.jsp` |
| 成绩录入页 | `curl -b cookies.txt .../teacher/score` | 200 | 200 |
| 预警页口径 | `curl -b cookies.txt .../teacher/warn` | 读出条数 | 当前共 5 条成绩 |

## 四、遇到的卡点

1. 端口占用：`DEPLOY.md` 默认 8080，本机已被其他服务占用，按「故障分支 1」改成 18095（SHUTDOWN 同时改 18096），一次通过，未再提问。
2. 其余分支未触发：JDK 未装（分支 2）、`Access denied`（分支 3）、`Public Key Retrieval`（分支 4）、`Unknown database`（分支 5）在文档里都有对应命令，按其步骤自查即可。

## 五、结论

搭档在另一台机器上按文档独立部署成功：登录页 200、教师登录 302、成绩录入页 200、预警页读出 5 条成绩，四项自检全通。本记录即 README「四、配对部署验证」一节的证据链。
