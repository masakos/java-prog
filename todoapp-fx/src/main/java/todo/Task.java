package todo;

import java.time.LocalDate;

// タスク1件分のデータ（tasks テーブルの1行）
public class Task {
    private int id;
    private String title;
    private LocalDate dueDate;
    private boolean completed;

    public Task(int id, String title, LocalDate dueDate, boolean completed) {
        this.id = id;
        this.title = title;
        this.dueDate = dueDate;
        this.completed = completed;
    }

    public int getId() {
        return id;
    }

    // 一覧に表示する1行分の文字列を返す
    public String getDisplayText() {
        String status = "未完了";
        if (completed) {
            status = "✔ 完了";
        }
        if (isOverdue()) {
            status = status + " ※期限切れ";
        }
        return title + "（期限 " + dueDate + "） " + status;
    }

    public boolean isOverdue() {

        // 今日が期限日を過ぎているか確認する
        boolean overdue = LocalDate.now().isAfter(dueDate);

        // 完了していないか確認する
        boolean notCompleted = !completed;

        // 未完了で、期限を過ぎている場合は true
        return notCompleted && overdue;
    }
}
