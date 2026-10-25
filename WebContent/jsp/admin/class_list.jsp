<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>班级管理</title>

    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css?v=2">
</head>
<body>
<a class="back" href="${pageContext.request.contextPath}/index.jsp">← 返回首页</a>
<h2>班级管理</h2>

<div class="card">
    <form action="${pageContext.request.contextPath}/admin/class" method="post">
        <input type="hidden" name="id" id="id">
        <input type="text" name="className" id="className" placeholder="班级名, 如: 软工2303班" required>
        <select name="teacherId" id="teacherId">
            <option value="">--不指定班主任--</option>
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
        <tr><th>班级名</th><th>班主任</th><th>操作</th></tr>
        <c:forEach items="${classList}" var="c">
        <tr>
            <td>${c.class_name}</td>
            <td>${empty c.teacher_name ? '-' : c.teacher_name}</td>
            <td>
                <a href="#" onclick="fillEdit(this, '${c.class_name}', '${c.teacher_id}', '${c.id}')">编辑</a>
                <a class="del" href="${pageContext.request.contextPath}/admin/class?action=del&id=${c.id}"
                   onclick="return confirm('删除班级会连带删除该班所有学生/账号/成绩, 确定?')">删除</a>
            </td>
        </tr>
        </c:forEach>
        <c:if test="${empty classList}"><tr><td colspan="3" style="text-align:center;color:#95a5a6">暂无班级</td></tr></c:if>
    </table>
    <p class="warn">提示：删除班级会一并删除班内学生的登录账号和全部成绩，操作前请确认。</p>
</div>

<script>
    function fillEdit(link, name, tid, id) {
        document.getElementById('id').value = id;
        document.getElementById('className').value = name;
        document.getElementById('teacherId').value = tid || '';
    }
    function resetForm() {
        document.getElementById('id').value = '';
        document.getElementById('className').value = '';
        document.getElementById('teacherId').value = '';
    }
</script>
</body>
</html>
