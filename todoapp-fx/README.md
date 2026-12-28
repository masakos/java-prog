# TODO アプリを GUI にしよう 〜 JavaFX + Maven 〜

## 今日のゴール

[todoapp](../todoapp/README.md) でつくった CLI の TODO アプリを、**ウィンドウで操作する GUI アプリ** に置きかえます。

![todoapp-fx](images/todoapp-image.png)

| CLI 版（todoapp） | GUI 版（todoapp-fx） |
| --- | --- |
| `1` を入力 → 一覧表示 | **いつも一覧が表示されている**（ListView） |
| `2` を入力 → タイトル・期限を入力 | テキスト欄とカレンダーに入力して **[登録] ボタン** |
| `3` を入力 → 番号を入力 | リストで **クリックして選んで** [完了にする] ボタン |
| `0` で終了 | ウィンドウの **×** で終了 |

このアプリで新しく学ぶのは、次の3つです。

| | 学ぶこと | ひとことで |
| --- | --- | --- |
| ① | **JavaFX** | Java で画面（ウィンドウ・ボタン・リストなど）をつくる **フレームワーク**（→ Step 3） |
| ② | **イベント処理** | 「ボタンが押されたら、これをする」を書く方法 |
| ③ | **Maven で JavaFX と SQLite を用意する** | jar を手で入れずに、`pom.xml` に書くだけで使う |

---

## Step 1：Maven プロジェクトをつくる

### フォルダ

```
todoapp-fx/                    ← VS Code ではこのフォルダを開く
├── pom.xml
└── src/main/
    ├── java/todo/                 ← package todo;
    │   ├── Launcher.java          ← 起動するためのクラス（Run▷はこれ）
    │   ├── App.java               ← 画面（JavaFX）
    │   ├── Task.java              ← タスク1件分のデータ
    │   └── TaskRepository.java    ← DB の係
    └── resources/
        └── style.css              ← 画面の見た目（CSS）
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
```

| CLI 版からの変更 | 理由 |
| --- | --- |
| `show()`（`println`）→ **`getDisplayText()`**（文字列を返す） | GUI では画面に `println` しない。**返した文字列を ListView に入れて表示する** |
| `getId()` を追加 | リストで選んだタスクの id を取り出して、「完了にする」に使うため |

### TaskRepository.java

