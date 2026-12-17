# TODO アプリを GUI にしよう 〜 JavaFX + Maven 〜

## 今日のゴール

[todoapp](../todoapp/README.md) でつくった CLI の TODO アプリを、**ウィンドウで操作する GUI アプリ** に置きかえます。

```
┌─ TODO アプリ ─────────────────────────────────────────┐
│ [タイトル          ] [2026/12/17   📅] [登録]          │
│ ┌──────────────────────────────────────────────────┐ │
│ │ Javaの課題（期限 2026-12-20） ✔ 完了              │ │
│ │ 買い物（期限 2026-12-01） 未完了 ※期限切れ        │ │
│ │                                                  │ │
│ └──────────────────────────────────────────────────┘ │
│ [選んだタスクを完了にする]                             │
└──────────────────────────────────────────────────────┘
```

| CLI 版（todoapp） | GUI 版（todoapp-fx） |
| --- | --- |
| `1` を入力 → 一覧表示 | **いつも一覧が表示されている**（ListView） |
| `2` を入力 → タイトル・期限を入力 | テキスト欄とカレンダーに入力して **[登録] ボタン** |
| `3` を入力 → 番号を入力 | リストで **クリックして選んで** [完了にする] ボタン |
| `0` で終了 | ウィンドウの **×** で終了 |

このアプリで新しく学ぶのは、次の3つです。

| | 学ぶこと | ひとことで |
| --- | --- | --- |
| ① | **JavaFX** | Java で画面（ウィンドウ・ボタン・リストなど）をつくるライブラリ |
| ② | **イベント処理** | 「ボタンが押されたら、これをする」を書く方法 |
| ③ | **Maven で JavaFX と SQLite を用意する** | jar を手で入れずに、`pom.xml` に書くだけで使う |

---

## Step 1：Maven プロジェクトをつくる

### フォルダ

```
todoapp-fx/                    ← VS Code ではこのフォルダを開く
├── pom.xml
└── src/main/java/todo/        ← package todo;
    ├── Launcher.java          ← 起動するためのクラス（Run▷はこれ）
    ├── App.java               ← 画面（JavaFX）
    ├── Task.java              ← タスク1件分のデータ
    └── TaskRepository.java    ← DB の係
```

> **⚠️ 注意**
> VS Code では、必ず **`todoapp-fx` フォルダそのもの** を開いてください（pokemon-get と同じ）。

### pom.xml

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <!-- ① このプロジェクトの名前 -->
    <groupId>com.example</groupId>
    <artifactId>todoapp-fx</artifactId>
    <version>1.0</version>

    <!-- ② 設定（Javaのバージョンと文字コード） -->
    <properties>
        <maven.compiler.release>25</maven.compiler.release>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    </properties>

    <!-- ③ 使いたいライブラリ -->
    <dependencies>
        <!-- 画面（ボタン・リストなど）をつくる JavaFX -->
        <dependency>
            <groupId>org.openjfx</groupId>
            <artifactId>javafx-controls</artifactId>
            <version>25.0.5</version>
        </dependency>
        <!-- SQLite のドライバ（chapter18 で手で入れた jar と同じもの） -->
        <dependency>
            <groupId>org.xerial</groupId>
            <artifactId>sqlite-jdbc</artifactId>
            <version>3.51.1.1</version>
        </dependency>
    </dependencies>

    <!-- ④ mvn javafx:run で実行するための設定 -->
    <build>
        <plugins>
            <plugin>
                <groupId>org.openjfx</groupId>
                <artifactId>javafx-maven-plugin</artifactId>
                <version>0.0.8</version>
                <configuration>
                    <mainClass>todo.App</mainClass>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

| 場所 | 意味 |
| --- | --- |
| ③ `javafx-controls` | **JavaFX**。ボタンやリストなどの部品が入っている。Java 11 から JDK に入らなくなったので、ライブラリとして追加する |
| ③ `sqlite-jdbc` | **SQLite のドライバ**。chapter18 では jar を手でダウンロードしたが、Maven なら1行書くだけ |
| ④ `javafx-maven-plugin` | `mvn javafx:run` というコマンドで実行するための設定（Run▷ボタンだけなら使わない） |

> **💡 JavaFX のバージョン**
> JavaFX のバージョンは、JDK のバージョンにそろえておくと安心です（JDK 25 → JavaFX 25）。

