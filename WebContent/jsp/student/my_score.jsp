<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>我的成绩</title>

    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css?v=2">
</head>
<body>
<a class="back" href="${pageContext.request.contextPath}/index.jsp">← 返回首页</a>
<h2>我的成绩 <small style="font-size:13px;color:#95a5a6">学期: ${term}</small></h2>

<div class="card">
    <div class="kpis">
        <div class="kpi"><div class="label">期末总分</div><div class="num">${total}</div></div>
        <div class="kpi"><div class="label">总分排名(全班)</div><div class="num">第 ${rank} 名</div></div>
        <div class="kpi"><div class="label">考试科目</div><div class="num">4</div></div>
    </div>
</div>

<div class="card">
    <table>
        <tr><th>课程</th><th>考试类型</th><th>成绩</th><th>单科排名</th><th>等级</th></tr>
        <c:forEach items="${scores}" var="s">
        <tr>
            <td>${s.course_name}</td>
            <td>${s.exam_type}</td>
            <td class="${s.score >= 60 ? 'good' : 'fail'}">${s.score}</td>
            <td>
                <c:choose>
                    <c:when test="${s.exam_type == '期末' && s.course_rank > 0}">第 ${s.course_rank} 名</c:when>
                    <c:when test="${s.exam_type == '期末'}">-</c:when>
                    <c:otherwise>-</c:otherwise>
                </c:choose>
            </td>
            <td>
                <c:choose>
                    <c:when test="${s.score >= 90}">优秀</c:when>
                    <c:when test="${s.score >= 80}">良好</c:when>
                    <c:when test="${s.score >= 70}">中等</c:when>
                    <c:when test="${s.score >= 60}">及格</c:when>
                    <c:otherwise><span style="color:red">不及格</span></c:otherwise>
                </c:choose>
            </td>
        </tr>
        </c:forEach>
    </table>
    <p class="tip">排名采用"并列排名"：分数相同名次相同；单科排名为期末考试排名。</p>
</div>
</body>
</html>
