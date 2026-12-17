package todoapp.steps;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

// Step1: データベースとテーブルをつくる（CREATE TABLE）
public class Step1 {
    public static void main(String[] args) throws Exception {
        // ① データベースに接続する（ファイルが無ければ、新しくつくられる）
        Connection conn = DriverManager.getConnection("jdbc:sqlite:todoapp/data/todo.db");

        // ② CREATE TABLE 文を実行する（IF NOT EXISTS: もうあるときは何もしない）
        Statement stmt = conn.createStatement();
        stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS tasks (
                    id        INTEGER PRIMARY KEY AUTOINCREMENT,
                    title     TEXT    NOT NULL,
                    due_date  TEXT    NOT NULL,
                    completed INTEGER NOT NULL DEFAULT 0
                )
                """);

        // ③ 閉じる
        stmt.close();
        conn.close();

        System.out.println("tasks テーブルを準備しました");
    }
}
