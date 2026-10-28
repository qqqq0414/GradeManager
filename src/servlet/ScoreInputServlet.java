package servlet;

import dao.ClassDao;
import dao.CourseDao;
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
 * 成绩录入/修改: /teacher/scoreInput
 *   GET              -> 筛选表单(班级+课程+学期+考试类型), 选中后列出全班学生成绩
 *   POST             -> 批量保存(表单: studentId_xx=成绩)
 */
@WebServlet("/teacher/scoreInput")
public class ScoreInputServlet extends HttpServlet {

    private final ClassDao classDao = new ClassDao();
    private final CourseDao courseDao = new CourseDao();
    private final ScoreDao scoreDao = new ScoreDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // 下拉框数据
        request.setAttribute("classList", classDao.listSimple());
        request.setAttribute("courseList", courseDao.listSimple());

        // 筛选条件(可能为空)
        String classId = request.getParameter("classId");
        String courseId = request.getParameter("courseId");
        String term = request.getParameter("term");
        String examType = request.getParameter("examType");
        if (examType == null || examType.isEmpty()) {
            examType = "期末";   // 默认期末
        }
        if (term == null || term.isEmpty()) {
            term = "2025-2026-1";
        }

        if (classId != null && courseId != null && !classId.isEmpty() && !courseId.isEmpty()) {
            List<Map<String, Object>> rows = scoreDao.listByCondition(
                    Integer.parseInt(classId), Integer.parseInt(courseId), term, examType);
            request.setAttribute("scoreRows", rows);
        }

        request.setAttribute("selClassId", classId == null ? "" : classId);
        request.setAttribute("selCourseId", courseId == null ? "" : courseId);
        request.setAttribute("selTerm", term);
        request.setAttribute("selExamType", examType);
        request.getRequestDispatcher("/jsp/teacher/score_input.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String classId = request.getParameter("classId");
        String courseId = request.getParameter("courseId");
        String term = request.getParameter("term");
        String examType = request.getParameter("examType");

        // 表单参数形如: studentId_1=88.5  studentId_2=  (空=缺考, 清空成绩)
        java.util.Enumeration<String> names = request.getParameterNames();
        int courseIdInt = Integer.parseInt(courseId);
        while (names.hasMoreElements()) {
            String name = names.nextElement();
            if (name.startsWith("studentId_")) {
                int studentId = Integer.parseInt(name.substring("studentId_".length()));
                String val = request.getParameter(name);
                Double score = null;
                if (val != null && !val.trim().isEmpty()) {
                    try {
                        score = Double.parseDouble(val.trim());
                        if (score < 0 || score > 100) continue;   // 非法分数跳过
                    } catch (NumberFormatException e) {
                        continue;
                    }
                }
                scoreDao.saveOrUpdate(studentId, courseIdInt, term, examType, score);
            }
        }
        response.sendRedirect(request.getContextPath() + "/teacher/scoreInput?classId=" + classId
                + "&courseId=" + courseId + "&term=" + term + "&examType=" + examType);
    }
}
