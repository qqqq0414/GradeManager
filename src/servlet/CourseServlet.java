package servlet;

import dao.CourseDao;
import dao.ScoreDao;
import dao.UserDao;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/** 课程管理: /admin/course */
@WebServlet("/admin/course")
public class CourseServlet extends HttpServlet {

    private final CourseDao courseDao = new CourseDao();
    private final ScoreDao scoreDao = new ScoreDao();
    private final UserDao userDao = new UserDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if ("del".equals(action)) {
            int id = Integer.parseInt(request.getParameter("id"));
            scoreDao.deleteByCourse(id);   // 先删该课程全部成绩
            courseDao.delete(id);
            response.sendRedirect(request.getContextPath() + "/admin/course");
            return;
        }
        request.setAttribute("courseList", courseDao.list());
        request.setAttribute("teacherList", userDao.listTeachers());
        request.getRequestDispatcher("/jsp/admin/course_list.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String id = request.getParameter("id");
        String courseName = request.getParameter("courseName");
        String teacherId = request.getParameter("teacherId");
        Integer tid = (teacherId == null || teacherId.isEmpty()) ? null : Integer.parseInt(teacherId);

        if (id == null || id.isEmpty()) {
            courseDao.add(courseName, tid);
        } else {
            courseDao.update(Integer.parseInt(id), courseName, tid);
        }
        response.sendRedirect(request.getContextPath() + "/admin/course");
    }
}
