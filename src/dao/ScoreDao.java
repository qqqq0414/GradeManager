package dao;

import java.util.List;
import java.util.Map;

/**
 * 成绩表DAO
 * 成绩唯一键: 学生 + 课程 + 学期 + 考试类型, 重复录入=覆盖更新(ON DUPLICATE KEY)
 */
public class ScoreDao extends BaseDao {

    /**
     * 按 班级+课程+学期+考试类型 查成绩表(联出学号姓名)
     * 左连接保证: 未录成绩的学生也显示, 便于教师补录
     */
    public List<Map<String, Object>> listByCondition(Integer classId, Integer courseId,
                                                     String term, String examType) {
        String sql = "SELECT st.id AS student_id, st.student_no, st.name, " +
                     "       s.score, s.exam_type, s.term " +
                     "FROM student st " +
                     "LEFT JOIN score s ON s.student_id = st.id AND s.course_id = ? " +
                     "     AND s.term = ? AND s.exam_type = ? " +
                     "WHERE st.class_id = ? ORDER BY st.student_no";
        return executeQuery(sql, courseId, term, examType, classId);
    }

    /** 保存或更新一条成绩 (score为null表示清空/缺考) */
    public void saveOrUpdate(int studentId, int courseId, String term, String examType, Double score) {
        if (score == null) {
            executeUpdate("DELETE FROM score WHERE student_id=? AND course_id=? AND term=? AND exam_type=?",
                    studentId, courseId, term, examType);
        } else {
            String sql = "INSERT INTO score(student_id, course_id, term, exam_type, score) VALUES(?,?,?,?,?) " +
                         "ON DUPLICATE KEY UPDATE score = VALUES(score)";
            executeUpdate(sql, studentId, courseId, term, examType, score);
        }
    }

    /** 删除某课程全部成绩(删除课程时调用) */
    public void deleteByCourse(int courseId) {
        executeUpdate("DELETE FROM score WHERE course_id = ?", courseId);
    }

    /** 学生个人成绩(全部课程, 含期中期末) */
    public List<Map<String, Object>> myScores(int studentId, String term) {
        String sql = "SELECT cu.course_name, s.exam_type, s.score, s.term " +
                     "FROM score s JOIN course cu ON s.course_id = cu.id " +
                     "WHERE s.student_id = ? AND s.term = ? " +
                     "ORDER BY cu.id, CASE s.exam_type WHEN '期中' THEN 1 WHEN '期末' THEN 2 END";
        return executeQuery(sql, studentId, term);
    }

    /** 单科排名(并列: 分数高于我的人数+1) */
    public int courseRank(int studentId, int courseId, String term, String examType) {
        String sql = "SELECT COUNT(*) + 1 FROM score " +
                     "WHERE course_id = ? AND term = ? AND exam_type = ? AND score > " +
                     "(SELECT score FROM score WHERE student_id = ? AND course_id = ? AND term = ? AND exam_type = ?)";
        Object o = querySingle(sql, courseId, term, examType, studentId, courseId, term, examType);
        return o == null ? 1 : ((Number) o).intValue();
    }

    /** 总分排名(并列) */
    public int totalRank(int studentId, String term, String examType) {
        String sql = "SELECT COUNT(*) + 1 FROM " +
                     "(SELECT student_id, SUM(score) AS total FROM score " +
                     " WHERE term = ? AND exam_type = ? GROUP BY student_id) t " +
                     "WHERE t.total > (SELECT SUM(score) FROM score " +
                     "WHERE student_id = ? AND term = ? AND exam_type = ?)";
        Object o = querySingle(sql, term, examType, studentId, term, examType);
        return o == null ? 1 : ((Number) o).intValue();
    }

    /** 学生某学期总分 */
    public Double totalScore(int studentId, String term, String examType) {
        Object o = querySingle("SELECT SUM(score) FROM score WHERE student_id = ? AND term = ? AND exam_type = ?",
                studentId, term, examType);
        return o == null ? 0.0 : ((Number) o).doubleValue();
    }

    /** 单科期中->期末走势数据 */
    public List<Map<String, Object>> trendByCourse(int studentId, int courseId, String term) {
        String sql = "SELECT exam_type, score FROM score " +
                     "WHERE student_id = ? AND course_id = ? AND term = ? " +
                     "ORDER BY CASE exam_type WHEN '期中' THEN 1 WHEN '期末' THEN 2 END";
        return executeQuery(sql, studentId, courseId, term);
    }

    /** 各科期末成绩(雷达图用) */
    public List<Map<String, Object>> finalScores(int studentId, String term) {
        String sql = "SELECT cu.course_name, s.score FROM score s JOIN course cu ON s.course_id = cu.id " +
                     "WHERE s.student_id = ? AND s.term = ? AND s.exam_type = '期末' ORDER BY cu.id";
        return executeQuery(sql, studentId, term);
    }
}