---

## Step 2：Task.java と TaskRepository.java

CLI 版のものを、**GUI で使いやすいように少しだけ変えた** ものです。

### Task.java

```java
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
```

| CLI 版からの変更 | 理由 |
| --- | --- |
| `show()`（`println`）→ **`toString()`**（文字列を返す） | GUI では画面に `println` しない。**ListView は、入れたオブジェクトの `toString()` を表示する** |
| `getId()` を追加 | リストで選んだタスクの id を取り出して、「完了にする」に使うため |

### TaskRepository.java

```java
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
```

SQL は CLI 版と **まったく同じ** です。コードを短くするために、3つの工夫をしています。

| 工夫 | 説明 |
| --- | --- |
| **try-with-resources**<br>`try (Connection conn = ...) { }` | `try ( )` の中でつくったものは、`{ }` を出るときに **自動で close される**。`close()` を書かなくてよく、書き忘れもなくなる |
| **`execute` メソッドにまとめる** | CREATE・INSERT・UPDATE は「SQL を準備 → `?` に値を入れる → `executeUpdate`」が同じなので、1つのメソッドにまとめた |
| **`Object... params`**（可変長引数） | 引数を **いくつでも** 渡せる。`execute(sql, title, date)` と書くと、`params` は `{title, date}` の配列になる。`setObject` は、文字列でも数値でも入れられる |

> **💡 なぜ `RuntimeException` にするの？**
> `SQLException` は「`throws` を書くか `try-catch` しなさい」と言われる例外です。
> ボタンを押したときの処理（Step 3）では `throws` を書けないので、
> ここで `RuntimeException`（`throws` を書かなくてよい例外）に包み直しています。

> **💡 DB の場所**
> `jdbc:sqlite:todo.db` は、**`todoapp-fx` フォルダの直下** に `todo.db` をつくります。
> CLI 版の `todoapp/data/todo.db` とは **別のファイル** なので、最初はタスクが空です。

---

## Step 3：画面をつくる（App.java）

### JavaFX の画面のしくみ

JavaFX の画面は、**入れ子の箱** でできています。

```
Stage（ウィンドウ）
 └─ Scene（ウィンドウの中身。大きさ 520×400）
     └─ VBox（縦にならべる箱） root
         ├─ HBox（横にならべる箱） inputRow
         │   ├─ TextField（タイトル入力欄）
         │   ├─ DatePicker（カレンダーで日付を選ぶ欄）
         │   └─ Button（登録）
         ├─ ListView（タスクの一覧）
         └─ Button（選んだタスクを完了にする）
```

| 部品 | 役割 |
| --- | --- |
| `Stage` | **ウィンドウ**そのもの。タイトルバーや × ボタンがある |
| `Scene` | ウィンドウの **中身** |
| `VBox` / `HBox` | 部品を **縦（Vertical）/ 横（Horizontal）** にならべる箱 |
| `TextField` | 1行の文字入力欄 |
| `DatePicker` | 日付入力欄。📅 を押すとカレンダーが出る。`getValue()` で `LocalDate` が取れる |
| `Button` | ボタン |
| `ListView<Task>` | 一覧。`Task` を入れると、`toString()` の文字が1行ずつ表示される |

### App.java

```java
package todo;

import java.time.LocalDate;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

// TODO 管理の GUI アプリ（表示・登録・更新）
public class App extends Application {
    private TaskRepository repository = new TaskRepository();
    private ListView<Task> listView = new ListView<>();

    @Override
    public void start(Stage stage) {
        repository.createTable();

        // ① 部品をつくる
        TextField titleField = new TextField();
        titleField.setPromptText("タイトル");
        DatePicker datePicker = new DatePicker(LocalDate.now());
        Button addButton = new Button("登録");
        Button completeButton = new Button("選んだタスクを完了にする");

        // ② ボタンを押したときの処理
        addButton.setOnAction(e -> {
            String title = titleField.getText().trim();
            if (title.isEmpty()) {
                return;
            }
            repository.add(title, datePicker.getValue());
            titleField.clear();
            refresh();
        });

        completeButton.setOnAction(e -> {
            Task selected = listView.getSelectionModel().getSelectedItem();
            if (selected == null) {
                return;
            }
            repository.complete(selected.getId());
            refresh();
        });

        // ③ 部品をならべる（HBox: 横にならべる / VBox: 縦にならべる）
        HBox inputRow = new HBox(8, titleField, datePicker, addButton);
        VBox root = new VBox(8, inputRow, listView, completeButton);
        root.setPadding(new Insets(10));

        // ④ ウィンドウに表示する
        refresh();
        stage.setTitle("TODO アプリ");
        stage.setScene(new Scene(root, 520, 400));
        stage.show();
    }

    // DB からタスクを読み直して、リストに表示する
    private void refresh() {
        listView.getItems().setAll(repository.findAll());
    }
}
```

