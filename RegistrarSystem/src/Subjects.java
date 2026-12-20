public class Subjects {
    private final String subjectId, subjectName, courseId, semester;
    private final int units;

    public Subjects(String subjectId, String subjectName, int units, String courseId, String semester) {
        this.subjectId = subjectId;
        this.subjectName = subjectName;
        this.units = units;
        this.courseId = courseId;
        this.semester = semester;
    }

    public String getSubjectId() { return subjectId; }
    public String getSubjectName() { return subjectName; }
    public int getUnits() { return units; }
    public String getCourseId() { return courseId; }
    public String getSemester() { return semester; }
}
