package servlet;

import dao.UserDao;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Map;

/** 登录: /login  (POST提交用户名密码) */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private final UserDao userDao = new UserDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // GET访问直接显示登录页
        request.getRequestDispatcher("/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");

        // 基本校验
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            request.setAttribute("error", "用户名和密码不能为空");
            request.getRequestDispatcher("/login.jsp").forward(request, response);
            return;
        }

        // 查数据库
        Map<String, Object> user = userDao.findByUsername(username.trim());
        if (user == null || !password.equals(String.valueOf(user.get("password")))) {
            request.setAttribute("error", "用户名或密码错误");
            request.getRequestDispatcher("/login.jsp").forward(request, response);
            return;
        }

        // 登录成功: 保存会话信息
        HttpSession session = request.getSession();
        session.setAttribute("userId", user.get("id"));
        session.setAttribute("username", user.get("username"));
        session.setAttribute("realName", user.get("real_name"));
        session.setAttribute("role", user.get("role"));

        // 学生额外保存学生id(方便查成绩)
        if ("student".equals(user.get("role"))) {
            Map<String, Object> stu = new dao.StudentDao().findByUserId(((Number) user.get("id")).intValue());
            session.setAttribute("studentId", stu == null ? null : stu.get("id"));
        }

        response.sendRedirect(request.getContextPath() + "/index.jsp");
    }
}
