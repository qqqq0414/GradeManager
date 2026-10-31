package servlet;

import dao.ScoreDao;
import dao.StatDao;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * 图表数据接口: /chartData?type=xxx
 * 返回JSON, 供JSP里的ECharts使用 (手写JSON, 无需额外jar)
 *   type=classAvg 各班级平均分柱状图
 *   type=passBar  各班级及格/不及格人数柱状图
 *   type=dist     分数段分布饼图
 *   type=trend    个人单科期中->期末折线
 *   type=radar    个人各科期末雷达图
 */
@WebServlet("/chartData")
public class ChartDataServlet extends HttpServlet {

    private final StatDao statDao = new StatDao();
    private final ScoreDao scoreDao = new ScoreDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");

        String type = request.getParameter("type");
        String term = request.getParameter("term");
        String examType = request.getParameter("examType");
        if (term == null || term.isEmpty()) term = "2025-2026-1";
        if (examType == null || examType.isEmpty()) examType = "期末";

        String json;
        switch (type == null ? "" : type) {
            case "classAvg": {
                int courseId = Integer.parseInt(request.getParameter("courseId"));
                List<Map<String, Object>> list = statDao.classAvgByCourse(courseId, term, examType);
                json = toNameValueArray(list, "class_name", "avg_score");
                break;
            }
            case "passBar": {
                int courseId = Integer.parseInt(request.getParameter("courseId"));
                List<Map<String, Object>> list = statDao.classPassByCourse(courseId, term, examType);
                json = toPassArray(list);
                break;
            }
            case "dist": {
                int classId = Integer.parseInt(request.getParameter("classId"));
                int courseId = Integer.parseInt(request.getParameter("courseId"));
                Map<String, Object> stat = statDao.courseStat(classId, courseId, term, examType);
                if (stat == null) stat = new java.util.HashMap<>();
                json = "["
                        + "{\"name\":\"优秀(90+)\",\"value\":" + nvl(stat.get("s_excellent")) + "},"
                        + "{\"name\":\"良好(80-89)\",\"value\":" + nvl(stat.get("s_good")) + "},"
                        + "{\"name\":\"中等(70-79)\",\"value\":" + nvl(stat.get("s_medium")) + "},"
                        + "{\"name\":\"及格(60-69)\",\"value\":" + nvl(stat.get("s_pass")) + "},"
                        + "{\"name\":\"不及格(<60)\",\"value\":" + nvl(stat.get("s_fail")) + "}]";
                break;
            }
            case "trend": {
                int studentId = Integer.parseInt(request.getParameter("studentId"));
                int courseId = Integer.parseInt(request.getParameter("courseId"));
                List<Map<String, Object>> list = scoreDao.trendByCourse(studentId, courseId, term);
                json = toNameValueArray(list, "exam_type", "score");
                break;
            }
            case "radar": {
                int studentId = Integer.parseInt(request.getParameter("studentId"));
                List<Map<String, Object>> list = scoreDao.finalScores(studentId, term);
                json = toNameValueArray(list, "course_name", "score");
                break;
            }
            default:
                json = "[]";
        }
        response.getWriter().write(json);
    }

    // 转成 [{name:xxx,value:xxx}, ...]
    private String toNameValueArray(List<Map<String, Object>> list, String nameKey, String valueKey) {
        StringBuilder sb = new StringBuilder("[");
        for (Map<String, Object> row : list) {
            sb.append("{\"name\":\"").append(row.get(nameKey))
              .append("\",\"value\":").append(row.get(valueKey)).append("},");
        }
        if (sb.length() > 1) sb.setLength(sb.length() - 1);   // 去掉末尾逗号
        return sb.append("]").toString();
    }

    // 转成 [{name:xxx, pass:xxx, fail:xxx}, ...]
    private String toPassArray(List<Map<String, Object>> list) {
        StringBuilder sb = new StringBuilder("[");
        for (Map<String, Object> row : list) {
            sb.append("{\"name\":\"").append(row.get("class_name"))
              .append("\",\"pass\":").append(nvl(row.get("pass_cnt")))
              .append(",\"fail\":").append(nvl(row.get("fail_cnt"))).append("},");
        }
        if (sb.length() > 1) sb.setLength(sb.length() - 1);
        return sb.append("]").toString();
    }

    private long nvl(Object o) {
        return o == null ? 0 : ((Number) o).longValue();
    }
}
