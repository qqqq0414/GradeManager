package servlet;

import dao.ClassDao;
import dao.StudentDao;
import dao.UserDao;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * 班级管理: /admin/class
 *   GET             -> 班级列表页
 *   GET ?action=del&id= -> 删除班级(连带删班内学生/成绩/账号)
 *   POST            -> 新增或修改
 */
@WebServlet("/admin/class")
public class ClassServlet extends HttpServlet {

    private final ClassDao classDao = new ClassDao();
    private final StudentDao studentDao = new StudentDao();
    private final UserDao userDao = new UserDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if ("del".equals(action)) {
            int id = Integer.parseInt(request.getParameter("id"));
            // 先删该班学生的成绩和账号, 再删学生, 最后删班级
            List<Map<String, Object>> students = studentDao.listByClass(id);
            for (Map<String, Object> s : students) {
                int stuId = ((Number) s.get("id")).intValue();
                Object userId = s.get("user_id");
                studentDao.deleteScoreByStudent(stuId);
                studentDao.delete(stuId);
                if (userId != null) {
                    userDao.delete(((Number) userId).intValue());
                }
            }
            classDao.delete(id);
            response.sendRedirect(request.getContextPath() + "/admin/class");
            return;
        }

        // 列表页: 班级列表 + 教师下拉
        request.setAttribute("classList", classDao.list());
        request.setAttribute("teacherList", userDao.listTeachers());
        request.getRequestDispatcher("/jsp/admin/class_list.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String id = request.getParameter("id");
        String className = request.getParameter("className");
        String teacherId = request.getParameter("teacherId");
        Integer tid = (teacherId == null || teacherId.isEmpty()) ? null : Integer.parseInt(teacherId);

        if (id == null || id.isEmpty()) {
            classDao.add(className, tid);            // 新增
        } else {
            classDao.update(Integer.parseInt(id), className, tid);  // 修改
        }
        response.sendRedirect(request.getContextPath() + "/admin/class");
    }
}
