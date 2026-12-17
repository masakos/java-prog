package todoapp;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// データベース（tasks テーブル）とやりとりする係
// Step1〜4 でやったことを、メソッドにまとめたクラス
public class TaskRepository {
    private static final String URL = "jdbc:sqlite:todoapp/data/todo.db";

    // テーブルをつくる（Step1）
    public void createTable() throws Exception {
        Connection conn = DriverManager.getConnection(URL);
        Statement stmt = conn.createStatement();
        stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS tasks (
                    id        INTEGER PRIMARY KEY AUTOINCREMENT,
                    title     TEXT    NOT NULL,
                    due_date  TEXT    NOT NULL,
                    completed INTEGER NOT NULL DEFAULT 0
                )
                """);
        stmt.close();
        conn.close();
    }

    // タスクを登録する（Step2）
    public void add(String title, LocalDate dueDate) throws Exception {
        Connection conn = DriverManager.getConnection(URL);
        PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO tasks (title, due_date) VALUES (?, ?)");
        ps.setString(1, title);
        ps.setString(2, dueDate.toString()); // LocalDate → "2026-12-20"
        ps.executeUpdate();
        ps.close();
        conn.close();
    }

    // タスクを全部取り出す（Step3）
    public List<Task> findAll() throws Exception {
        Connection conn = DriverManager.getConnection(URL);
        PreparedStatement ps = conn.prepareStatement(
                "SELECT id, title, due_date, completed FROM tasks ORDER BY id");
        ResultSet rs = ps.executeQuery();

        List<Task> tasks = new ArrayList<>();
        while (rs.next()) {
            int id = rs.getInt("id");
            String title = rs.getString("title");
            LocalDate dueDate = LocalDate.parse(rs.getString("due_date")); // "2026-12-20" → LocalDate
            boolean completed = rs.getInt("completed") == 1;
            tasks.add(new Task(id, title, dueDate, completed));
        }

        rs.close();
        ps.close();
        conn.close();
        return tasks;
    }

    // タスクを完了にする（Step4）
    // 戻り値: 更新できたら true、その id が無かったら false
    public boolean complete(int id) throws Exception {
        Connection conn = DriverManager.getConnection(URL);
        PreparedStatement ps = conn.prepareStatement(
                "UPDATE tasks SET completed = 1 WHERE id = ?");
        ps.setInt(1, id);
        int count = ps.executeUpdate();
        ps.close();
        conn.close();
        return count > 0;
    }
}
