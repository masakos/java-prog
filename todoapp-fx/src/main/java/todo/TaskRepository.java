package todo;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// データベース（tasks テーブル）とやりとりする係
public class TaskRepository {
    private static final String URL = "jdbc:sqlite:todo.db";

    // 1つの SQL（? 入り）を実行する。CREATE / INSERT / UPDATE で使う
    private void execute(String sql, Object... params) {
        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void createTable() {
        execute("""
                CREATE TABLE IF NOT EXISTS tasks (
                    id        INTEGER PRIMARY KEY AUTOINCREMENT,
                    title     TEXT    NOT NULL,
                    due_date  TEXT    NOT NULL,
                    completed INTEGER NOT NULL DEFAULT 0
                )
                """);
    }

    public void add(String title, LocalDate dueDate) {
        execute("INSERT INTO tasks (title, due_date) VALUES (?, ?)", title, dueDate.toString());
    }

    public void complete(int id) {
        execute("UPDATE tasks SET completed = 1 WHERE id = ?", id);
    }

    public List<Task> findAll() {
        List<Task> tasks = new ArrayList<>();
        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT id, title, due_date, completed FROM tasks ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                tasks.add(new Task(
                        rs.getInt("id"),
                        rs.getString("title"),
                        LocalDate.parse(rs.getString("due_date")),
                        rs.getInt("completed") == 1));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return tasks;
    }
}
