package servlet;

import dao.CourseDao;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 学生成绩图表页: /student/myChart
 * 数据由前端ajax从 /chartData 动态获取, 这里只提供课程下拉列表
 */
@WebServlet("/student/myChart")
public class MyChartServlet extends HttpServlet {

    private final CourseDao courseDao = new CourseDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("courseList", courseDao.listSimple());
        request.getRequestDispatcher("/jsp/student/my_chart.jsp").forward(request, response);
    }
}
