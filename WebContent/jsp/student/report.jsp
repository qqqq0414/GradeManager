<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>个人成绩单</title>

    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css?v=2">
</head>
<body>
<div class="actions"><button onclick="window.print()">打印成绩单 (Ctrl+P)</button></div>

<div class="sheet">
    <h1>学生成绩单</h1>
    <div class="sub-title">学期：${term}</div>
    <div class="info">
        <span>学号：${student.student_no}</span>
        <span>姓名：${student.name}</span>
        <span>班级：${className}</span>
    </div>
    <table>
        <tr><th>序号</th><th>课程</th><th>成绩</th><th>等级</th></tr>
        <c:forEach items="${finals}" var="f" varStatus="vs">
        <tr>
            <td>${vs.count}</td>
            <td>${f.course_name}</td>
            <td>${f.score}</td>
            <td>
                <c:choose>
                    <c:when test="${f.score >= 90}">优秀</c:when>
                    <c:when test="${f.score >= 80}">良好</c:when>
                    <c:when test="${f.score >= 70}">中等</c:when>
                    <c:when test="${f.score >= 60}">及格</c:when>
                    <c:otherwise>不及格</c:otherwise>
                </c:choose>
            </td>
        </tr>
        </c:forEach>
        <tr class="total-row">
            <td colspan="2">总分</td>
            <td>${total}</td>
            <td>全班第 ${rank} 名</td>
        </tr>
    </table>
    <div class="sign">
        <span>班主任签字：__________</span>
        <span>日期：__________</span>
    </div>
</div>
</body>
</html>
