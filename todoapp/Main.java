package todoapp;

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

// TODO 管理の CLI アプリ（表示・登録・更新）
public class Main {
    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);
        TaskRepository repository = new TaskRepository();

        // 最初にテーブルを用意しておく（もうあれば何もしない）
        repository.createTable();

        System.out.println("=== TODO アプリ ===");

        while (true) {
            System.out.println();
            System.out.println("1: 一覧表示  2: 登録  3: 完了にする  0: 終了");
            System.out.print("番号を入力してください > ");
            String menu = scanner.nextLine().trim();

            if (menu.equals("1")) {
                // ---- 表示 ----
                List<Task> tasks = repository.findAll();
                if (tasks.isEmpty()) {
                    System.out.println("タスクはありません");
                }
                for (Task task : tasks) {
                    task.show();
                }

            } else if (menu.equals("2")) {
                // ---- 登録 ----
                System.out.print("タイトル > ");
                String title = scanner.nextLine().trim();
                System.out.print("期限（例: 2026-12-20）> ");
                LocalDate dueDate = LocalDate.parse(scanner.nextLine().trim());

                repository.add(title, dueDate);
                System.out.println("登録しました");

            } else if (menu.equals("3")) {
                // ---- 更新（完了にする） ----
                System.out.print("完了にするタスクの番号 > ");
                int id = Integer.parseInt(scanner.nextLine().trim());

                if (repository.complete(id)) {
                    System.out.println(id + " を完了にしました");
                } else {
                    System.out.println(id + " のタスクはありません");
                }

            } else if (menu.equals("0")) {
                break;

            } else {
                System.out.println("0 から 3 の番号を入力してください");
            }
        }

        System.out.println("おわり");
        scanner.close();
    }
}
