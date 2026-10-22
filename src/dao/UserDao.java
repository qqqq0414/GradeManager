package dao;

import java.util.List;
import java.util.Map;

/** 用户表DAO */
public class UserDao extends BaseDao {

    /** 按登录名查用户(含角色), 找不到返回null */
    public Map<String, Object> findByUsername(String username) {
        String sql = "SELECT * FROM user WHERE username = ?";
        List<Map<String, Object>> list = executeQuery(sql, username);
        return list.isEmpty() ? null : list.get(0);
    }

    /** 查询所有教师(用于班级/课程下拉选择班主任、授课教师) */
    public List<Map<String, Object>> listTeachers() {
        return executeQuery("SELECT id, real_name FROM user WHERE role = 'teacher' ORDER BY id");
    }

    /** 新增一个登录账号, 返回新id */
    public int addUser(String username, String password, String role, String realName) {
        executeUpdate("INSERT INTO user(username,password,role,real_name) VALUES(?,?,?,?)",
                username, password, role, realName);
        return lastInsertId();
    }

    /** 新增学生时创建账号(自动生成: 学号作为用户名, 默认密码123456) */
    public int addStudentAccount(String username, String realName) {
        return addUser(username, "123456", "student", realName);
    }

    /** 删除用户 */
    public void delete(int id) {
        executeUpdate("DELETE FROM user WHERE id = ?", id);
    }

    /** 取最近插入的自增id */
    private int lastInsertId() {
        Object o = querySingle("SELECT LAST_INSERT_ID()");
        return o == null ? 0 : ((Number) o).intValue();
    }
}
