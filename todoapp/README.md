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
> JDBC（`Connection` / `PreparedStatement` / `ResultSet`）の基本は学んだものとして進めます。
> プロジェクトは、**新しい `todoapp` フォルダをつくるところから** 始めます。

> **📁 このフォルダについて**
> ここにあるファイルは、コードを **コピーするための完成見本** です。
> 自分のプロジェクトは別の場所に新しくつくり、必要なコードをここからコピーして進めましょう。

### 今日の進め方

| Step | やること | SQL | ファイル |
| --- | --- | --- | --- |
| 0 | プロジェクトをつくる（フォルダ・Maven） | | `pom.xml` |
| 1 | テーブルをつくる | `CREATE TABLE` | `steps/Step1.java` |
| 2 | タスクを登録する | `INSERT` | `steps/Step2.java` |
| 3 | タスクを一覧表示する | `SELECT` | `steps/Step3.java` |
| 4 | タスクを更新する（完了にする） | `UPDATE` | `steps/Step4.java` |
| 5 | 日付を扱う（`LocalDate`） | | `steps/Step5.java` |
| 6 | CLI アプリにまとめる | | `Task.java` `TaskRepository.java` `Main.java` |

`.java` ファイルは、すべて `src/main/java/todoapp/` の中につくります。

Step1〜4 は、**1つの SQL を1つのファイルで試す** 練習です。Step5 で日付の扱い方を試して、Step6 で全部を組み合わせてアプリにします。

### 完成したときのフォルダ

```
todoapp/                             ← ルートフォルダ（VS Code ではここを開く）
├── pom.xml                          ← Maven の設定ファイル（使うライブラリを書く）
├── src/main/java/                   ← Java のソースコードはこの中に置く
│   └── todoapp/                     ← package todoapp;
│       ├── Main.java                ← CLI アプリ（メニューと入力）
│       ├── Task.java                ← タスク1件分のデータ
│       ├── TaskRepository.java      ← DB とやりとりする係
│       └── steps/                   ← package todoapp.steps;
│           └── Step1.java 〜 Step5.java
├── target/                          ← コンパイルすると自動でできる
└── todo.db                          ← プログラムを実行すると自動でできる
```

---

## Step 0：プロジェクトをつくる

何もないところから、新しいプロジェクトとしてつくります。

### ① todoapp フォルダをつくって、VS Code で開く

1.  **`todoapp`** という名前のフォルダを新しくつくる
   （**ほかのプロジェクトのフォルダの中にはつくらない**）
2. VS Code の「ファイル」→「フォルダーを開く」で、**`todoapp` フォルダ** を開く

この `todoapp` フォルダが、プロジェクトの **ルートフォルダ**（いちばん上のフォルダ）になります。

> **⚠️ 注意**
> VS Code では、必ず **`todoapp` フォルダそのもの** を開いてください。
> ひとつ上のフォルダを開くと、ライブラリが見つからなかったり、DB ファイルが別の場所にできたりします。

### ② pom.xml をつくる

Java から SQLite を使うには、**ドライバ**（`sqlite-jdbc`）というライブラリの jar ファイルが必要です。
このプロジェクトでは、jar を手でダウンロードせずに、**Maven（メイヴン）** に用意してもらいます。
`pom.xml` に「このライブラリを使います」と書くと、Maven が自動でダウンロードしてくれます。

> **💡 Maven のインストールは不要**
> VS Code の拡張機能 **Extension Pack for Java** に、Maven のしくみが組み込まれています。
> 拡張機能が入っていることを確認しておきましょう。

