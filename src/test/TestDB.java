package test;

import dao.BaseDao;

import java.util.List;
import java.util.Map;

/**
 * 第1步验证类: 右键 -> Run As -> Java Application
 * 能打印出班级表数据 = 数据库连接成功
 */
public class TestDB extends BaseDao {

    public static void main(String[] args) {
        // 测试1: 测试建表数据是否导入成功
        Long userCount = (Long) new TestDB().querySingle("SELECT COUNT(*) FROM user");
        System.out.println("用户表记录数: " + userCount);

        // 测试2: 测试通用查询 + 联表
        String sql = "SELECT c.class_name, COUNT(s.id) AS stu_num " +
                     "FROM class_info c LEFT JOIN student s ON s.class_id = c.id " +
                     "GROUP BY c.id";
        List<Map<String, Object>> list = new TestDB().executeQuery(sql);
        for (Map<String, Object> row : list) {
            System.out.println("班级: " + row.get("class_name") + "  人数: " + row.get("stu_num"));
        }
        System.out.println("=== 数据库连接和查询全部正常! ===");
    }
}
