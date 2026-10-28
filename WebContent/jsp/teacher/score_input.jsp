<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>成绩录入</title>

    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css?v=2">
</head>
<body>
<a class="back" href="${pageContext.request.contextPath}/index.jsp">← 返回首页</a>
<h2>成绩录入 / 修改</h2>

<div class="card">
    <form action="${pageContext.request.contextPath}/teacher/scoreInput" method="get">
        <select name="classId" required>
            <option value="">--选择班级--</option>
            <c:forEach items="${classList}" var="c">
                <option value="${c.id}" ${selClassId == c.id ? 'selected' : ''}>${c.class_name}</option>
            </c:forEach>
        </select>
        <select name="courseId" required>
            <option value="">--选择课程--</option>
            <c:forEach items="${courseList}" var="cu">
                <option value="${cu.id}" ${selCourseId == cu.id ? 'selected' : ''}>${cu.course_name}</option>
            </c:forEach>
        </select>
        <input type="text" name="term" value="${selTerm}" placeholder="学期">
        <select name="examType">
            <option value="期中" ${selExamType == '期中' ? 'selected' : ''}>期中</option>
            <option value="期末" ${selExamType == '期末' ? 'selected' : ''}>期末</option>
        </select>
        <button type="submit">查 询</button>
    </form>
</div>

<div class="card">
    <h3 style="margin-bottom:12px;font-size:15px">Excel 批量导入</h3>
    <form action="${pageContext.request.contextPath}/teacher/import" method="post" enctype="multipart/form-data">
        <select name="courseId" required>
            <option value="">--选择课程--</option>
            <c:forEach items="${courseList}" var="cu">
                <option value="${cu.id}" ${selCourseId == cu.id ? 'selected' : ''}>${cu.course_name}</option>
            </c:forEach>
        </select>
        <input type="text" name="term" value="${selTerm}" placeholder="学期">
        <select name="examType">
            <option value="期中" ${selExamType == '期中' ? 'selected' : ''}>期中</option>
            <option value="期末" ${selExamType == '期末' ? 'selected' : ''}>期末</option>
        </select>
        <input type="file" name="file" accept=".xls" required>
        <button type="submit">导入</button>
    </form>
    <p class="tip">模板格式：第1列学号、第2列姓名、第3列成绩。建议先"导出当前成绩表"作为模板，改好分数再导入，学号不存在的行会被跳过。</p>
</div>

<c:if test="${not empty scoreRows}">
<div class="card">
    <form action="${pageContext.request.contextPath}/teacher/scoreInput" method="post">
        <input type="hidden" name="classId" value="${selClassId}">
        <input type="hidden" name="courseId" value="${selCourseId}">
        <input type="hidden" name="term" value="${selTerm}">
        <input type="hidden" name="examType" value="${selExamType}">
        <table>
            <tr><th>学号</th><th>姓名</th><th>成绩(空=缺考)</th></tr>
            <c:forEach items="${scoreRows}" var="r">
            <tr>
                <td>${r.student_no}</td>
                <td>${r.name}</td>
                <td><input type="text" name="studentId_${r.student_id}" value="${r.score}"></td>
            </tr>
            </c:forEach>
        </table>
        <br>
        <button type="submit">批量保存</button>
        <a href="${pageContext.request.contextPath}/teacher/export?classId=${selClassId}&courseId=${selCourseId}&term=${selTerm}&examType=${selExamType}">
            <button type="button" class="orange">导出当前成绩表(Excel)</button>
        </a>
        <p class="tip">提示：重复录入同一条(学生+课程+学期+考试类型)会自动覆盖更新，不会产生重复数据。</p>
    </form>
</div>
</c:if>

<c:if test="${empty scoreRows}">
<div class="card"><div class="empty">请选择班级和课程后点"查询"，列出全班学生后即可录入成绩</div></div>
</c:if>

</body>
</html>
