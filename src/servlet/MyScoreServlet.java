package servlet;

import dao.ScoreDao;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * 学生成绩查询: /student/myScore
 * 显示: 各科期中/期末成绩, 总分, 总分排名, 各科单科排名
 */
@WebServlet("/student/myScore")
public class MyScoreServlet extends HttpServlet {

    private final ScoreDao scoreDao = new ScoreDao();
    // 课程名 -> 课程id 映射(只查一次)
    private java.util.Map<String, Object> courseIdMap;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Object sidObj = request.getSession().getAttribute("studentId");
        if (sidObj == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }
        int studentId = ((Number) sidObj).intValue();
        String term = request.getParameter("term");
        if (term == null || term.isEmpty()) term = "2025-2026-1";

        List<Map<String, Object>> scores = scoreDao.myScores(studentId, term);
        double total = scoreDao.totalScore(studentId, term, "期末");
        int rank = scoreDao.totalRank(studentId, term, "期末");

        // 计算各科期末单科排名, 放入scores对应行
        for (Map<String, Object> s : scores) {
            if ("期末".equals(s.get("exam_type"))) {
                int courseId = courseIdOf(s);
                s.put("course_rank", rankOf(courseId, studentId, term));
            }
        }

        request.setAttribute("scores", scores);
        request.setAttribute("total", total);
        request.setAttribute("rank", rank);
        request.setAttribute("term", term);
        request.getRequestDispatcher("/jsp/student/my_score.jsp").forward(request, response);
    }

    /** myScores查询没有带course_id, 这里用课程名反查 (只查一次库) */
    private int courseIdOf(Map<String, Object> s) {
        if (courseIdMap == null) {
            courseIdMap = new java.util.HashMap<>();
            for (Map<String, Object> c : new dao.CourseDao().listSimple()) {
                courseIdMap.put(String.valueOf(c.get("course_name")), c.get("id"));
            }
        }
        Object id = courseIdMap.get(String.valueOf(s.get("course_name")));
        return id == null ? -1 : ((Number) id).intValue();
    }

    private int rankOf(int courseId, int studentId, String term) {
        if (courseId <= 0) return -1;
        return scoreDao.courseRank(studentId, courseId, term, "期末");
    }
}
