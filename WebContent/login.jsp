<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>登录 - 班级学生成绩管理系统</title>
    
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css?v=2">
</head>
<body class="login-body">
<div class="login-box">
    <h2>班级学生成绩管理系统</h2>
    <div class="sub">Java EE 课程设计</div>
    <% if (request.getAttribute("error") != null) { %>
        <div class="error"><%= request.getAttribute("error") %></div>
    <% } %>
    <form action="login" method="post">
        <input type="text" name="username" placeholder="用户名 / 学号" required>
        <input type="password" name="password" placeholder="密码" required>
        <button type="submit">登 录</button>
    </form>
    <div class="tip">
        测试账号：管理员 admin/123456<br>
        教师 teacher01/123456　学生 student01/123456
    </div>
</div>
</body>
</html>
