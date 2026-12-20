import javax.swing.JTextField;

public class CoursesPanel extends BasePanel {
    private final JTextField code = text("Course ID"), name = text("Course Name"), desc = text("Description");

    public CoursesPanel() {
        super("Course ID", "Course Name", "Description");
        button("Add", () -> {
            Courses c = new Courses(required(code, "Course ID"), required(name, "Course Name"), desc.getText().trim());
            DBConnection.update("INSERT INTO courses VALUES (?,?,?)", c.getCourseId(), c.getCourseName(), c.getDescription());
            done("Course added.");
        });
        button("Update", () -> {
            String key = needSelection();
            Courses c = new Courses(key, required(name, "Course Name"), desc.getText().trim());
            if (!confirm("Save changes?")) return;
            DBConnection.update("UPDATE courses SET course_name=?, description=? WHERE course_id=?", c.getCourseName(), c.getDescription(), key);
            done("Course updated.");
        });
        button("Delete", () -> {
            String key = needSelection();
            if (!confirm("Delete course? Its subjects will be deleted too.")) return;
            DBConnection.update("DELETE FROM courses WHERE course_id=?", key);
            done("Course deleted.");
        });
        button("Clear", this::load);
    }

    @Override
    public void load() throws Exception {
        fill("SELECT course_id, course_name, description FROM courses ORDER BY course_id");
        code.setText(""); name.setText(""); desc.setText("");
        code.setEditable(true);
    }

    @Override
    protected void onSelect() {
        code.setText(selected(0));
        code.setEditable(false);
        name.setText(selected(1));
        desc.setText(selected(2));
    }
}
