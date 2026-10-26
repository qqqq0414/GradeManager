<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>课程管理</title>

    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css?v=2">
</head>
<body>
<a class="back" href="${pageContext.request.contextPath}/index.jsp">← 返回首页</a>
<h2>课程管理</h2>

<div class="card">
    <form action="${pageContext.request.contextPath}/admin/course" method="post">
        <input type="hidden" name="id" id="id">
        <input type="text" name="courseName" id="courseName" placeholder="课程名, 如: 计算机网络" required>
        <select name="teacherId" id="teacherId">
            <option value="">--不指定授课教师--</option>
            <c:forEach items="${teacherList}" var="t">
                <option value="${t.id}">${t.real_name}</option>
            </c:forEach>
        </select>
        <button type="submit">保 存</button>
        <button type="button" class="gray" onclick="resetForm()">清空</button>
    </form>
</div>

<div class="card">
    <table>
        <tr><th>课程名</th><th>授课教师</th><th>操作</th></tr>
        <c:forEach items="${courseList}" var="cu">
        <tr>
            <td>${cu.course_name}</td>
            <td>${empty cu.teacher_name ? '-' : cu.teacher_name}</td>
            <td>
                <a href="#" onclick="fillEdit(this, '${cu.course_name}', '${cu.teacher_id}', '${cu.id}')">编辑</a>
                <a class="del" href="${pageContext.request.contextPath}/admin/course?action=del&id=${cu.id}"
                   onclick="return confirm('删除课程会连带删除该课程全部成绩, 确定?')">删除</a>
            </td>
        </tr>
        </c:forEach>
        <c:if test="${empty courseList}"><tr><td colspan="3" style="text-align:center;color:#95a5a6">暂无课程</td></tr></c:if>
    </table>
</div>

<script>
    function fillEdit(link, name, tid, id) {
        document.getElementById('id').value = id;
        document.getElementById('courseName').value = name;
        document.getElementById('teacherId').value = tid || '';
    }
    function resetForm() {
        document.getElementById('id').value = '';
        document.getElementById('courseName').value = '';
        document.getElementById('teacherId').value = '';
    }
</script>
</body>
</html>
