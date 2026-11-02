package servlet;

import dao.ScoreDao;
import dao.StudentDao;
import util.ExcelUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.List;
import java.util.Map;

/**
 * Excel导入导出
 *   /teacher/export?classId=&courseId=&term=&examType=  导出成绩表xls
 *   /teacher/import  (POST multipart)                    上传xls批量导入
 */
@WebServlet({"/teacher/export", "/teacher/import"})
@MultipartConfig(maxFileSize = 10 * 1024 * 1024)
public class ImportExportServlet extends HttpServlet {

    private final ScoreDao scoreDao = new ScoreDao();
    private final StudentDao studentDao = new StudentDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String uri = request.getRequestURI();
        if (uri.endsWith("/export")) {
            export(request, response);
        } else {
            response.sendRedirect(request.getContextPath() + "/teacher/scoreInput");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        importExcel(request, response);
    }

    /** 导出: 按 班级+课程+学期+考试类型 导出xls */
    private void export(HttpServletRequest request, HttpServletResponse response) throws IOException {
        int classId = Integer.parseInt(request.getParameter("classId"));
        int courseId = Integer.parseInt(request.getParameter("courseId"));
        String term = request.getParameter("term");
        String examType = request.getParameter("examType");
        if (examType == null || examType.isEmpty()) examType = "期末";

        List<Map<String, Object>> rows = scoreDao.listByCondition(classId, courseId, term, examType);

        // 设置下载响应头
        response.setContentType("application/vnd.ms-excel;charset=UTF-8");
        String fileName = URLEncoder.encode("成绩表_" + term + "_" + examType + ".xls", "UTF-8");
        response.setHeader("Content-Disposition", "attachment;filename=" + fileName);

        ExcelUtil.exportScore(rows, response.getOutputStream());
    }

    /** 导入: 解析上传的xls, 按学号匹配学生, 批量写入成绩 */
    private void importExcel(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        int courseId = Integer.parseInt(request.getParameter("courseId"));
        String term = request.getParameter("term");
        String examType = request.getParameter("examType");
        if (examType == null || examType.isEmpty()) examType = "期末";

        Part filePart = request.getPart("file");
        if (filePart == null || filePart.getSize() == 0) {
            response.setContentType("text/html;charset=UTF-8");
            response.getWriter().write("<script>alert('未选择文件!');history.back();</script>");
            return;
        }

        List<Map<String, Object>> items = ExcelUtil.parseScore(filePart.getInputStream());
        int success = 0, fail = 0;
        for (Map<String, Object> item : items) {
            String studentNo = (String) item.get("student_no");
            Map<String, Object> stu = studentDao.findByNo(studentNo);
            if (stu == null) {
                fail++;   // 学号不存在, 跳过
                continue;
            }
            int studentId = ((Number) stu.get("id")).intValue();
            Object scoreObj = item.get("score");
            Double score = scoreObj == null ? null : Double.parseDouble(scoreObj.toString());
            scoreDao.saveOrUpdate(studentId, courseId, term, examType, score);
            success++;
        }

        response.setContentType("text/html;charset=UTF-8");
        response.getWriter().write("<script>alert('导入完成: 成功 " + success + " 条, 失败 " + fail
                + " 条(学号不存在)');location.href='" + request.getContextPath()
                + "/teacher/scoreInput?courseId=" + courseId + "&term=" + term + "&examType=" + examType
                + "';</script>");
    }
}
