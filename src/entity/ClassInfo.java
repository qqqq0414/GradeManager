package entity;

/** 班级实体 */
public class ClassInfo {
    private int id;
    private String className;
    private Integer teacherId;   // 班主任(教师user_id)
    private String teacherName;  // 联表显示用

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }
    public Integer getTeacherId() { return teacherId; }
    public void setTeacherId(Integer teacherId) { this.teacherId = teacherId; }
    public String getTeacherName() { return teacherName; }
    public void setTeacherName(String teacherName) { this.teacherName = teacherName; }
}
