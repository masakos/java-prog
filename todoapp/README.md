# TODO 管理の CLI アプリをつくろう 〜 SQLite で 登録・表示・更新 〜

## 今日のゴール

タスクを **データベース（SQLite）** に保存する、TODO 管理の **CLI アプリ** をつくります。
プログラムを終了しても、タスクは DB に残っているので、次に起動したときにも表示されます。

```
=== TODO アプリ ===

1: 一覧表示  2: 登録  3: 完了にする  0: 終了
番号を入力してください > 2
タイトル > 買い物
期限（例: 2026-12-20）> 2026-12-01
登録しました

1: 一覧表示  2: 登録  3: 完了にする  0: 終了
番号を入力してください > 1
1 : Javaの課題（期限 2026-12-20） 完了
2 : DBの復習（期限 2026-12-25） 未完了
3 : 買い物（期限 2026-12-01） 未完了 ※期限切れ

1: 一覧表示  2: 登録  3: 完了にする  0: 終了
番号を入力してください > 0
おわり
```

> **💡 前提**
> JDBC（`Connection` / `PreparedStatement` / `ResultSet`）の基本は
> [chapter18/db](../chapter18/db/README.md) で学んだものとして進めます。

### 今日の進め方

| Step | やること | SQL | ファイル |
| --- | --- | --- | --- |
| 0 | 準備・今のコードを確認する | | `Task.java` `Main.java`（今のもの） |
| 1 | テーブルをつくる | `CREATE TABLE` | `steps/Step1.java` |
| 2 | タスクを登録する | `INSERT` | `steps/Step2.java` |
| 3 | タスクを一覧表示する | `SELECT` | `steps/Step3.java` |
| 4 | タスクを更新する（完了にする） | `UPDATE` | `steps/Step4.java` |
| 5 | CLI アプリにまとめる | | `Task.java` `TaskRepository.java` `Main.java` |

Step1〜4 は、**1つの SQL を1つのファイルで試す** 練習です。Step5 で、それらを組み合わせてアプリにします。

### 完成したときのフォルダ

```
java-prog/                       ← VS Code ではここ（リポジトリのいちばん上）を開く
├── chapter18/lib/
│   └── sqlite-jdbc-3.51.1.1.jar ← SQLite のドライバ（chapter18 で用意したもの）
└── todoapp/
    ├── README.md
    ├── Main.java                ← CLI アプリ（メニューと入力）
    ├── Task.java                ← タスク1件分のデータ
    ├── TaskRepository.java      ← DB とやりとりする係
    ├── steps/
    │   └── Step1.java 〜 Step4.java
    └── data/
        ├── .gitkeep             ← 空のフォルダを git に残すための空ファイル
        └── todo.db              ← プログラムを実行すると自動でできる
```

---

## Step 0：準備と、今のコード

### 準備：ドライバ

chapter18 で用意した **`chapter18/lib/sqlite-jdbc-3.51.1.1.jar`** をそのまま使います。
`.vscode/settings.json` に設定済みなので、追加の準備はいりません。