```java
package todo;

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
    private static final String URL = "jdbc:sqlite:todo.db";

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

1行目の `package` 以外は、CLI 版と **まったく同じ** です。CLI 版からそのままコピーして、`package todo;` に変えるだけで使えます。
（コメントの Step1〜4 は、[todoapp](../todoapp/README.md) の Step のことです）

> **💡 DB の場所**
> `jdbc:sqlite:todo.db` は、**`todoapp-fx` フォルダの直下** に `todo.db` をつくります。
> CLI 版の `todoapp/todo.db` とは **別のファイル** なので、最初はタスクが空です。

---

## Step 3：画面をつくる（App.java）

### フレームワークとは？

**フレームワーク** は、アプリの **骨組み（わく組み）** です。
全体の流れはフレームワークが用意してくれているので、私たちは **決められた場所に、自分の処理を書くだけ** です。JavaFX は、画面をつくるためのフレームワークです。

ライブラリとのちがいは、**どちらがどちらを呼ぶか** です。

| | 呼び出す向き | 例 |
| --- | --- | --- |
| **ライブラリ** | **自分のコードが**、必要なときに呼ぶ | `LocalDate.now()` を自分で呼ぶ |
| **フレームワーク** | **フレームワークが**、自分のコードを呼ぶ | `start` メソッドを JavaFX が呼ぶ |

このアプリで、JavaFX がやってくれることと、自分で書くことは次のとおりです。

| JavaFX がやってくれる | 自分で書く |
| --- | --- |
| 起動の準備をして、`start` を呼ぶ | `start` の中身（どんな画面にするか） |
| ボタンが押されるのを待って、登録した処理を呼ぶ | `setOnAction` に渡す処理（押されたら何をするか） |

### 復習：継承とオーバーライド

JavaFX に「自分の処理を書く場所」を伝えるために、[chapter10](../chapter10/README.md) で学んだ **継承** と **オーバーライド** を使います。

```java
public class App extends Application {      // ① 継承
    @Override                               // ② オーバーライドの目印
    public void start(Stage stage) throws Exception {
        // ここに自分の画面をつくる
    }
}
```

| | 意味 | chapter10 では | このアプリでは |
| --- | --- | --- | --- |
| ① **継承**<br>`extends` | 親クラスの機能を引き継ぐ | `PaperBook` が `Book` を継承 | `App` が `Application`（JavaFX のクラス）を継承 |
| ② **オーバーライド**<br>`@Override` | 親クラスのメソッドを、子クラスで書き直す | `display()` を書き直した | `start()` を書き直す |

- 親クラスの `Application` では、`start` は **名前だけ決まっていて、中身がありません**。中身は、使う人が必ず書く決まりです。
- `App` で `start` を書いておくと、起動したときに **JavaFX がその `start` を呼んで** くれます。自分で `start(...)` と呼ぶ必要はありません。
- `@Override` を付けておくと、`strat` のように名前を書きまちがえたときに、コンパイルエラーで教えてくれます。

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
| `ListView<String>` | 一覧。文字列を入れると、1行ずつ表示される |

### App.java

```java
package todo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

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
    private List<Task> tasks = new ArrayList<>();   // 表示中のタスク（listView と同じ順番）
    private ListView<String> listView = new ListView<>();

    @Override
    public void start(Stage stage) throws Exception {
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
            try {
                repository.add(title, datePicker.getValue());
                titleField.clear();
                refresh();
            } catch (Exception ex) {
                System.out.println("登録できませんでした: " + ex.getMessage());
            }
        });

        completeButton.setOnAction(e -> {
            int index = listView.getSelectionModel().getSelectedIndex();
            if (index == -1) {
                return;
            }
            Task selected = tasks.get(index);
            try {
                repository.complete(selected.getId());
                refresh();
            } catch (Exception ex) {
                System.out.println("更新できませんでした: " + ex.getMessage());
            }
        });

        // ③ 部品をならべる（HBox: 横にならべる / VBox: 縦にならべる）
        HBox inputRow = new HBox(8, titleField, datePicker, addButton);
        VBox root = new VBox(8, inputRow, listView, completeButton);
        root.setPadding(new Insets(10));

        // ④ ウィンドウに表示する
        refresh();
        stage.setTitle("TODO アプリ");
        Scene scene = new Scene(root, 520, 400);
        scene.getStylesheets().add("style.css");   // CSS を読み込む
        stage.setScene(scene);
        stage.show();
    }

    // DB からタスクを読み直して、リストに表示する
    private void refresh() throws Exception {
        tasks = repository.findAll();
        listView.getItems().clear();
        for (Task task : tasks) {
            listView.getItems().add(task.getDisplayText());
        }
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

- `listView.getSelectionModel().getSelectedIndex()` … リストで **クリックして選んでいる行の番号**（0 から始まる）。何も選んでいなければ `-1`。
- `tasks.get(index)` … `tasks` と `listView` は同じ順番なので、行の番号で、選んだ `Task` を取り出せる。
- `if (... ) { return; }` … タイトルが空、または何も選ばれていないときは、何もしないで終わります。
- `try { ... } catch (Exception ex) { ... }` … DB の処理で例外が起きたときに、メッセージをターミナルに表示します。

> **💡 なぜ `throws Exception` ではなく `try-catch` なの？**
> `repository.add` などのメソッドには `throws Exception` が付いているので、呼び出す側でも例外の対応が必要です。
> `start` や `refresh` には `throws Exception` を書けますが、**`setOnAction` のラムダ式の中には書けません**。
> そこで、ボタンの処理では `try-catch` で例外をつかまえます。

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
Scene scene = new Scene(root, 520, 400);       // 中身（幅 520、高さ 400）
scene.getStylesheets().add("style.css");       // CSS を読み込む
stage.setScene(scene);                         // 中身をウィンドウに入れる
stage.show();                                  // 表示する
```

### 見た目をととのえる（style.css）

JavaFX の画面も、Web ページと同じように **CSS** で見た目を変えられます。
`src/main/resources/style.css` をつくり、④ の `scene.getStylesheets().add("style.css")` で読み込みます。

```css
/* 画面全体 */
.root {
    -fx-font-size: 14px;
    -fx-background-color: #f3f6fa;
}

/* ボタン */
.button {
    -fx-background-color: #2563eb;
    -fx-text-fill: white;
    -fx-font-weight: bold;
    -fx-background-radius: 6;
    -fx-padding: 6 16;
    -fx-cursor: hand;
}

/* ボタンにマウスをのせたとき */
.button:hover {
    -fx-background-color: #1d4ed8;
}

/* リストの1行（中身がある行だけ） */
.list-cell:filled {
    -fx-padding: 10;
}

/* リストで選んでいる行 */
.list-cell:filled:selected {
    -fx-background-color: #dbeafe;
    -fx-text-fill: #1e3a8a;
}
```

- Web の CSS とのちがいは、プロパティの名前が **`-fx-`** で始まることです（`background-color` → `-fx-background-color`）。
- `.button` は `Button`、`.list-cell` は `ListView` の1行のことです。`.root` は画面全体です。
- 色や数字を変えて、動かしてみましょう。CSS が無くても、見た目が標準にもどるだけで、アプリは動きます。
- 使えるプロパティは、公式の [JavaFX CSS リファレンス](https://openjfx.io/javadoc/25/javafx.graphics/javafx/scene/doc-files/cssref.html)（英語）で調べられます。

### refresh メソッド

```java
tasks = repository.findAll();
listView.getItems().clear();
for (Task task : tasks) {
    listView.getItems().add(task.getDisplayText());
}
```

- DB から全部のタスクを読み直して、リストを空にしてから、1件ずつ表示用の文字列を入れます。
- `Task` そのものは `tasks` に残しておき、[完了にする] のときに使います。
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
 ① JavaFX   … 画面をつくるフレームワーク。Application を継承して start をオーバーライドすると、
              JavaFX が start を呼んでくれる
              Stage（ウィンドウ）→ Scene（中身）→ VBox / HBox（箱）→ 部品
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

## フレームワークの使い方の学び方

フレームワークにはたくさんの機能があるので、**全部を覚える必要はありません**。次の順番で、使いながら少しずつ覚えます。

1. **公式の入門（Getting Started）どおりに、小さいサンプルを動かす**
2. **全体の流れをつかむ** … 「どこに自分の処理を書くのか」「それはいつ呼ばれるのか」（JavaFX なら `start` と `setOnAction`）
3. **少しだけ変えて、動かしてみる** … 文字・大きさ・ならべ方など、1か所ずつ変えると、何が変わったかわかりやすい
4. **つくりたいものに必要な機能だけ、そのつど調べる** … 「リストを出したい」→ `ListView` のページを見る

> **⚠️ 検索で見つけたコードを参考にするとき**
> 古いバージョンの書き方や、まちがいが混ざっていることがあります。**公式ドキュメントでメソッドを確認** して、自分で動かしてみましょう。

### JavaFX の公式ドキュメント

| ドキュメント | 言語 | 使いどき |
| --- | --- | --- |
| [Getting Started with JavaFX](https://openjfx.io/openjfx-docs/) | 英語 | 環境の準備と、最初のサンプル（Maven や VS Code での動かし方） |
| [JavaFX 25 API ドキュメント](https://openjfx.io/javadoc/25/) | 英語 | クラスやメソッドの使い方を調べる（**辞書** のように使う） |

### API ドキュメントでのクラスのさがし方

[最初のページ](https://openjfx.io/javadoc/25/) には `javafx.scene` が見あたりません。
ならんでいるのは、パッケージをまとめた **モジュール** だからです。`Scene` は `javafx.graphics` の中にあります。

```
モジュール   javafx.graphics      ← 最初のページに出る
パッケージ     └─ javafx.scene    ← import に書く名前
クラス             └─ Scene
```

さがし方は2つあります。

1. **検索する（おすすめ）** … 右上の検索欄に `Scene` と入れて、候補から `javafx.scene.Scene` を選ぶ
2. **順番にたどる** … `javafx.graphics` → `javafx.scene` → `Scene` の順にクリックする

> **💡 `import` を見よう**
> 検索すると、似た名前のクラスも出てきます。**`import` に書いてある名前と同じもの** を選びましょう。

App.java で使っているクラスは、次の場所にあります。

| モジュール | パッケージ | クラス |
| --- | --- | --- |
| `javafx.graphics`<br>（ウィンドウや箱などの土台） | `javafx.application` | `Application` |
| | `javafx.stage` | `Stage` |
| | `javafx.scene` | `Scene` |
| | `javafx.scene.layout` | `HBox`、`VBox` |
| | `javafx.geometry` | `Insets` |
| `javafx.controls`<br>（ボタンなどの部品） | `javafx.scene.control` | `Button`、`TextField`、`DatePicker`、`ListView` |

`pom.xml` には `javafx-controls` しか書いていませんが、`controls` が必要とする `graphics` も、Maven が自動で入れてくれます。

### API ドキュメントの見方

例として、[Button のページ](https://openjfx.io/javadoc/25/javafx.controls/javafx/scene/control/Button.html) を開いてみましょう。

| 見る場所 | わかること |
| --- | --- |
| 一番上の説明 | 何をするクラスか。短いサンプルコードがのっていることもある |
| Constructor Summary | `new` のしかた（`new Button("登録")` など） |
| Method Summary | 使えるメソッドの一覧 |
| **Methods inherited from class ...** | **親クラスから継承した** メソッドの一覧 |

`setOnAction` は、`Button` 自身のメソッドではなく、親クラスの `ButtonBase` から **継承した** メソッドです。
さがしているメソッドが見つからないときは、「Methods inherited from class ...」も見てみましょう。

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

1. `TaskRepository` に `delete(int id)` を追加（SQL は `DELETE FROM tasks WHERE id = ?`。書き方は `complete` とほとんど同じ）
2. `App` に [削除] ボタンをつくり、[完了にする] ボタンと同じように `setOnAction` を書く
3. ボタンを横にならべたいときは、`new HBox(8, completeButton, deleteButton)` を `VBox` に入れる

### 問題3：件数を表示しよう

`Label` を使って、リストの下に「全 3 件（未完了 1 件）」のように表示しましょう。
`refresh()` の中で、`label.setText(...)` すれば、登録・完了のたびに更新されます。

`Label` はまだ使っていない部品です。[Label の API ドキュメント](https://openjfx.io/javadoc/25/javafx.controls/javafx/scene/control/Label.html) で、`new` のしかたを調べてみましょう。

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