### ① 部品をつくる

`new` で部品をつくるだけです。この時点では、まだ画面には出ていません。

- `setPromptText("タイトル")` … 何も入力されていないときに、うすい字で表示されるヒント
- `new DatePicker(LocalDate.now())` … 最初から今日の日付が入っている

### ② ボタンを押したときの処理（イベント処理）

```java
addButton.setOnAction(e -> {
    // ボタンが押されたときに、ここが実行される
});
```

- `setOnAction(...)` で、「**ボタンが押されたら、これをする**」を登録します。
- `e -> { ... }` は **ラムダ式**。「押されたときの処理」をそのまま渡す書き方です（`e` には「どんなイベントか」の情報が入る。今回は使わない）。
- CLI 版では `while` でくり返して入力を待っていましたが、GUI では **JavaFX が押されるのを待っていてくれる** ので、`while` はいりません。

| ボタン | やること | CLI 版で言うと |
| --- | --- | --- |
| [登録] | 入力欄の文字と日付で `repository.add` → 入力欄を空にする → 一覧を更新 | メニュー `2` |
| [完了にする] | リストで選ばれているタスクの id で `repository.complete` → 一覧を更新 | メニュー `3` |

- `listView.getSelectionModel().getSelectedItem()` … リストで **クリックして選んでいる** `Task`。何も選んでいなければ `null`。
- `if (... ) { return; }` … タイトルが空、または何も選ばれていないときは、何もしないで終わります。

### ③ 部品をならべる

```java
HBox inputRow = new HBox(8, titleField, datePicker, addButton);   // 3つを横に
VBox root = new VBox(8, inputRow, listView, completeButton);      // 3つを縦に
root.setPadding(new Insets(10));                                  // まわりに 10 の余白
```

- 最初の `8` は、部品と部品の **すきま**（ピクセル）です。
- `HBox` を `VBox` の中に入れる、というように **箱を入れ子にして** 画面をつくります。

### ④ ウィンドウに表示する

```java
stage.setTitle("TODO アプリ");                 // タイトルバーの文字
stage.setScene(new Scene(root, 520, 400));     // 中身（幅 520、高さ 400）
stage.show();                                  // 表示する
```

### refresh メソッド

```java
listView.getItems().setAll(repository.findAll());
```

- DB から全部のタスクを読み直して、リストの中身を **まるごと入れかえ** ます。
- 起動したとき・登録したとき・完了にしたときに呼んで、画面と DB をそろえます。

### App の動き

```mermaid
sequenceDiagram
    actor U as ユーザー
    participant A as App
    participant R as TaskRepository
    participant D as todo.db

    A->>R: createTable() / findAll()
    R->>D: CREATE TABLE / SELECT
    A-->>U: ウィンドウを表示（一覧つき）
    U->>A: タイトル・日付を入力して [登録]
    A->>R: add(title, date)
    R->>D: INSERT
    A->>R: findAll()（refresh）
    A-->>U: 一覧を更新
    U->>A: タスクを選んで [完了にする]
    A->>R: complete(id)
    R->>D: UPDATE
    A->>R: findAll()（refresh）
    A-->>U: 一覧を更新
```

---

## Step 4：実行する（Launcher.java）

### Launcher.java

```java
package todo;

import javafx.application.Application;

// VS Code の Run▷ボタンで起動するためのクラス（App を起動するだけ）
public class Launcher {
    public static void main(String[] args) {
        Application.launch(App.class, args);
    }
}
```

`Application.launch(App.class)` を呼ぶと、JavaFX が準備をして、`App` の `start` メソッドを呼んでくれます。

