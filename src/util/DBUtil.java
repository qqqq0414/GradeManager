package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * JDBC数据库连接工具类
 * 所有DAO通过getConnection()获取连接, 用完后必须close()
 */
public class DBUtil {

    // 配置来源优先级: 环境变量 > -D 系统属性 > 下面的默认值。
    // 换机器部署时只改环境变量, 不必重新编译源码, 口令也不进仓库。
    private static final String URL =
        conf("GRADE_DB_URL",
        "jdbc:mysql://localhost:3306/grade_manager"
        + "?useUnicode=true&characterEncoding=utf8"
        + "&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true");
    private static final String USER = conf("GRADE_DB_USER", "root");
    private static final String PASSWORD = conf("GRADE_DB_PASSWORD", "123456");

    /** 读取配置: 环境变量 -> 系统属性(-D) -> 默认值 */
    private static String conf(String key, String def) {
        String v = System.getenv(key);
        if (v == null || v.trim().isEmpty()) {
            v = System.getProperty(key);
        }
        return (v == null || v.trim().isEmpty()) ? def : v.trim();
    }

    // 静态代码块: 类加载时只注册一次驱动
    static {
        try {
            // MySQL 8.x驱动类名; 若用5.x请改为 com.mysql.jdbc.Driver
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError("找不到MySQL驱动,请把mysql-connector-j.jar放入WEB-INF/lib");
        }
    }

    /** 获取数据库连接 */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /** 释放资源 (支持null, 调用顺序: 先ResultSet再Statement再Connection) */
    public static void close(Connection conn, Statement st, ResultSet rs) {
        try { if (rs != null) rs.close(); } catch (SQLException ignored) {}
        try { if (st != null) st.close(); } catch (SQLException ignored) {}
        try { if (conn != null) conn.close(); } catch (SQLException ignored) {}
    }

    /** 释放资源 (无查询结果时用) */
    public static void close(Connection conn, Statement st) {
        close(conn, st, null);
    }
}
