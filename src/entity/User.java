package entity;

/** 用户实体: 管理员/教师/学生统一登录 */
public class User {
    private int id;
    private String username;
    private String password;
    private String role;      // admin / teacher / student
    private String realName;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getRealName() { return realName; }
    public void setRealName(String realName) { this.realName = realName; }
}
