package todoapp.steps;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

// Step3: タスクを一覧表示する（SELECT）
public class Step3 {
    public static void main(String[] args) throws Exception {
        // ① データベースに接続する
        Connection conn = DriverManager.getConnection("jdbc:sqlite:todoapp/data/todo.db");

        // ② SELECT 文を実行する（ORDER BY id: 番号の小さい順）
        PreparedStatement ps = conn.prepareStatement(
                "SELECT id, title, due_date, completed FROM tasks ORDER BY id");
        ResultSet rs = ps.executeQuery();

        // ③ 1行ずつ取り出して表示する
        while (rs.next()) {
            int id = rs.getInt("id");
            String title = rs.getString("title");
            String dueDate = rs.getString("due_date");
            boolean completed = rs.getInt("completed") == 1; // 1 なら完了

            System.out.println(id + " : " + title
                    + "（期限 " + dueDate + "）"
                    + (completed ? " 完了" : " 未完了"));
        }

        // ④ 閉じる
        rs.close();
        ps.close();
        conn.close();
    }
}
