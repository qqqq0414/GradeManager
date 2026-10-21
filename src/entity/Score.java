package entity;

import java.math.BigDecimal;

/** 成绩实体 */
public class Score {
    private int id;
    private Integer studentId;
    private Integer courseId;
    private String term;      // 学期
    private String examType;  // 期中/期末
    private BigDecimal score; // 0-100, null表示缺考

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Integer getStudentId() { return studentId; }
    public void setStudentId(Integer studentId) { this.studentId = studentId; }
    public Integer getCourseId() { return courseId; }
    public void setCourseId(Integer courseId) { this.courseId = courseId; }
    public String getTerm() { return term; }
    public void setTerm(String term) { this.term = term; }
    public String getExamType() { return examType; }
    public void setExamType(String examType) { this.examType = examType; }
    public BigDecimal getScore() { return score; }
    public void setScore(BigDecimal score) { this.score = score; }
}
