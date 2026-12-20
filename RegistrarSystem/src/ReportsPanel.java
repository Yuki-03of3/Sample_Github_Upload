public class ReportsPanel extends BasePanel {
    public ReportsPanel() {
        super("Student ID", "Name", "Course", "Subject", "Units", "Year", "Semester", "Status", "Date");
        button("Refresh", this::load);
        button("Print", () -> table.print());
    }

    @Override
    public void load() throws Exception {
        fill("SELECT s.student_id, CONCAT(s.last_name,', ',s.first_name), s.course_id, su.subject_id, su.units, "
                + "e.academic_year, e.semester, e.status, e.enrollment_date FROM enrollments e "
                + "JOIN students s ON s.student_id=e.student_id "
                + "JOIN enrollment_subjects es ON es.enrollment_id=e.enrollment_id "
                + "JOIN subjects su ON su.subject_id=es.subject_id ORDER BY s.last_name");
    }
}
