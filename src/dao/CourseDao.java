package dao;

import java.util.List;
import java.util.Map;

/** 课程表DAO */
public class CourseDao extends BaseDao {

    /** 课程列表(联出授课教师姓名) */
    public List<Map<String, Object>> list() {
        String sql = "SELECT cu.id, cu.course_name, cu.teacher_id, u.real_name AS teacher_name " +
                     "FROM course cu LEFT JOIN user u ON cu.teacher_id = u.id ORDER BY cu.id";
        return executeQuery(sql);
    }

    /** 课程下拉列表 */
    public List<Map<String, Object>> listSimple() {
        return executeQuery("SELECT id, course_name FROM course ORDER BY id");
    }

    public void add(String courseName, Integer teacherId) {
        executeUpdate("INSERT INTO course(course_name, teacher_id) VALUES(?,?)", courseName, teacherId);
    }

    public void update(int id, String courseName, Integer teacherId) {
        executeUpdate("UPDATE course SET course_name=?, teacher_id=? WHERE id=?", courseName, teacherId, id);
    }

    public void delete(int id) {
        executeUpdate("DELETE FROM course WHERE id = ?", id);
    }
}