> **💡 なぜ App に main を書かないの？**
> `Application` を継承したクラス（`App`）を直接 Run▷ で実行すると、次のエラーになります。
>
> ```
> エラー: JavaFXランタイム・コンポーネントが不足しており、このアプリケーションの実行に必要です
> ```
>
> JavaFX を Maven のライブラリとして使うときの決まりごとのようなものです。
> **`Application` を継承していない別のクラス**（`Launcher`）から起動すると、このエラーを避けられます。

### VS Code で実行する

1. VS Code で **`todoapp-fx` フォルダ** を開く（`pom.xml` が一番上に見える状態）
2. 右下が `Java: Ready` になるまで待つ（初回は JavaFX と SQLite のダウンロードがある）
3. **`Launcher.java`** を開いて、右上の **Run▷ボタン**（Run Java）をクリック

ウィンドウが開いたら成功です。タスクを登録して、ウィンドウを閉じ、もう一度起動しても残っていることを確認しましょう。

> 実行すると、ターミナルに次のような表示が出ることがありますが、**動作には問題ありません**。
> ```
> 警告: Unsupported JavaFX configuration: classes were loaded from 'unnamed module @...'
> WARNING: A restricted method in java.lang.System has been called
> ```

### （参考）mvn コマンドで実行する

Maven をインストールしている人は、`todoapp-fx` フォルダで次のコマンドでも実行できます。

```
mvn compile javafx:run
```

---

## まとめ

```
 ① JavaFX   … Stage（ウィンドウ）→ Scene（中身）→ VBox / HBox（箱）→ 部品
              部品を new して、箱に入れて、stage.show() で表示する

 ② イベント … button.setOnAction(e -> { 押されたときの処理 });
              CLI の while + Scanner の代わりに、JavaFX がボタンが押されるのを待ってくれる

 ③ Maven    … pom.xml に JavaFX と sqlite-jdbc を書くだけで、jar を手で用意しなくてよい
              起動は Application を継承していない Launcher から
```

CLI 版と GUI 版で **変わったのは画面の部分（Main → App）だけ** です。
DB の係（`TaskRepository`）とデータ（`Task`）は、ほとんどそのまま使えました。
**係を分けておく** と、画面を作りかえるときにも、ほかの部分を使い回せます。

---

## 練習問題

### 問題1：Enter キーでも登録できるようにしよう

タイトルを入力して **Enter キー** を押したときも登録されるようにしましょう。

<details>
<summary>ヒント（クリックで開く）</summary>

`TextField` も `setOnAction` を持っていて、Enter キーで呼ばれます。
登録の処理を `addButton.setOnAction(...)` と同じにしたいので、

```java
titleField.setOnAction(addButton.getOnAction());
```

と書くと、ボタンと同じ処理を使い回せます。

</details>

### 問題2：タスクを削除できるようにしよう

[削除] ボタンを追加して、選んだタスクを削除できるようにしましょう。

1. `TaskRepository` に `delete(int id)` を追加（SQL は `DELETE FROM tasks WHERE id = ?`。`execute` を使えば1行）
2. `App` に [削除] ボタンをつくり、[完了にする] ボタンと同じように `setOnAction` を書く
3. ボタンを横にならべたいときは、`new HBox(8, completeButton, deleteButton)` を `VBox` に入れる

### 問題3：件数を表示しよう

`Label` を使って、リストの下に「全 3 件（未完了 1 件）」のように表示しましょう。
`refresh()` の中で、`label.setText(...)` すれば、登録・完了のたびに更新されます。

---

## こまったときは

| 症状 | 原因と対処 |
| --- | --- |
| `JavaFXランタイム・コンポーネントが不足しており…` | `App.java` を Run▷ している。**`Launcher.java`** を Run▷ する |
| `import javafx...` に赤い波線 | VS Code で `todoapp-fx` フォルダを開いているか確認。`Ctrl + Shift + P` →「Java: Reload Projects」 |
| `No suitable driver found for jdbc:sqlite:...` | `pom.xml` の `sqlite-jdbc` の書きまちがい。保存して Reload Projects |
| ▷ を押しても動かない / jar が見つからない | ▷ が Code Runner の「Run Code」になっていないか確認。「**Run Java**」を選ぶ |
| CLI 版で登録したタスクが表示されない | DB ファイルが別（`todoapp-fx/todo.db`）だから。正常です |
| リストの日本語が □ になる | 日本語フォントが無い環境。Windows の標準環境ならふつうは表示される |
