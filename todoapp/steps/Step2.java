package todoapp.steps;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;

// Step2: タスクを登録する（INSERT）
public class Step2 {
    public static void main(String[] args) throws Exception {
        // ① データベースに接続する
        Connection conn = DriverManager.getConnection("jdbc:sqlite:todoapp/data/todo.db");

        // ② INSERT 文を準備する（id と completed は書かない → 自動の番号 と 0 が入る）
        PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO tasks (title, due_date) VALUES (?, ?)");

        // ③ 1件目
        ps.setString(1, "Javaの課題");   // 1つ目の ? に タイトル
        ps.setString(2, "2026-12-20");   // 2つ目の ? に 期限
        ps.executeUpdate();

        // ④ 2件目（同じ PreparedStatement に値を入れ直して、もう一度実行できる）
        ps.setString(1, "DBの復習");
        ps.setString(2, "2026-12-25");
        ps.executeUpdate();

        // ⑤ 閉じる
        ps.close();
        conn.close();

        System.out.println("タスクを2件 登録しました");
    }
}