> まだ jar が無い人は、[chapter18/db の準備](../chapter18/db/README.md#準備) を見て用意してください。

### 今のコード

今の `Main.java` は、タスクを `ArrayList` に入れて表示するだけです。

```java
List<Task> tasks = new ArrayList<>();
tasks.add(new Task("Javaの課題", LocalDate.of(2026, 10, 15)));
tasks.add(new Task("DBの復習", LocalDate.of(2026, 10, 16)));
for (Task task : tasks) {
    task.show();
}
```

この方法には問題があります。

| 問題 | 理由 |
| --- | --- |
| プログラムを終了すると、タスクが **消えてしまう** | `ArrayList` はメモリの中にしかないから |
| タスクを追加するには、**コードを書きかえる** 必要がある | 入力を受け取るしくみがないから |

そこで、

- タスクは **データベース** に保存する → 終了しても消えない
- **Scanner** でメニューと入力を受け取る → コードを書きかえずに追加できる

ようにします。

> **⚠️ 今の Task.java のバグ**
> 今のコンストラクタは `dueDate` を受け取っているのに、`this.dueDate = dueDate;` がありません。
> そのため `isOverdue()` を呼ぶと、`dueDate` が `null` のままなので `NullPointerException` になります。
> Step5 の `Task.java` では直しています。

---

## Step 1：テーブルをつくる（CREATE TABLE）

まず、タスクを入れておく **tasks テーブル** をつくります。

### tasks テーブル

| 列名 | 型 | 意味 |
| --- | --- | --- |
| `id` | INTEGER | タスクの番号（**自動で 1, 2, 3 … と振られる**） |
| `title` | TEXT | タイトル |
| `due_date` | TEXT | 期限（例：`2026-12-20`） |
| `completed` | INTEGER | 完了したら `1`、まだなら `0` |

> **💡 SQLite には true / false の型が無い**
> そのため、`boolean` の代わりに **`1`（完了）/ `0`（未完了）** の数字で表します。

### steps/Step1.java

```java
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
```

### 実行結果

```
tasks テーブルを準備しました
```

`todoapp/data/todo.db` というファイルができていれば成功です。

### ポイント

| 書き方 | 意味 |
| --- | --- |
| `jdbc:sqlite:todoapp/data/todo.db` | DB ファイルの場所。**ファイルが無ければ自動でつくられる**（`data` フォルダは先につくっておく） |
| `CREATE TABLE IF NOT EXISTS` | テーブルをつくる。**もうあるときは何もしない**ので、何回実行してもエラーにならない |
| `PRIMARY KEY AUTOINCREMENT` | 行を区別する番号。登録するたびに **自動で 1, 2, 3 …** と増える |
| `NOT NULL` | 空っぽ（NULL）は入れられない |
| `DEFAULT 0` | 値を指定しなかったら `0` が入る（＝登録したときは未完了） |
| `"""` 〜 `"""` | **テキストブロック**。複数行の文字列をそのまま書ける（Java 15 から） |
| `executeUpdate` | 結果の表を返さない SQL（CREATE / INSERT / UPDATE / DELETE）を実行する |

> **💡 実行する場所**
> DB ファイルの場所 `todoapp/data/todo.db` は、**リポジトリのいちばん上（`java-prog`）から見た場所** です。
> VS Code で `java-prog` フォルダを開いて Run▷ボタンで実行すれば、そこが基準になります（chapter18 と同じ）。

---

## Step 2：タスクを登録する（INSERT）

### steps/Step2.java

```java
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
```

### 実行結果

```
タスクを2件 登録しました
```

### ポイント

- `INSERT INTO tasks (title, due_date)` のように、**値を入れる列だけ** を書きます。
  `id` は自動の番号、`completed` は `DEFAULT 0` が入ります。
- 値は `?` にしておき、`setString` で入れます（**PreparedStatement**）。
  あとでユーザーが入力した文字を入れるので、SQL インジェクションを防ぐためにも `?` を使います（chapter18 の Sample03）。

> **⚠️ 実行するたびに増える**
> Step2 を2回実行すると、同じタスクが4件になります。やり直したいときは `todoapp/data/todo.db` を削除して、Step1 からやり直しましょう。

---

## Step 3：タスクを一覧表示する（SELECT）

### steps/Step3.java

```java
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
```

### 実行結果

```
1 : Javaの課題（期限 2026-12-20） 未完了
2 : DBの復習（期限 2026-12-25） 未完了
```

### ポイント

| 書き方 | 意味 |
| --- | --- |
| `ORDER BY id` | `id` の小さい順にならべる |
| `executeQuery()` | 結果の表を返す SQL（SELECT）を実行する。結果は `ResultSet` |
| `while (rs.next())` | 次の行があるあいだ、くり返す |
| `rs.getInt("completed") == 1` | `1` / `0` を `true` / `false` に変換する |

> **💡 データが残っていることを確認しよう**
> Step3 を何回実行しても、Step2 で登録したタスクが表示されます。
> プログラムが終わっても、**DB ファイルにデータが残っている** からです。

---

## Step 4：タスクを更新する（UPDATE）

### steps/Step4.java

```java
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
```

### 実行結果

```
id 1 のタスクを完了にしました
```

もう一度 **Step3** を実行すると、id 1 が「完了」になっています。

```
1 : Javaの課題（期限 2026-12-20） 完了
2 : DBの復習（期限 2026-12-25） 未完了
```

### ポイント

| 書き方 | 意味 |
| --- | --- |
| `UPDATE tasks SET completed = 1` | `completed` 列を `1` に変える |
| `WHERE id = ?` | **どの行を変えるか**。指定した id の行だけ変わる |
| `int count = ps.executeUpdate()` | 戻り値は **変更できた行の数**。`0` なら、その id の行が無かったということ |

> **⚠️ WHERE を忘れると…**
> `UPDATE tasks SET completed = 1` だけだと、**全部のタスク** が完了になってしまいます。
> UPDATE（と DELETE）では、**WHERE を必ず書く** と覚えておきましょう。

---

## Step 5：CLI アプリにまとめる

Step1〜4 を組み合わせて、アプリにします。役割ごとに3つのクラスに分けます。

| クラス | 係 | 中身 |
| --- | --- | --- |
| `Task` | **データ** の係 | タスク1件分（tasks テーブルの1行）を入れておく |
| `TaskRepository` | **DB** の係 | Step1〜4 の SQL をメソッドにまとめたもの |
| `Main` | **画面** の係 | メニューを表示して、入力を受け取る |

```mermaid
flowchart LR
    U[ユーザー] -- 入力 --> M[Main<br>画面の係]
    M -- add / findAll / complete --> R[TaskRepository<br>DBの係]
    R -- SQL --> D[(todo.db)]
    R -- List&lt;Task&gt; --> M
    M -- show --> T[Task<br>データの係]
```

> **💡 Repository（リポジトリ）ってなに？**
> 「倉庫」という意味です。データを **しまう・取り出す** 係のクラスに、よくつけられる名前です。
> `Main` は SQL を知らなくても、`repository.add(...)` と呼ぶだけでタスクを登録できます。

### Task.java

今の `Task.java` に、`id` を追加し、バグを直しました。

```java
package todoapp;

import java.time.LocalDate;

// タスク1件分のデータ（tasks テーブルの1行）を入れておくクラス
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

    public void show() {
        String status = completed ? "完了" : "未完了";
        if (isOverdue()) {
            status = status + " ※期限切れ";
        }
        System.out.println(id + " : " + title + "（期限 " + dueDate + "） " + status);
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
```

| 変更点 | 理由 |
| --- | --- |
| `id` を追加 | 「何番のタスクを完了にするか」を指定するのに必要 |
| コンストラクタで `id` と `completed` も受け取る | DB から読み込んだ値をそのまま入れるため |
| `this.dueDate = dueDate;` を追加 | バグ修正（これが無いと `isOverdue()` でエラー） |
| `show()` で「※期限切れ」も表示 | `isOverdue()` を使う |
| `complete()` メソッドを削除 | 完了にするのは DB の係（`TaskRepository`）の仕事にしたため |

### TaskRepository.java

Step1〜4 の SQL を、それぞれ **メソッド** にしたものです。

```java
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
```

| メソッド | SQL | Step | 戻り値 |
| --- | --- | --- | --- |
| `createTable()` | CREATE TABLE | 1 | なし |
| `add(title, dueDate)` | INSERT | 2 | なし |
| `findAll()` | SELECT | 3 | `List<Task>`（全部のタスク） |
| `complete(id)` | UPDATE | 4 | `boolean`（更新できたか） |

ポイント：

- `private static final String URL = ...` … 接続先を **定数** にして、4つのメソッドで使い回しています。場所を変えたいときは1か所直すだけです。
- **日付の変換**：DB には文字列（TEXT）で保存するので、行き来するときに変換します。

  | 方向 | 書き方 |
  | --- | --- |
  | `LocalDate` → 文字列（保存するとき） | `dueDate.toString()` → `"2026-12-20"` |
  | 文字列 → `LocalDate`（読み込むとき） | `LocalDate.parse("2026-12-20")` |

- `findAll()` は、Step3 では `println` していたところを、**`Task` をつくって `List` に入れて返す** ように変えました。表示は `Main` と `Task` の仕事です。

### Main.java

```java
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
```

ポイント：

| コード | 意味 |
| --- | --- |
| `repository.createTable()` | 起動したときに、テーブルが無ければつくる。だから Step1 を実行していなくても動く |
| `while (true) { ... break; }` | `0` が入力されるまで、メニューをくり返す |
| `menu.equals("1")` | 入力は文字列のまま比べる（数字以外が入力されてもエラーにならない） |
| `LocalDate.parse(...)` | 入力された `2026-12-20` を `LocalDate` にする |
| `Integer.parseInt(...)` | 入力された `"1"` を `int` の `1` にする |

### 実行

VS Code で `Main.java` を開いて **Run▷ボタン** で実行します。
一度 `0` で終了してから、もう一度実行して `1`（一覧表示）を選ぶと、前に登録したタスクが残っていることを確認できます。

> **⚠️ 入力をまちがえると止まる**
> 期限に `12/20` のような形を入れると `DateTimeParseException`、番号に `abc` を入れると `NumberFormatException` で、プログラムが止まります。
> 今回は簡単にするため、入力のチェックはしていません（練習問題4 で直します）。

---

## まとめ

| やりたいこと | SQL | JDBC のメソッド | TaskRepository |
| --- | --- | --- | --- |
| テーブルをつくる | `CREATE TABLE IF NOT EXISTS` | `executeUpdate` | `createTable()` |
| 登録 | `INSERT INTO ... VALUES (?, ?)` | `executeUpdate` | `add()` |
| 表示 | `SELECT ... ORDER BY id` | `executeQuery` → `ResultSet` | `findAll()` |
| 更新 | `UPDATE ... SET ... WHERE id = ?` | `executeUpdate`（戻り値 = 変更した行数） | `complete()` |

- データを DB に保存すると、**プログラムを終了しても消えない**
- 画面（`Main`）・DB（`TaskRepository`）・データ（`Task`）に **係を分ける** と、それぞれのコードが短く、わかりやすくなる

---

## 練習問題

### 問題1：タイトルを変更できるようにしよう

メニューに `4: タイトル変更` を追加しましょう。番号と新しいタイトルを入力すると、タイトルが変わるようにします。

<details>
<summary>ヒント（クリックで開く）</summary>

`TaskRepository` に次のメソッドを追加して、`Main` から呼びます。

```java
public boolean updateTitle(int id, String title) throws Exception {
    // SQL: UPDATE tasks SET title = ? WHERE id = ?
    // ? が2つあるので、setString(1, title) と setInt(2, id)
}
```

</details>

### 問題2：タスクを削除できるようにしよう

メニューに `5: 削除` を追加しましょう。SQL は `DELETE FROM tasks WHERE id = ?` です。
（WHERE を忘れると全部消えるので注意！）

### 問題3：未完了のタスクだけ表示しよう

メニューに `6: 未完了だけ表示` を追加しましょう。
SQL は `SELECT ... FROM tasks WHERE completed = 0 ORDER BY due_date` です（期限の近い順）。

### 問題4（発展）：入力まちがいで止まらないようにしよう

期限や番号の入力をまちがえても、プログラムが止まらずに「入力がまちがっています」と表示するようにしましょう。

<details>
<summary>ヒント（クリックで開く）</summary>

`try` 〜 `catch` で例外をつかまえます。

```java
try {
    LocalDate dueDate = LocalDate.parse(scanner.nextLine().trim());
    repository.add(title, dueDate);
    System.out.println("登録しました");
} catch (DateTimeParseException e) {   // import java.time.format.DateTimeParseException;
    System.out.println("期限は 2026-12-20 の形で入力してください");
}
```

番号は `NumberFormatException` をつかまえます。

</details>

---

## こまったときは

| 症状 | 原因と対処 |
| --- | --- |
| `No suitable driver found for jdbc:sqlite:...` | ドライバ（jar）が見つかっていない。`chapter18/lib/sqlite-jdbc-3.51.1.1.jar` があるか、VS Code の **JAVA PROJECTS → Referenced Libraries** に表示されているか確認 |
| `[SQLITE_CANTOPEN] Unable to open the database file` | `todoapp/data` フォルダが無い → フォルダをつくる。または VS Code で `java-prog` 以外のフォルダを開いている |
| `no such table: tasks` | テーブルがまだ無い。Step1 を先に実行する（Main は自動でつくる） |
| `ClassNotFoundException: todoapp.steps.Step1` | ファイルの場所（`todoapp/steps/`）と `package todoapp.steps;` が合っているか確認 |
| 同じタスクがたくさんある | Step2 を何回も実行したため。`todoapp/data/todo.db` を削除してやり直す |
| `WARNING: A restricted method ...` と出る | 動作には問題ありません（chapter18 と同じ） |
