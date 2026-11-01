<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>成绩预警</title>

    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css?v=2">
</head>
<body>
<a class="back" href="${pageContext.request.contextPath}/index.jsp">← 返回首页</a>
<h2>成绩预警</h2>

<div class="card">
    <form action="${pageContext.request.contextPath}/teacher/warn" method="get">
        <select name="classId">
            <option value="">--全部班级--</option>
            <c:forEach items="${classList}" var="c">
                <option value="${c.id}" ${selClassId == c.id ? 'selected' : ''}>${c.class_name}</option>
            </c:forEach>
        </select>
        <select name="courseId">
            <option value="">--全部课程--</option>
            <c:forEach items="${courseList}" var="cu">
                <option value="${cu.id}" ${selCourseId == cu.id ? 'selected' : ''}>${cu.course_name}</option>
            </c:forEach>
        </select>
        <input type="text" name="term" value="${selTerm}" placeholder="学期">
        预警线: <input type="number" name="line" value="${warnLine}" min="0" max="100" style="width:70px">
        <button type="submit">查 询</button>
    </form>
</div>

<div class="card">
    <p style="margin-bottom:12px">当前共 <span class="count">${warnList.size()}</span> 条成绩低于预警线 ${warnLine} 分</p>
    <table>
        <tr><th>学号</th><th>姓名</th><th>班级</th><th>课程</th><th>成绩</th><th>学期</th><th>考试类型</th></tr>
        <c:forEach items="${warnList}" var="w">
        <tr>
            <td>${w.student_no}</td>
            <td>${w.name}</td>
            <td>${w.class_name}</td>
            <td>${w.course_name}</td>
            <td class="score-warn">${w.score}</td>
            <td>${w.term}</td>
            <td>${w.exam_type}</td>
        </tr>
        </c:forEach>
        <c:if test="${empty warnList}">
            <tr><td colspan="7" class="empty">没有低于预警线的成绩，所有学生均达标</td></tr>
        </c:if>
    </table>
</div>
</body>
</html>
