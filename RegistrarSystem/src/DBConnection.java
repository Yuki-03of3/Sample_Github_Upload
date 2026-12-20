import java.sql.*;
import java.util.*;

public class DBConnection {
    private static final String URL = System.getProperty("db.url", "jdbc:mysql://127.0.0.1:3306/student_enrollment_db");
    private static final String USER = "root";
    private static final String PASSWORD = "";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static List<String[]> query(String sql, Object... p) throws SQLException {
        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < p.length; i++) ps.setObject(i + 1, p[i]);
            try (ResultSet rs = ps.executeQuery()) {
                List<String[]> rows = new ArrayList<>();
                int n = rs.getMetaData().getColumnCount();
                while (rs.next()) {
                    String[] row = new String[n];
                    for (int i = 0; i < n; i++) row[i] = Objects.toString(rs.getString(i + 1), "");
                    rows.add(row);
                }
                return rows;
            }
        }
    }

    public static int update(String sql, Object... p) throws SQLException {
        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < p.length; i++) ps.setObject(i + 1, p[i]);
            return ps.executeUpdate();
        }
    }
}
