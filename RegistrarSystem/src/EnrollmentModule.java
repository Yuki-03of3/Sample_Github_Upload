import java.util.List;
import javax.swing.*;

public class EnrollmentModule extends BasePanel {
    private final JComboBox<String> student = combo("Student"), subject = combo("Subject");
    private final JTextField year = text("School Year");
    private final JComboBox<String> sem = combo("Semester", "1st", "2nd", "Summer");

    public EnrollmentModule() {
        super("ID", "Student", "Subject", "Year", "Semester", "Status");
        year.setText("2026-2027");
        button("Enroll", this::enroll);
        button("Cancel Enrollment", () -> {
            String key = needSelection();
            if (!confirm("Cancel this whole enrollment (all its subjects)?")) return;
            DBConnection.update("UPDATE enrollments SET status='Cancelled' WHERE enrollment_id=?", key);
            done("Enrollment cancelled.");
        });
        button("Refresh", this::load);
    }

    private void enroll() throws Exception {
        String st = id(student), su = id(subject), sy = year.getText().trim(), s = (String) sem.getSelectedItem();
        if (!sy.matches("\\d{4}-\\d{4}")) throw new IllegalArgumentException("School Year must look like 2026-2027.");
        String find = "SELECT enrollment_id FROM enrollments WHERE student_id=? AND academic_year=? AND semester=?";
        List<String[]> found = DBConnection.query(find, st, sy, s);
        if (found.isEmpty()) {
            DBConnection.update("INSERT INTO enrollments (student_id,academic_year,semester,enrollment_date,status) VALUES (?,?,?,CURDATE(),'Enrolled')", st, sy, s);
            found = DBConnection.query(find, st, sy, s);
        }
        String key = found.get(0)[0];
        boolean has = !DBConnection.query("SELECT id FROM enrollment_subjects WHERE enrollment_id=? AND subject_id=?", key, su).isEmpty();
        int reopened = DBConnection.update("UPDATE enrollments SET status='Enrolled' WHERE enrollment_id=? AND status='Cancelled'", key);
        if (has && reopened == 0) throw new IllegalArgumentException("Student is already enrolled in that subject.");
        if (!has) DBConnection.update("INSERT INTO enrollment_subjects (enrollment_id,subject_id) VALUES (?,?)", key, su);
        done("Enrollment successful.");
    }

    @Override
    public void load() throws Exception {
        options(student, "SELECT student_id, CONCAT(first_name,' ',last_name) FROM students ORDER BY last_name");
        options(subject, "SELECT subject_id, subject_name FROM subjects ORDER BY subject_id");
        fill("SELECT e.enrollment_id, CONCAT(s.first_name,' ',s.last_name), es.subject_id, e.academic_year, e.semester, e.status "
                + "FROM enrollments e JOIN students s ON s.student_id=e.student_id "
                + "JOIN enrollment_subjects es ON es.enrollment_id=e.enrollment_id ORDER BY e.enrollment_id DESC");
    }
}
