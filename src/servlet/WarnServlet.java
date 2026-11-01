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
import java.util.List;
import java.util.Map;

/**
 * 成绩预警: /teacher/warn
 * 可筛: 班级 / 课程 / 学期 / 预警分数线(默认60)
 */
@WebServlet("/teacher/warn")
public class WarnServlet extends HttpServlet {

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
        String line = request.getParameter("line");
        if (term == null || term.isEmpty()) term = "2025-2026-1";
        double warnLine = 60.0;
        try {
            if (line != null && !line.isEmpty()) warnLine = Double.parseDouble(line);
        } catch (NumberFormatException ignored) {}

        Integer cid = (classId == null || classId.isEmpty()) ? null : Integer.parseInt(classId);
        Integer coid = (courseId == null || courseId.isEmpty()) ? null : Integer.parseInt(courseId);
        List<Map<String, Object>> warnList = statDao.warnList(cid, coid, term, warnLine);

        request.setAttribute("warnList", warnList);
        request.setAttribute("selClassId", classId == null ? "" : classId);
        request.setAttribute("selCourseId", courseId == null ? "" : courseId);
        request.setAttribute("selTerm", term);
        request.setAttribute("warnLine", warnLine);
        request.getRequestDispatcher("/jsp/teacher/warn.jsp").forward(request, response);
    }
}
