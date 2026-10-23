package filter;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * 登录 + 权限拦截过滤器
 * 规则:
 *   1. 未登录 -> 跳转login.jsp
 *   2. /admin/*    仅管理员
 *   3. /teacher/*  教师或管理员
 *   4. /student/*  仅学生
 *   5. 登录页/登录接口/静态资源放行
 */
@WebFilter("/*")
public class LoginFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) resp;
        String uri = request.getRequestURI();
        String ctx = request.getContextPath();
        String path = uri.substring(ctx.length());   // 去掉项目名前缀, 如 /admin/student

        // ---- 放行: 登录相关 + 静态资源 ----
        if (path.equals("/login") || path.equals("/login.jsp") || path.equals("/logout")
                || path.startsWith("/js/") || path.startsWith("/css/")
                || path.equals("/favicon.ico")) {
            chain.doFilter(request, response);
            return;
        }

        // ---- 检查登录 (根路径 / 未登录时也跳登录页) ----
        HttpSession session = request.getSession(false);
        Object role = session == null ? null : session.getAttribute("role");
        if (role == null) {
            response.sendRedirect(ctx + "/login.jsp");
            return;
        }

        // 已登录访问根路径 -> 进首页
        if (path.equals("/") || path.equals("/index.jsp")) {
            chain.doFilter(request, response);
            return;
        }

        // ---- 按路径检查角色 ----
        String r = (String) role;
        boolean ok = true;
        if (path.startsWith("/admin/") && !"admin".equals(r)) {
            ok = false;
        } else if (path.startsWith("/teacher/") && !"admin".equals(r) && !"teacher".equals(r)) {
            ok = false;
        } else if (path.startsWith("/student/") && !"student".equals(r)) {
            ok = false;
        } else if (path.startsWith("/jsp/admin/") && !"admin".equals(r)) {
            ok = false;
        } else if (path.startsWith("/jsp/teacher/") && !"admin".equals(r) && !"teacher".equals(r)) {
            ok = false;
        } else if (path.startsWith("/jsp/student/") && !"student".equals(r)) {
            ok = false;
        }

        if (!ok) {
            response.setContentType("text/html;charset=UTF-8");
            response.getWriter().write("<h3 style='text-align:center;margin-top:100px;color:red'>"
                    + "无权限访问该页面! <a href='" + ctx + "/index.jsp'>返回首页</a></h3>");
            return;
        }

        chain.doFilter(request, response);
    }

    @Override public void init(FilterConfig config) {}
    @Override public void destroy() {}
}
