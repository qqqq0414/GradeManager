package dao;

import java.util.List;
import java.util.Map;

/** 学生表DAO */
public class StudentDao extends BaseDao {

    /** 学生列表(联出班级名) */
    public List<Map<String, Object>> list() {
        String sql = "SELECT st.id, st.student_no, st.name, st.class_id, st.user_id, c.class_name " +
                     "FROM student st LEFT JOIN class_info c ON st.class_id = c.id ORDER BY st.student_no";
        return executeQuery(sql);
    }

    /** 某班学生列表 */
    public List<Map<String, Object>> listByClass(int classId) {
        return executeQuery("SELECT id, student_no, name FROM student WHERE class_id = ? ORDER BY student_no", classId);
    }

    /** 按学号查学生 */
    public Map<String, Object> findByNo(String studentNo) {
        List<Map<String, Object>> list = executeQuery("SELECT * FROM student WHERE student_no = ?", studentNo);
        return list.isEmpty() ? null : list.get(0);
    }

    /** 按学生id查 */
    public Map<String, Object> findById(int id) {
        List<Map<String, Object>> list = executeQuery("SELECT * FROM student WHERE id = ?", id);
        return list.isEmpty() ? null : list.get(0);
    }

    /** 按登录账号id查学生 */
    public Map<String, Object> findByUserId(int userId) {
        List<Map<String, Object>> list = executeQuery("SELECT * FROM student WHERE user_id = ?", userId);
        return list.isEmpty() ? null : list.get(0);
    }

    /** 查学生所在班级名(成绩单用) */
    public String findClassNameByStudent(int studentId) {
        String sql = "SELECT c.class_name FROM student st JOIN class_info c ON st.class_id = c.id WHERE st.id = ?";
        List<Map<String, Object>> list = executeQuery(sql, studentId);
        return list.isEmpty() ? "" : String.valueOf(list.get(0).get("class_name"));
    }

    public void add(String studentNo, String name, int classId, int userId) {
        executeUpdate("INSERT INTO student(student_no, name, class_id, user_id) VALUES(?,?,?,?)",
                studentNo, name, classId, userId);
    }

    public void update(int id, String studentNo, String name, int classId) {
        executeUpdate("UPDATE student SET student_no=?, name=?, class_id=? WHERE id=?",
                studentNo, name, classId, id);
    }

    /** 删除学生(同时删其登录账号和成绩, 事务在Servlet层控制) */
    public void delete(int id) {
        executeUpdate("DELETE FROM student WHERE id = ?", id);
    }

    public void deleteScoreByStudent(int studentId) {
        executeUpdate("DELETE FROM score WHERE student_id = ?", studentId);
    }

    public void deleteUserByStudent(int userId) {
        executeUpdate("DELETE FROM user WHERE id = ?", userId);
    }

    /** 删除某班级全部学生(班级删除时调用) */
    public List<Map<String, Object>> listByClassForDelete(int classId) {
        return listByClass(classId);
    }
}
