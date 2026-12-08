# 班级学生成绩管理系统 (Java EE 课程设计)

技术栈: **Servlet + JSP + JDBC + MySQL + ECharts + Apache POI** (方案A)

## 零、技术基线

| 项 | 取值 | 说明 |
|---|---|---|
| JavaEE | **JavaEE 8，`javax.*` 命名空间** | `javax.servlet-api 4.0.1`（Tomcat 自带，provided） |
| Web 容器 | **Tomcat 9.0.x**（实测 9.0.124） | 只依赖 `javax.servlet` / `javax.servlet.jsp`，注解式 `@WebServlet` 注册 |
| JDK | 11（源码/目标版本兼容 8） | `javac -source 8 -target 8` |
| 数据库 | MySQL 8.0（`caching_sha2_password`） | JDBC 串必须带 `allowPublicKeyRetrieval=true` |
| 驱动/依赖 | mysql-connector-j 8.0.33、jstl 1.2、poi 5.2.5（含 commons-io / commons-collections4 / log4j-api） | 全部放在 `WebContent/WEB-INF/lib/` |
| 前端 | JSP + JSTL + ECharts 5.4.3（CDN）+ 手写 CSS | 无前端构建链 |

> **基线声明**：仓库中不存在 `jakarta.*` 包名、Tomcat 10+ 配置或 JakartaEE 依赖。要升级到 Tomcat 10 及以上，必须把 `javax.servlet` 全量改为 `jakarta.servlet` 并换掉 JSTL 坐标，属于另一套基线，不在本课程范围。

## 一、功能清单

| 角色 | 功能 |
|---|---|
| 管理员 | 学生管理(自动建账号)、班级管理、课程管理、成绩录入/统计/预警(同教师) |
| 教师 | 成绩批量录入/修改、统计分析(平均分/及格率/最高最低/分数段)、ECharts图表、成绩预警(可调分数线)、Excel导出/导入 |
| 学生 | 我的成绩(总分/总排名/单科排名/等级)、成绩图表(雷达图/柱状图/折线图)、成绩单打印(Ctrl+P) |

## 二、运行前准备 (必读)

### 1. 需要的 jar 包 (全部放入 `WebContent/WEB-INF/lib/`)
| jar | 用途 | 获取 |
|---|---|---|
| `mysql-connector-j-8.x.jar` | MySQL驱动 | Maven仓库/官网 |
| `jstl-1.2.jar` | JSP标签库 | Maven仓库 |
| `poi-5.2.5.jar` | Excel导出/导入 | Maven仓库 |
| `commons-io-2.15.1.jar` | POI依赖 | Maven仓库 |
| `commons-collections4-4.4.jar` | POI依赖 | Maven仓库 |
| `log4j-api-2.21.1.jar` | POI依赖 | Maven仓库 |

> 下载地址示例(maven仓库): https://mvnrepository.com 搜索对应名字
> 若POI报缺少类, 补: `commons-math3` / `SparseBitSet` / `xmlbeans`(仅.xlsx需要, 本项目用.xls)

### 2. 初始化数据库
1. 打开MySQL, 执行 `sql/init.sql` (自动建库 `grade_manager` + 建表 + 测试数据)
2. 配置数据库连接, **三种来源, 优先级 环境变量 > `-D` 系统属性 > 源码默认值**：
   | 变量 | 含义 | 示例 |
   |---|---|---|
   | `GRADE_DB_URL` | JDBC 连接串 | `jdbc:mysql://127.0.0.1:3306/grade_manager?...&allowPublicKeyRetrieval=true` |
   | `GRADE_DB_USER` | 数据库账号 | `grade_app` |
   | `GRADE_DB_PASSWORD` | 数据库口令 | `******` |
   推荐建专用账号：`CREATE USER 'grade_app'@'localhost' IDENTIFIED BY '...'; GRANT ALL ON grade_manager.* TO 'grade_app'@'localhost';`
3. 若MySQL 5.x: 把 `com.mysql.cj.jdbc.Driver` 改为 `com.mysql.jdbc.Driver`

### 3. 部署运行
完整步骤见 **[DEPLOY.md](DEPLOY.md)**（含环境变量表、命令行构建、部署后自检与故障分支）。快速版：

```bash
./build.sh                       # 编译 src -> WebContent/WEB-INF/classes, 并打出 GradeManager.war
cp GradeManager.war $CATALINA_BASE/webapps/
$CATALINA_BASE/bin/startup.sh    # 上下文路径即 war 名: /GradeManager
```

Eclipse 方式：`File → New → Dynamic Web Project` 名称 `GradeManager`，选 Tomcat 8/9，把 `src/`、`WebContent/` 拷进去，jar 加入 Build Path，`Run As → Run on Server`。
浏览器访问: `http://localhost:8080/GradeManager/`

### 4. 测试账号
| 角色 | 用户名 | 密码 |
|---|---|---|
| 管理员 | admin | 123456 |
| 教师 | teacher01 | 123456 |
| 学生 | student01 ~ student10 | 123456 |

## 三、项目结构
```
src/
├─ util/      DBUtil(连接)  ExcelUtil(POI导入导出)
├─ dao/       BaseDao(通用基类) UserDao ClassDao CourseDao StudentDao ScoreDao StatDao
├─ entity/    User ClassInfo Course Student Score
├─ servlet/   Login Logout Class Course Student ScoreInput Stat Warn
│             ChartData(JSON接口) ImportExport MyScore MyChart Report
├─ filter/    EncodingFilter(UTF-8) LoginFilter(登录+角色权限)
└─ test/      TestDB(连接验证)
WebContent/
├─ login.jsp  index.jsp(按角色显示菜单)
├─ jsp/admin/   学生/班级/课程管理
├─ jsp/teacher/ 成绩录入/统计分析/成绩预警
└─ jsp/student/ 我的成绩/成绩图表/成绩单
```

## 四、配对部署验证

本项目已由搭档 **潘华美** 在 **Windows 11 24H2（JDK 1.8.0_504 / Tomcat 9.0.121 / MySQL 8.0.46，端口 18095）** 中独立部署成功：
从 `git clone` 开始按 [DEPLOY.md](DEPLOY.md) 操作，未登录开发机、未改动仓库源码，
`mvn clean package` 打出 `GradeManager.war` 后投入 `webapps`，
用环境变量 `GRADE_DB_URL / GRADE_DB_USER / GRADE_DB_PASSWORD` 注入连接信息，
登录 `teacher01` 后成绩录入、统计分析、成绩预警三页均正常。

- 部署记录：`docs/partner-deploy.md`（搭档侧部署环境、执行步骤、四项自检与卡点）
- 卡点：仅 1 处——`DEPLOY.md` 默认端口 8080 在其机器被占用，按其「故障分支 1」改为 18095（SHUTDOWN 改 18096）后一次通过，未再提问。

## 五、常见问题
1. **404**: 确认页面链接均为 `${pageContext.request.contextPath}` 前缀
2. **中文乱码**: EncodingFilter已处理POST; 检查Eclipse项目编码UTF-8
3. **连不上库**: 检查驱动jar、密码、URL
4. **图表不显示**: ECharts走CDN, 需要联网; 无网可下载echarts.min.js放入WebContent/js/并修改引用
5. **Tomcat 10+**: 需把 `javax.servlet` 全部替换为 `jakarta.servlet` (本项目按Tomcat 8/9编写)
