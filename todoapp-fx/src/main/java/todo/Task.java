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

    public boolean isOverdue() {
        return !completed && LocalDate.now().isAfter(dueDate);
    }

    // ListView は、この toString() の文字を1行として表示する
    @Override
    public String toString() {
        String status = completed ? "✔ 完了" : "未完了";
        if (isOverdue()) {
            status = status + " ※期限切れ";
        }
        return title + "（期限 " + dueDate + "） " + status;
    }
}
