<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>统计分析</title>
<script src="https://cdn.staticfile.org/echarts/5.4.3/echarts.min.js"></script>

    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css?v=2">
</head>
<body>
<a class="back" href="${pageContext.request.contextPath}/index.jsp">← 返回首页</a>
<h2>统计分析</h2>

<div class="card">
    <form action="${pageContext.request.contextPath}/teacher/stat" method="get">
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
        <input type="text" name="term" value="${selTerm}">
        <select name="examType">
            <option value="期中" ${selExamType == '期中' ? 'selected' : ''}>期中</option>
            <option value="期末" ${selExamType == '期末' ? 'selected' : ''}>期末</option>
        </select>
        <button type="submit">统 计</button>
    </form>
</div>

<c:if test="${not empty stat}">
<div class="card">
    <div class="kpis">
        <div class="kpi"><div class="label">参考人数</div><div class="num">${stat.total}</div></div>
        <div class="kpi"><div class="label">平均分</div><div class="num">${stat.avg_score}</div></div>
        <div class="kpi"><div class="label">及格率</div><div class="num">${stat.pass_rate}%</div></div>
        <div class="kpi"><div class="label">最高分</div><div class="num">${stat.max_score}</div></div>
        <div class="kpi"><div class="label">最低分</div><div class="num">${stat.min_score}</div></div>
    </div>
    <br>
    <table>
        <tr><th>分数段</th><th>优秀(90+)</th><th>良好(80-89)</th><th>中等(70-79)</th><th>及格(60-69)</th><th>不及格(&lt;60)</th></tr>
        <tr>
            <td>人数</td>
            <td>${stat.s_excellent}</td><td>${stat.s_good}</td><td>${stat.s_medium}</td>
            <td>${stat.s_pass}</td><td>${stat.s_fail}</td>
        </tr>
    </table>
</div>

<div class="card">
    <div class="charts">
        <div id="chartDist" class="chart-box"></div>
        <div id="chartAvg" class="chart-box"></div>
    </div>
</div>
</c:if>

<c:if test="${empty stat}">
<div class="card"><div class="empty">选择班级和课程后点"统计"，查看平均分、及格率、分数段分布与图表</div></div>
</c:if>

<script>
    var ctx = '<%= request.getContextPath() %>';
    var term = '${selTerm}';
    var examType = '${selExamType}';
    var classId = '${selClassId}';
    var courseId = '${selCourseId}';

    function loadChart(id, url, optionBuilder) {
        fetch(url).then(r => r.json()).then(data => {
            var chart = echarts.init(document.getElementById(id));
            chart.setOption(optionBuilder(data));
            window.addEventListener('resize', () => chart.resize());
        });
    }

    if (classId && courseId) {
        // 饼图: 本班分数段分布
        loadChart('chartDist', ctx + '/chartData?type=dist&classId=' + classId + '&courseId=' + courseId
                + '&term=' + term + '&examType=' + examType, function(data) {
            return {
                title: { text: '分数段分布', left: 'center' },
                tooltip: { trigger: 'item' },
                series: [{
                    type: 'pie', radius: '60%', data: data,
                    label: { formatter: '{b}: {c}人 ({d}%)' }
                }]
            };
        });

        // 柱状图: 各班级该课程平均分对比
        loadChart('chartAvg', ctx + '/chartData?type=classAvg&courseId=' + courseId
                + '&term=' + term + '&examType=' + examType, function(data) {
            return {
                title: { text: '各班级平均分对比', left: 'center' },
                tooltip: {},
                xAxis: { type: 'category', data: data.map(d => d.name) },
                yAxis: { type: 'value', min: 0, max: 100 },
                series: [{
                    type: 'bar', data: data.map(d => d.value),
                    itemStyle: { color: '#3498db' },
                    label: { show: true, position: 'top' }
                }]
            };
        });
    }
</script>
</body>
</html>
