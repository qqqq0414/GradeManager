package entity;

/** 学生实体 */
public class Student {
    private int id;
    private String studentNo;   // 学号
    private String name;
    private Integer classId;
    private Integer userId;     // 登录账号
    private String className;   // 联表显示用

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getStudentNo() { return studentNo; }
    public void setStudentNo(String studentNo) { this.studentNo = studentNo; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Integer getClassId() { return classId; }
    public void setClassId(Integer classId) { this.classId = classId; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }
}
