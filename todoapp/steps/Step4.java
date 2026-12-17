package todoapp.steps;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;

// Step4: タスクを更新する（UPDATE）
public class Step4 {
    public static void main(String[] args) throws Exception {
        // ① データベースに接続する
        Connection conn = DriverManager.getConnection("jdbc:sqlite:todoapp/data/todo.db");

        // ② UPDATE 文を準備する（WHERE で「どの行を」変えるかを決める）
        PreparedStatement ps = conn.prepareStatement(
                "UPDATE tasks SET completed = 1 WHERE id = ?");
        ps.setInt(1, 1); // id が 1 のタスクを完了にする

        // ③ 実行する（戻り値は、変更できた行の数）
        int count = ps.executeUpdate();

        // ④ 閉じる
        ps.close();
        conn.close();

        if (count == 0) {
            System.out.println("その番号のタスクはありません");
        } else {
            System.out.println("id 1 のタスクを完了にしました");
        }
    }
}
