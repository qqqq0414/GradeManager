<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>成绩图表</title>
<script src="https://cdn.staticfile.org/echarts/5.4.3/echarts.min.js"></script>

    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css?v=2">
</head>
<body>
<a class="back" href="${pageContext.request.contextPath}/index.jsp">← 返回首页</a>
<h2>成绩图表分析</h2>

<div class="card">
    <div class="charts">
        <div id="chartRadar" class="chart-box"></div>
        <div id="chartBar" class="chart-box"></div>
        <div id="chartTrend" class="chart-box"></div>
    </div>
    <div style="margin-top:10px">
        单科走势课程:
        <select id="courseSel">
            <c:forEach items="${courseList}" var="cu">
                <option value="${cu.id}">${cu.course_name}</option>
            </c:forEach>
        </select>
    </div>
    <p class="tip">雷达图：各科期末成绩均衡度；柱状图：期末各科成绩对比；折线图：所选课程期中→期末走势。</p>
</div>

<script>
    var ctx = '<%= request.getContextPath() %>';
    var studentId = '${studentId}';
    var term = '2025-2026-1';

    function base(domId, title) {
        var chart = echarts.init(document.getElementById(domId));
        chart.setOption({ title: { text: title, left: 'center' } });
        window.addEventListener('resize', () => chart.resize());
        return chart;
    }

    // 1. 雷达图
    fetch(ctx + '/chartData?type=radar&studentId=' + studentId + '&term=' + term)
        .then(r => r.json()).then(data => {
            var chart = base('chartRadar', '各科均衡度(雷达图)');
            chart.setOption({
                tooltip: {},
                radar: {
                    indicator: data.map(d => ({ name: d.name, max: 100 })),
                    radius: '60%'
                },
                series: [{
                    type: 'radar',
                    data: [{ value: data.map(d => d.value), name: '期末成绩',
                            areaStyle: { color: 'rgba(52,152,219,.3)' } }]
                }]
            });
        });

    // 2. 期末各科柱状图
    fetch(ctx + '/chartData?type=radar&studentId=' + studentId + '&term=' + term)
        .then(r => r.json()).then(data => {
            var chart = base('chartBar', '期末各科成绩(柱状图)');
            chart.setOption({
                tooltip: {},
                xAxis: { type: 'category', data: data.map(d => d.name) },
                yAxis: { type: 'value', min: 0, max: 100 },
                series: [{
                    type: 'bar', data: data.map(d => d.value),
                    itemStyle: { color: d => d.value >= 60 ? '#27ae60' : '#e74c3c' },
                    label: { show: true, position: 'top' }
                }]
            });
        });

    // 3. 单科走势折线图(可切换课程)
    function loadTrend(courseId) {
        fetch(ctx + '/chartData?type=trend&studentId=' + studentId + '&courseId=' + courseId + '&term=' + term)
            .then(r => r.json()).then(data => {
                var chart = echarts.getInstanceByDom(document.getElementById('chartTrend'));
                if (!chart) chart = base('chartTrend', '单科成绩走势(折线图)');
                chart.setOption({
                    tooltip: {},
                    xAxis: { type: 'category', data: data.map(d => d.name) },
                    yAxis: { type: 'value', min: 0, max: 100 },
                    series: [{
                        type: 'line', data: data.map(d => d.value), smooth: true,
                        lineStyle: { width: 3, color: '#e67e22' },
                        itemStyle: { color: '#e67e22' },
                        areaStyle: { color: 'rgba(230,126,34,.15)' }
                    }]
                });
            });
    }
    document.getElementById('courseSel').addEventListener('change', function() {
        loadTrend(this.value);
    });
    loadTrend(document.getElementById('courseSel').value);
</script>
</body>
</html>
