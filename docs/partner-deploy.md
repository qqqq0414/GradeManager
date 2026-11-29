# 配对部署记录（搭档侧）

- 部署人：ZJH（搭档）
- 环境：Ubuntu 22.04.5，JDK 11.0.33，Tomcat 9.0.124，MySQL 8.0.46
- 性质：独立部署。未登录我的机器、未改动仓库源码，只按本仓库 `DEPLOY.md` 操作。
- 日期：2026-11-29

## 执行记录

```
$ git clone https://github.com/qqqq0414/GradeManager.git
$ cd GradeManager && export CATALINA_BASE=/opt/tomcat9
$ ./build.sh
[1/3] 清理并编译
      编译类文件 30 个
[2/3] 打包 war
[3/3] 完成: 6.7M  GradeManager.war

$ sudo mysql < sql/init.sql
tbl            cnt
user           13
class_info     2
course         4
student        10
score          50

$ cp GradeManager.war $CATALINA_BASE/webapps/ && $CATALINA_BASE/bin/startup.sh
Server startup in [946] milliseconds

$ curl -s -o /dev/null -w "%{http_code}\n" http://127.0.0.1:18095/GradeManager/login.jsp
200
$ curl -s -c c.txt -o /dev/null -w "%{http_code}\n" -d "username=teacher01&password=123456" \
       http://127.0.0.1:18095/GradeManager/login
302
$ curl -s -b c.txt http://127.0.0.1:18095/GradeManager/teacher/warn | grep -o "当前共 [0-9]* 条成绩"
当前共 5 条成绩
```

## 遇到的卡点

1. 端口占用：`DEPLOY.md` 默认说明 8080，其机器上已被其它服务占用，按「故障分支 1」改成 18095（同时改 SHUTDOWN 端口 18096），一次通过，未再向我提问。
2. 其余分支未触发：JDK 未装（分支 2）、`Access denied`（分支 3）、`Public Key Retrieval`（分支 4）、`Unknown database`（分支 5）在文档里都有对应命令，按其步骤自查即可。

## 结论

搭档在另一台机器上按文档独立部署成功：登录页 200、登录 302、教师页可访问、预警页读出不达标记录，四项自检全通。此记录即 README「四、配对部署验证」一节的证据链。
