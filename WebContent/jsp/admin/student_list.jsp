<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>学生管理</title>

    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css?v=2">
</head>
<body>
<a class="back" href="${pageContext.request.contextPath}/index.jsp">← 返回首页</a>
<h2>学生管理 <small style="font-size:13px;color:#95a5a6">新增学生自动创建登录账号(学号/123456)</small></h2>

<div class="card">
    <form action="${pageContext.request.contextPath}/admin/student" method="post" onsubmit="return check()">
        <input type="hidden" name="id" id="id">
        <input type="text" name="studentNo" id="studentNo" placeholder="学号" required>
        <input type="text" name="name" id="name" placeholder="姓名" required>
        <select name="classId" id="classId">
            <c:forEach items="${classList}" var="c">
                <option value="${c.id}">${c.class_name}</option>
            </c:forEach>
        </select>
        <button type="submit">保 存</button>
        <button type="button" class="gray" onclick="resetForm()">清空</button>
    </form>
</div>

<div class="card">
    <table>
        <tr><th>学号</th><th>姓名</th><th>班级</th><th>登录账号</th><th>操作</th></tr>
        <c:forEach items="${studentList}" var="s">
        <tr data-no="${s.student_no}" data-name="${s.name}" data-class="${s.class_id}">
            <td>${s.student_no}</td>
            <td>${s.name}</td>
            <td>${s.class_name}</td>
            <td>${s.student_no} / 123456</td>
            <td>
                <a href="#" onclick="fillEdit(this)">编辑</a>
                <a class="del" href="${pageContext.request.contextPath}/admin/student?action=del&id=${s.id}" onclick="return confirm('确定删除该学生及其账号、成绩?')">删除</a>
            </td>
        </tr>
        </c:forEach>
        <c:if test="${empty studentList}"><tr><td colspan="5" style="text-align:center;color:#95a5a6">暂无学生</td></tr></c:if>
    </table>
</div>

<script>
    function fillEdit(link) {
        var tr = link.parentNode.parentNode;
        // 用隐藏方式获取行数据(编辑时从行内文本取)
        var cells = tr.cells;
        document.getElementById('studentNo').value = cells[0].textContent.trim();
        document.getElementById('name').value = cells[1].textContent.trim();
        document.getElementById('classId').value = tr.dataset.class;
        // id从删除链接URL里取
        var delHref = tr.querySelector('a.del').getAttribute('href');
        document.getElementById('id').value = delHref.match(/id=(\d+)/)[1];
    }
    function resetForm() {
        document.getElementById('id').value = '';
        document.getElementById('studentNo').value = '';
        document.getElementById('name').value = '';
    }
    function check() {
        var id = document.getElementById('id').value;
        if (id) return confirm('确认修改该学生信息?');
        return true;
    }
</script>
</body>
</html>
