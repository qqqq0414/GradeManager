package servlet;

import dao.ClassDao;
import dao.CourseDao;
import dao.StatDao;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

/**
 * 统计: /teacher/stat
 * 选 班级+课程+学期+考试类型 -> 平均分/及格率/最高最低/分数段分布
 */
@WebServlet("/teacher/stat")
public class StatServlet extends HttpServlet {

    private final ClassDao classDao = new ClassDao();
    private final CourseDao courseDao = new CourseDao();
    private final StatDao statDao = new StatDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("classList", classDao.listSimple());
        request.setAttribute("courseList", courseDao.listSimple());

        String classId = request.getParameter("classId");
        String courseId = request.getParameter("courseId");
        String term = request.getParameter("term");
        String examType = request.getParameter("examType");
        if (examType == null || examType.isEmpty()) examType = "期末";
        if (term == null || term.isEmpty()) term = "2025-2026-1";

        if (classId != null && courseId != null && !classId.isEmpty() && !courseId.isEmpty()) {
            Map<String, Object> stat = statDao.courseStat(
                    Integer.parseInt(classId), Integer.parseInt(courseId), term, examType);
            request.setAttribute("stat", stat);
        }

        request.setAttribute("selClassId", classId == null ? "" : classId);
        request.setAttribute("selCourseId", courseId == null ? "" : courseId);
        request.setAttribute("selTerm", term);
        request.setAttribute("selExamType", examType);
        request.getRequestDispatcher("/jsp/teacher/stat.jsp").forward(request, response);
    }
}