`todoapp` フォルダの **直下** に `pom.xml` をつくり、次の内容を書きます。

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <!-- ① このプロジェクトの名前 -->
    <groupId>com.example</groupId>
    <artifactId>todoapp</artifactId>
    <version>1.0</version>

    <!-- ② 設定（Javaのバージョンと文字コード） -->
    <properties>
        <maven.compiler.release>25</maven.compiler.release>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
        <!-- mvn exec:java で実行するクラス（-Dexec.mainClass=... で変更できる） -->
        <exec.mainClass>todoapp.Main</exec.mainClass>
    </properties>

    <!-- ③ 使いたいライブラリ（SQLite のドライバ） -->
    <dependencies>
        <dependency>
            <groupId>org.xerial</groupId>
            <artifactId>sqlite-jdbc</artifactId>
            <version>3.51.1.1</version>
        </dependency>
    </dependencies>

    <!-- ④ mvn exec:java で実行するための設定 -->
    <build>
        <plugins>
            <plugin>
                <groupId>org.codehaus.mojo</groupId>
                <artifactId>exec-maven-plugin</artifactId>
                <version>3.7.0</version>
            </plugin>
        </plugins>
    </build>
</project>
```

| 場所 | 意味 |
| --- | --- |
| ① `groupId` `artifactId` `version` | プロジェクトの名前。`artifactId` はフォルダ名と同じにしておくとわかりやすい |
| ② `properties` | Java 25 を使う、文字コードは UTF-8（`exec.mainClass` は `mvn` コマンド用） |
| ③ `dependencies` | **使いたいライブラリのリスト**。ここに SQLite のドライバを書いた |
| ④ `plugins` | `mvn exec:java` というコマンドで実行するための設定（Run▷ボタンだけなら使わない） |

### ③ VS Code に読み込ませる

`pom.xml` を保存すると、VS Code が読み込みを始めます。

- 右下に「**ビルド ファイルが変更されました…同期しますか？**」と出たら「**はい**」（または「常に」）をクリック
- 右下（ステータスバー）が `Java: Ready` になるまで待つ（初回はドライバのダウンロードがあるので、少し時間がかかる）
- うまく読み込まれないときは、`Ctrl + Shift + P` →「**Java: Reload Projects**」を実行

> **💡 jar はどこにあるの？**
> ダウンロードされた jar は、`todoapp` の中ではなく、自分のユーザーフォルダの `.m2/repository` に保存されます。
> エクスプローラーの **JAVA PROJECTS → Maven Dependencies** に `sqlite-jdbc-3.51.1.1.jar` が表示されていれば準備完了です。

### ④ ソースコードを入れるフォルダをつくる

Maven では、Java のソースコードを **`src/main/java`** の中に置くと決まっています。
`todoapp` の中に `src` → `main` → `java` → `todoapp` → `steps` の順にフォルダをつくります。

package 名は、**`src/main/java` から下のフォルダ名** で決まります（`src.main.java` は書きません）。

| ファイルの場所 | 1行目に書く package |
| --- | --- |
| `src/main/java/todoapp/Main.java` | `package todoapp;` |
| `src/main/java/todoapp/steps/Step1.java` | `package todoapp.steps;` |

> **💡 `todoapp` フォルダが2つある？**
> いちばん上の `todoapp` は **プロジェクトのルートフォルダ**、`src/main/java` の中の `todoapp` は **package のフォルダ** です。
> 名前は同じですが、役割がちがいます。


### 実行のしかた

1. 実行したいファイル（例：`Step1.java`）を開く
2. エディタの右上にある **Run▷ボタン**（Run Java）をクリックする


### なぜデータベースを使うの？

タスクを `ArrayList` に入れるだけのプログラムには、次の問題があります。

| 問題 | 理由 |
| --- | --- |
| プログラムを終了すると、タスクが **消えてしまう** | `ArrayList` はメモリの中にしかないから |
| タスクを追加するには、**コードを書きかえる** 必要がある | 入力を受け取るしくみがないから |

そこで、

- タスクは **データベース** に保存する → 終了しても消えない
- **Scanner** でメニューと入力を受け取る → コードを書きかえずに追加できる

ようにします。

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

`src/main/java/todoapp/steps/Step1.java` をつくります。

```java
package todoapp.steps;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

