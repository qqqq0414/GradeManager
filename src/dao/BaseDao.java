package dao;

import util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 通用数据访问基类
 * 所有DAO继承本类, 获得三个基础方法:
 *   1. executeUpdate(sql, params...)  增删改
 *   2. executeQuery(sql, params...)   查询 -> List<Map>, 每行一个Map, key为列名
 *   3. querySingle(sql, params...)    查询单个值(count/avg/max等)
 * 全程使用PreparedStatement, 参数用?占位, 天然防SQL注入
 */
public abstract class BaseDao {

    /** 通用增删改, 返回受影响行数 */
    protected int executeUpdate(String sql, Object... params) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            bindParams(ps, params);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("SQL执行失败: " + sql, e);
        } finally {
            DBUtil.close(conn, ps);
        }
    }

    /** 通用查询, 返回List<Map<String,Object>>, Map的key是数据库列名 */
    protected List<Map<String, Object>> executeQuery(String sql, Object... params) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<Map<String, Object>> list = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            bindParams(ps, params);
            rs = ps.executeQuery();
            ResultSetMetaData md = rs.getMetaData();
            int columnCount = md.getColumnCount();
            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                for (int i = 1; i <= columnCount; i++) {
                    // 列名转小写, 方便JSP用EL表达式 ${row.列名} 取值
                    row.put(md.getColumnLabel(i).toLowerCase(), rs.getObject(i));
                }
                list.add(row);
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("SQL执行失败: " + sql, e);
        } finally {
            DBUtil.close(conn, ps, rs);
        }
    }

    /** 查询单个值 (如 SELECT COUNT(*), SELECT AVG(score)) */
    protected Object querySingle(String sql, Object... params) {
        List<Map<String, Object>> list = executeQuery(sql, params);
        if (list.isEmpty()) {
            return null;
        }
        // 取第一行第一个值
        return list.get(0).values().iterator().next();
    }

    /** 把可变参数按顺序绑定到PreparedStatement的?上 */
    private void bindParams(PreparedStatement ps, Object... params) throws SQLException {
        if (params != null) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
        }
    }
}
