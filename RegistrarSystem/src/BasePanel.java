import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.table.*;

public abstract class BasePanel extends JPanel {
    protected interface Action { void run() throws Exception; }

    protected final DefaultTableModel model;
    protected final JTable table;
    private final JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
    private final JPanel buttons = new JPanel();
    private final JTextField search = new JTextField(20);

    protected BasePanel(String... columns) {
        super(new BorderLayout(8, 8));
        model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setAutoCreateRowSorter(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> { if (selected(0) != null) onSelect(); });
        search.addCaretListener(e -> ((TableRowSorter<?>) table.getRowSorter())
                .setRowFilter(RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(search.getText()))));
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Search:"));
        top.add(search);
        JPanel side = new JPanel(new BorderLayout());
        side.add(form, BorderLayout.NORTH);
        add(top, BorderLayout.NORTH);
        add(side, BorderLayout.WEST);
        add(new JScrollPane(table));
        add(buttons, BorderLayout.SOUTH);
    }

    /** Each module decides what it loads. */
    public abstract void load() throws Exception;

    protected void onSelect() {}

    public void refresh() { attempt(this::load); }

    protected JTextField text(String label) {
        JTextField f = new JTextField(16);
        form.add(new JLabel(label));
        form.add(f);
        return f;
    }

    protected JComboBox<String> combo(String label, String... items) {
        JComboBox<String> box = new JComboBox<>(items);
        form.add(new JLabel(label));
        form.add(box);
        return box;
    }

    protected void button(String label, Action action) {
        JButton b = new JButton(label);
        b.addActionListener(e -> attempt(action));
        buttons.add(b);
    }

    protected void fill(String sql) throws SQLException {
        model.setRowCount(0);
        for (String[] row : DBConnection.query(sql)) model.addRow(row);
    }

    /** Fills a combo with "id | label" items. */
    protected void options(JComboBox<String> box, String sql) throws SQLException {
        box.removeAllItems();
        for (String[] r : DBConnection.query(sql)) box.addItem(r[0] + " | " + r[1]);
    }

    protected static String id(JComboBox<String> box) {
        String item = (String) box.getSelectedItem();
        if (item == null) throw new IllegalArgumentException("Add students, courses and subjects first.");
        return item.split(" \\| ")[0];
    }

    protected static void choose(JComboBox<String> box, String value) {
        for (int i = 0; i < box.getItemCount(); i++)
            if (box.getItemAt(i).split(" \\| ")[0].equals(value)) box.setSelectedIndex(i);
    }

    protected static String required(JTextField f, String name) {
        String v = f.getText().trim();
        if (v.isEmpty()) throw new IllegalArgumentException(name + " is required.");
        return v;
    }

    protected String selected(int column) {
        int row = table.getSelectedRow();
        return row < 0 ? null : (String) model.getValueAt(table.convertRowIndexToModel(row), column);
    }

    protected String needSelection() {
        if (selected(0) == null) throw new IllegalArgumentException("Select a record first.");
        return selected(0);
    }

    protected boolean confirm(String message) {
        return JOptionPane.showConfirmDialog(this, message, "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    protected void done(String message) throws Exception {
        load();
        JOptionPane.showMessageDialog(this, message);
    }

    private void attempt(Action action) {
        try {
            action.run();
        } catch (Exception e) {
            String m = e.getMessage();
            if (e instanceof SQLException && ((SQLException) e).getErrorCode() == 1062) m = "That ID already exists.";
            JOptionPane.showMessageDialog(this, m, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
