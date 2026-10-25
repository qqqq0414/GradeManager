package dao;

import java.util.List;
import java.util.Map;

/** 班级表DAO */
public class ClassDao extends BaseDao {

    /** 班级列表(联出班主任姓名) */
    public List<Map<String, Object>> list() {
        String sql = "SELECT c.id, c.class_name, c.teacher_id, u.real_name AS teacher_name " +
                     "FROM class_info c LEFT JOIN user u ON c.teacher_id = u.id ORDER BY c.id";
        return executeQuery(sql);
    }

    /** 班级下拉列表(只需id和名称) */
    public List<Map<String, Object>> listSimple() {
        return executeQuery("SELECT id, class_name FROM class_info ORDER BY id");
    }

    /** 新增班级 */
    public void add(String className, Integer teacherId) {
        executeUpdate("INSERT INTO class_info(class_name, teacher_id) VALUES(?,?)", className, teacherId);
    }

    /** 修改班级 */
    public void update(int id, String className, Integer teacherId) {
        executeUpdate("UPDATE class_info SET class_name=?, teacher_id=? WHERE id=?", className, teacherId, id);
    }

    /** 删除班级(该班学生也会被清理, 见StudentDao.deleteByClass) */
    public void delete(int id) {
        executeUpdate("DELETE FROM class_info WHERE id = ?", id);
    }
}
