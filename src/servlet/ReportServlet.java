package servlet;

import dao.ScoreDao;
import dao.StudentDao;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * 个人成绩单: /student/report
 * 汇总学生信息 + 各科期末成绩 + 总分排名, 页面可Ctrl+P打印
 */
@WebServlet("/student/report")
public class ReportServlet extends HttpServlet {

    private final ScoreDao scoreDao = new ScoreDao();
    private final StudentDao studentDao = new StudentDao();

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

        Map<String, Object> student = studentDao.findById(studentId);
        String className = studentDao.findClassNameByStudent(studentId);
        List<Map<String, Object>> scores = scoreDao.myScores(studentId, term);

        // 只保留期末成绩用于成绩单
        java.util.List<Map<String, Object>> finals = new java.util.ArrayList<>();
        for (Map<String, Object> s : scores) {
            if ("期末".equals(s.get("exam_type"))) {
                finals.add(s);
            }
        }

        double total = scoreDao.totalScore(studentId, term, "期末");
        int rank = scoreDao.totalRank(studentId, term, "期末");

        request.setAttribute("student", student);
        request.setAttribute("className", className);
        request.setAttribute("finals", finals);
        request.setAttribute("total", total);
        request.setAttribute("rank", rank);
        request.setAttribute("term", term);
        request.getRequestDispatcher("/jsp/student/report.jsp").forward(request, response);
    }
}