// Step1: データベースとテーブルをつくる（CREATE TABLE）
public class Step1 {
    public static void main(String[] args) throws Exception {
        // ① データベースに接続する（ファイルが無ければ、新しくつくられる）
        Connection conn = DriverManager.getConnection("jdbc:sqlite:todo.db");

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

`todoapp` フォルダの直下に `todo.db` というファイルができていれば成功です。

### ポイント

| 書き方 | 意味 |
| --- | --- |
| `jdbc:sqlite:todo.db` | DB ファイルの場所。**ファイルが無ければ自動でつくられる** |
| `CREATE TABLE IF NOT EXISTS` | テーブルをつくる。**もうあるときは何もしない**ので、何回実行してもエラーにならない |
| `PRIMARY KEY AUTOINCREMENT` | 行を区別する番号。登録するたびに **自動で 1, 2, 3 …** と増える |
| `NOT NULL` | 空っぽ（NULL）は入れられない |
| `DEFAULT 0` | 値を指定しなかったら `0` が入る（＝登録したときは未完了） |
| `"""` 〜 `"""` | **テキストブロック**。複数行の文字列をそのまま書ける（Java 15 から） |
| `executeUpdate` | 結果の表を返さない SQL（CREATE / INSERT / UPDATE / DELETE）を実行する |

> **💡 DB ファイルができる場所**
> `jdbc:sqlite:todo.db` は、**プログラムを実行した場所** に `todo.db` をつくります。
> VS Code で `todoapp` フォルダを開いて Run▷ボタンで実行すれば、`todoapp` の直下にできます。

---

## Step 2：タスクを登録する（INSERT）

### steps/Step2.java

`src/main/java/todoapp/steps/Step2.java` をつくります。

```java
package todoapp.steps;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;

// Step2: タスクを登録する（INSERT）
public class Step2 {
    public static void main(String[] args) throws Exception {
        // ① データベースに接続する
        Connection conn = DriverManager.getConnection("jdbc:sqlite:todo.db");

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
  あとでユーザーが入力した文字を入れるので、SQL インジェクションを防ぐためにも `?` を使います。

> **⚠️ 実行するたびに増える**
> Step2 を2回実行すると、同じタスクが4件になります。やり直したいときは `todo.db` を削除して、Step1 からやり直しましょう。

---

## Step 3：タスクを一覧表示する（SELECT）

### steps/Step3.java

`src/main/java/todoapp/steps/Step3.java` をつくります。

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
        Connection conn = DriverManager.getConnection("jdbc:sqlite:todo.db");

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

`src/main/java/todoapp/steps/Step4.java` をつくります。

```java
package todoapp.steps;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;

// Step4: タスクを更新する（UPDATE）
public class Step4 {
    public static void main(String[] args) throws Exception {
        // ① データベースに接続する
        Connection conn = DriverManager.getConnection("jdbc:sqlite:todo.db");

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

## Step 5：日付を扱う（LocalDate）

アプリにまとめる前に、期限を扱うための **日付のクラス** を試しておきましょう。

### 日付専用のクラスを使おう

プログラムで日付を扱うときは、単なる文字列や数字として扱うと、日付の計算や比較が難しくなります。
Java では、日付を扱うための **専用クラス** を使うと便利です。

例えば、次のような処理が簡単にできます。

- 日付の大小を比較する
- 1週間後や1か月後の日付を計算する
- 2つの日付の間の日数を求める
- 年・月・日を取り出す

Java では、`LocalDate` や `LocalDateTime` などのクラスが用意されています。

| クラス | 扱うもの | 例 |
| --- | --- | --- |
| `LocalDate` | **日付** だけ | `2026-12-20` |
| `LocalDateTime` | **日付と時刻** | `2026-12-20T10:30` |

TODO アプリの期限は日付だけでよいので、**`LocalDate`** を使います。

### steps/Step5.java

`src/main/java/todoapp/steps/Step5.java` をつくります。このファイルでは DB は使いません。

```java
package todoapp.steps;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

// Step5: 日付を扱う（LocalDate）
public class Step5 {
    public static void main(String[] args) {
        // ① 日付をつくる
        LocalDate today = LocalDate.now();                    // 今日
        LocalDate report = LocalDate.of(2026, 12, 20);        // 年・月・日を指定する
        LocalDate review = LocalDate.parse("2026-12-25");     // 文字列からつくる
        System.out.println("今日       : " + today);
        System.out.println("Javaの課題 : " + report);
        System.out.println("DBの復習   : " + review);

        // ② 日付の大小を比較する
        System.out.println("課題は復習より前？ : " + report.isBefore(review));
        System.out.println("課題は復習より後？ : " + report.isAfter(review));
        System.out.println("課題と復習は同じ日？ : " + report.equals(review));

        // ③ 1週間後や1か月後の日付を計算する
        System.out.println("課題の1週間後 : " + report.plusWeeks(1));
        System.out.println("課題の1か月後 : " + report.plusMonths(1));

        // ④ 2つの日付の間の日数を求める
        long days = ChronoUnit.DAYS.between(report, review);
        System.out.println("課題から復習まで : " + days + "日");

        // ⑤ 年・月・日を取り出す
        System.out.println(report.getYear() + "年"
                + report.getMonthValue() + "月"
                + report.getDayOfMonth() + "日");

        // ⑥ 期限切れかどうか調べる（今日が期限より後なら、期限切れ）
        System.out.println("課題は期限切れ？ : " + today.isAfter(report));
    }
}
```

### 実行結果

「今日」と、最後の「期限切れ？」の結果は、**実行した日によって変わります**（下は 2026年12月28日 に実行した例）。

```
今日       : 2026-12-28
Javaの課題 : 2026-12-20
DBの復習   : 2026-12-25
課題は復習より前？ : true
課題は復習より後？ : false
課題と復習は同じ日？ : false
課題の1週間後 : 2026-12-27
課題の1か月後 : 2027-01-20
課題から復習まで : 5日
2026年12月20日
課題は期限切れ？ : true
```

### ポイント

| やりたいこと | 書き方 |
| --- | --- |
| 今日の日付 | `LocalDate.now()` |
| 年・月・日を指定してつくる | `LocalDate.of(2026, 12, 20)` |
| 文字列からつくる | `LocalDate.parse("2026-12-25")`（`年4けた-月2けた-日2けた` の形で書く） |
| 文字列にする | `date.toString()` → `"2026-12-20"` |
| 比較する | `a.isBefore(b)`（a が b より前）、`a.isAfter(b)`（a が b より後）、`a.equals(b)`（同じ日） |
| 〇日後・〇週間後・〇か月後 | `plusDays(3)`、`plusWeeks(1)`、`plusMonths(1)` |
| 間の日数 | `ChronoUnit.DAYS.between(a, b)`（a から b まで。結果は `long`） |
| 年・月・日を取り出す | `getYear()`、`getMonthValue()`、`getDayOfMonth()` |

#### `of` と `parse` のちがい

どちらも同じ `LocalDate` ができます。ちがうのは **何を渡すか** です。

| | 渡すもの | 例 | 使う場面 |
| --- | --- | --- | --- |
| `of` | **数字** を3つ（年, 月, 日） | `LocalDate.of(2026, 12, 25)` | コードの中で日付を直接書くとき |
| `parse` | **文字列** を1つ | `LocalDate.parse("2026-12-25")` | ユーザーの入力や、DB から読み込んだ文字列を日付にするとき |

`parse` は `2026-12-25` の形だけ読み取れます。`"2026/12/25"` や `"2026-1-5"`（正しくは `"2026-01-05"`）を渡すと、`DateTimeParseException` というエラーになります。

> **💡 `new` は使わない**
> `LocalDate` は `new LocalDate(...)` ではなく、`LocalDate.now()` や `LocalDate.of(...)` でつくります。

> **⚠️ `plusDays` をしても、元の日付は変わらない**
> `report.plusDays(1);` と書いただけでは、`report` は変わりません。
> 計算した **新しい日付** が返ってくるので、`LocalDate nextDay = report.plusDays(1);` のように変数に入れて使います。

> **✏️ やってみよう**
> 1. `LocalDate.of(...)` を自分の誕生日に変えて、生まれてから今日までの日数を表示してみましょう。
> 2. 今日から100日後の日付を表示してみましょう。

### 公式ドキュメント

ほかにどんなメソッドがあるかは、Java の公式ドキュメント（日本語）で調べられます。

- [LocalDate](https://docs.oracle.com/javase/jp/25/docs/api/java.base/java/time/LocalDate.html)
- [LocalDateTime](https://docs.oracle.com/javase/jp/25/docs/api/java.base/java/time/LocalDateTime.html)
- [ChronoUnit](https://docs.oracle.com/javase/jp/25/docs/api/java.base/java/time/temporal/ChronoUnit.html)（日数などの単位）

次の Step 6 では、`isAfter` を使って「期限切れかどうか」を調べます。

---

## Step 6：CLI アプリにまとめる

Step1〜5 を組み合わせて、アプリにします。役割ごとに3つのクラスに分けます。
3つとも `src/main/java/todoapp/` の直下（`steps` の外）につくります。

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

tasks テーブルの1行を、1つのオブジェクトとして扱うためのクラスです。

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

| コード | 意味 |
| --- | --- |
| `id` | 「何番のタスクを完了にするか」を指定するのに使う |
| コンストラクタ | DB から読み込んだ4つの値を、そのままフィールドに入れる |
| `isOverdue()` | **未完了** で、**期限を過ぎている** とき `true` |
| `show()` | タスクを1行で表示する。期限切れなら「※期限切れ」もつける |

> **💡 完了にするメソッドが無いのはなぜ？**
> 完了にするには DB を書きかえる必要があるので、DB の係（`TaskRepository`）の仕事にしています。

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

| メソッド | SQL | Step | 戻り値 |
| --- | --- | --- | --- |
| `createTable()` | CREATE TABLE | 1 | なし |
| `add(title, dueDate)` | INSERT | 2 | なし |
| `findAll()` | SELECT | 3 | `List<Task>`（全部のタスク） |
| `complete(id)` | UPDATE | 4 | `boolean`（更新できたか） |

ポイント：

- `private static final String URL = ...` … 接続先を **定数** にして、4つのメソッドで使い回しています。場所を変えたいときは1か所直すだけです。
- **日付の変換**：DB には文字列（TEXT）で保存するので、行き来するときに変換します（Step5 で試した `toString` と `parse`）。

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
| `No suitable driver found for jdbc:sqlite:...` | ドライバが見つかっていない。`pom.xml` の `sqlite-jdbc` の書きまちがいを確認して、`Ctrl + Shift + P` →「Java: Reload Projects」。▷ が「Run Code」になっていないかも確認 |
| `pom.xml` を書いたのにドライバが用意されない | VS Code で `todoapp` フォルダそのものを開いているか確認（`pom.xml` がいちばん上に見える状態） |
| `todo.db` が見あたらない / 登録したタスクが表示されない | `todoapp` 以外のフォルダを開いて実行すると、別の場所に `todo.db` ができる。`todoapp` フォルダを開き直して実行する |
| `no such table: tasks` | テーブルがまだ無い。Step1 を先に実行する（Main は自動でつくる） |
| `ClassNotFoundException: todoapp.steps.Step1` | ファイルの場所（`src/main/java/todoapp/steps/`）と `package todoapp.steps;` が合っているか確認 |
| 同じタスクがたくさんある | Step2 を何回も実行したため。`todo.db` を削除してやり直す |
| `WARNING: A restricted method ...` と出る | 動作には問題ありません |
