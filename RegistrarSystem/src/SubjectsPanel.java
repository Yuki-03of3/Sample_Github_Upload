import javax.swing.*;

public class SubjectsPanel extends BasePanel {
    private final JTextField code = text("Subject ID"), name = text("Subject Name"), units = text("Units");
    private final JComboBox<String> course = combo("Course");
    private final JComboBox<String> sem = combo("Semester", "1st", "2nd", "Summer");

    public SubjectsPanel() {
        super("Subject ID", "Name", "Units", "Course", "Semester");
        button("Add", () -> {
            Subjects s = read(required(code, "Subject ID"));
            DBConnection.update("INSERT INTO subjects (subject_id,subject_name,units,course_id,semester) VALUES (?,?,?,?,?)",
                    s.getSubjectId(), s.getSubjectName(), s.getUnits(), s.getCourseId(), s.getSemester());
            done("Subject added.");
        });
        button("Update", () -> {
            Subjects s = read(needSelection());
            if (!confirm("Save changes?")) return;
            DBConnection.update("UPDATE subjects SET subject_name=?,units=?,course_id=?,semester=? WHERE subject_id=?",
                    s.getSubjectName(), s.getUnits(), s.getCourseId(), s.getSemester(), s.getSubjectId());
            done("Subject updated.");
        });
        button("Delete", () -> {
            String key = needSelection();
            if (!confirm("Delete subject? It will be removed from enrollments.")) return;
            DBConnection.update("DELETE FROM subjects WHERE subject_id=?", key);
            done("Subject deleted.");
        });
        button("Clear", this::load);
    }

    private Subjects read(String key) {
        if (!units.getText().trim().matches("[1-6]")) throw new IllegalArgumentException("Units must be 1 to 6.");
        return new Subjects(key, required(name, "Subject Name"), Integer.parseInt(units.getText().trim()),
                id(course), (String) sem.getSelectedItem());
    }

    @Override
    public void load() throws Exception {
        options(course, "SELECT course_id, course_name FROM courses ORDER BY course_id");
        fill("SELECT subject_id,subject_name,units,course_id,semester FROM subjects ORDER BY subject_id");
        code.setText(""); name.setText(""); units.setText("");
        code.setEditable(true);
    }

    @Override
    protected void onSelect() {
        code.setText(selected(0));
        code.setEditable(false);
        name.setText(selected(1));
        units.setText(selected(2));
        choose(course, selected(3));
        sem.setSelectedItem(selected(4));
    }
}
