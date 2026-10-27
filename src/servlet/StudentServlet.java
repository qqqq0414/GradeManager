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
import java.util.Map;

/**
 * 学生管理: /admin/student
 *   GET              -> 学生列表页
 *   GET ?action=del&id= -> 删除学生(连账号/成绩)
 *   POST             -> 新增(自动建登录账号)或修改
 */
@WebServlet("/admin/student")
public class StudentServlet extends HttpServlet {

    private final StudentDao studentDao = new StudentDao();
    private final ClassDao classDao = new ClassDao();
    private final UserDao userDao = new UserDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if ("del".equals(action)) {
            int id = Integer.parseInt(request.getParameter("id"));
            Map<String, Object> stu = findById(id);
            if (stu != null) {
                studentDao.deleteScoreByStudent(id);
                studentDao.delete(id);
                Object userId = stu.get("user_id");
                if (userId != null) {
                    userDao.delete(((Number) userId).intValue());
                }
            }
            response.sendRedirect(request.getContextPath() + "/admin/student");
            return;
        }

        request.setAttribute("studentList", studentDao.list());
        request.setAttribute("classList", classDao.listSimple());
        request.getRequestDispatcher("/jsp/admin/student_list.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String id = request.getParameter("id");
        String studentNo = request.getParameter("studentNo").trim();
        String name = request.getParameter("name").trim();
        int classId = Integer.parseInt(request.getParameter("classId"));

        if (id == null || id.isEmpty()) {
            // 新增: 学号查重 -> 建登录账号(用户名=学号, 默认密码123456) -> 建学生
            if (studentDao.findByNo(studentNo) != null) {
                response.setContentType("text/html;charset=UTF-8");
                response.getWriter().write("<script>alert('学号已存在!');history.back();</script>");
                return;
            }
            int userId = userDao.addStudentAccount(studentNo, name);
            studentDao.add(studentNo, name, classId, userId);
        } else {
            studentDao.update(Integer.parseInt(id), studentNo, name, classId);
        }
        response.sendRedirect(request.getContextPath() + "/admin/student");
    }

    private Map<String, Object> findById(int id) {
        return studentDao.findById(id);
    }
}
