<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>首页 - 班级学生成绩管理系统</title>
    
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css?v=2">
</head>
<body>
<div class="header">
    <div class="title">班级学生成绩管理系统</div>
    <div class="user">
        欢迎, ${realName} (${role == 'admin' ? '管理员' : role == 'teacher' ? '教师' : '学生'})
        <a href="logout">退出</a>
    </div>
</div>

<%-- 管理员菜单 --%>
<c:if test="${role == 'admin'}">
<div class="menu">
    <a href="admin/student">学生管理</a>
    <a href="admin/class">班级管理</a>
    <a href="admin/course">课程管理</a>
    <a href="teacher/scoreInput">成绩录入</a>
    <a href="teacher/stat">统计分析</a>
    <a href="teacher/warn">成绩预警</a>
</div>
<div class="welcome">
    <h3>管理员功能说明</h3>
    <p>① 学生管理：新增学生时自动创建登录账号（用户名=学号，默认密码123456）<br>
       ② 班级/课程管理：维护班级、课程及对应教师<br>
       ③ 成绩录入/统计/预警：管理员拥有和教师同等的查看权限</p>
</div>
</c:if>

<%-- 教师菜单 --%>
<c:if test="${role == 'teacher'}">
<div class="menu">
    <a href="teacher/scoreInput">成绩录入</a>
    <a href="teacher/stat">统计分析</a>
    <a href="teacher/warn">成绩预警</a>
    <a href="teacher/export?classId=1&courseId=1&term=2025-2026-1&examType=期末">导出成绩</a>
</div>
<div class="welcome">
    <h3>教师功能说明</h3>
    <p>① 成绩录入：选择 班级+课程+学期+考试类型，批量录入/修改全班成绩<br>
       ② 统计分析：平均分、及格率、最高/最低分、分数段分布 + ECharts图表<br>
       ③ 成绩预警：不及格（可调分数线）学生自动汇总成预警名单<br>
       ④ 导出/导入：Excel批量导出成绩表，或按模板导入</p>
</div>
</c:if>

<%-- 学生菜单 --%>
<c:if test="${role == 'student'}">
<div class="menu">
    <a href="student/myScore">我的成绩</a>
    <a href="student/myChart">成绩图表</a>
    <a href="student/report">成绩单打印</a>
</div>
<div class="welcome">
    <h3>学生功能说明</h3>
    <p>① 我的成绩：各科期中/期末成绩、总分、总分排名、单科排名<br>
       ② 成绩图表：雷达图（各科均衡度）、折线图（单科走势）、对比柱状图<br>
       ③ 成绩单：一键生成个人成绩单，可 Ctrl+P 打印</p>
</div>
</c:if>

</body>
</html>
