# Maven でライブラリを使う（JSON 編）

## ゴール

JSON ファイルを読むために、**Jackson（ジャクソン）** というライブラリを使います。
Jackson は Java に最初から入っていないので、どこかから持ってくる必要があります。

これまで SQLite のドライバは **jar ファイルを `lib` フォルダに直接置いて** 使いました（[db/README.md](../db/README.md)）。
今回は **Maven（メイブン）** という道具を使って、ライブラリを自動で用意する方法を学びます。

---

## Maven とは

Maven は、Java のプログラムを作るときの **お手伝いツール** です。主に次の 2 つをやってくれます。

| やってくれること | 説明 |
| --- | --- |
| ① ライブラリの用意（依存関係の管理） | 「このライブラリを使います」と書いておくと、インターネットから自動でダウンロードしてくれる |
| ② ビルド（コンパイル・実行・jar の作成） | `javac` や `-cp` を自分で打たなくても、決まったコマンドでコンパイル・実行できる |

ライブラリの置き場所は **Maven Central（メイブン セントラル）** というインターネット上の大きな倉庫です。
世界中の Java ライブラリがここに集められています。

Maven への指示は、**`pom.xml`（ポム）** という 1 つのファイルに書きます。

```
pom.xml に「Jackson を使います」と書く
        ↓
Maven が Maven Central から Jackson をダウンロード
        ↓
自動で -cp（クラスパス）に入れてコンパイル・実行してくれる
```

> 「依存関係（いぞんかんけい）」とは、「このプログラムは Jackson がないと動かない」＝「Jackson に **依存** している」という意味です。
> 英語では **dependency（ディペンデンシー）** といいます。

---

## jar ファイルを直接置く方法との違い

|  | jar を直接置く（SQLite のとき） | Maven を使う |
| --- | --- | --- |
| ライブラリの入手 | 自分でサイトを探してダウンロード | `pom.xml` に書けば自動でダウンロード |
| ライブラリが使う別のライブラリ | **自分で全部探して置く必要がある** | **自動でいっしょに持ってきてくれる** |
| バージョンアップ | 新しい jar を探して入れ替え | `pom.xml` の数字を書き換えるだけ |
| コンパイル・実行 | `-cp ".;chapter18/lib/xxx.jar"` を毎回自分で書く | `mvn compile exec:java` だけ |
| VS Code の設定 | `.vscode/settings.json` に jar の場所を書く | `pom.xml` があれば自動で認識 |
| Git で共有 | jar（大きいファイル）をリポジトリに入れることになる | `pom.xml`（テキスト）だけ共有すればよい |
| 準備 | 何もいらない | Maven のインストールが必要 |
| フォルダ構成 | 自由 | **決まった形**（`src/main/java` など）に合わせる |

### いちばん大きな違い：「ライブラリが使うライブラリ」

Jackson は、実は **3 つの jar** でできています。

```
jackson-databind      ← 私たちが使うもの
├─ jackson-core       ← jackson-databind が使っている
└─ jackson-annotations← jackson-databind が使っている
```

jar を直接置く方法だと、この 3 つを **自分で調べて、バージョンをそろえて** ダウンロードしなければなりません。
1 つでも足りないと、実行したときに `NoClassDefFoundError` というエラーになります。

Maven なら `pom.xml` に **`jackson-databind` を 1 つ書くだけ** で、残りの 2 つも自動で持ってきてくれます。

### どちらを使えばいい？

- ライブラリが 1 つだけで、ほかに何も必要ない（SQLite ドライバなど）→ jar を直接置いても OK
- ライブラリが別のライブラリを必要とする（Jackson など）／チームで共有する → **Maven がおすすめ**

実際の仕事の Java 開発では、ほとんどの場合 Maven（または Gradle という似た道具）を使います。

---

## 導入方法

### ① Maven をインストールする

1. JDK が入っていることを確認します。

   ```
   java -version
   ```

2. [Maven のダウンロードページ](https://maven.apache.org/download.cgi) から
   **Binary zip archive**（`apache-maven-3.x.x-bin.zip`）をダウンロードします。
3. zip を展開して、わかりやすい場所に置きます（例：`C:\tools\apache-maven-3.9.16`）。
4. 環境変数を設定します。
   - Windows の検索で「**環境変数**」と入力 →「システム環境変数の編集」→「環境変数」
   - ユーザー環境変数の **`Path`** を選んで「編集」→「新規」で次を追加します。

     ```
     C:\tools\apache-maven-3.9.16\bin
     ```

   - `JAVA_HOME` がない場合は、「新規」で追加します（値は JDK のフォルダ。例：`C:\Program Files\Java\jdk-25.0.3`）。
5. **ターミナル（VS Code も）を開き直して**、次のコマンドで確認します。

   ```
   mvn -v
   ```

   `Apache Maven 3.x.x` と表示されれば OK です。

> Mac の場合は、Homebrew で `brew install maven` とするのがかんたんです。

### ② Maven 用のフォルダを作る

Maven は **フォルダの形が決まっています**。`chapter18` の中に `json-maven` フォルダを作り、次の形にします。

```
chapter18
└─ json-maven
    ├─ pom.xml                         … Maven への指示書
    ├─ data
    │   └─ students.json               … 読み込むデータ
    └─ src
        └─ main
            └─ java                    … ここが「ソースのいちばん上」
                └─ chapter18
                    └─ json
                        └─ JsonSample.java
```

- Java のソースは必ず **`src/main/java`** の中に置きます。
- `src/main/java` から下のフォルダ名が **パッケージ名** になります（ここでは `chapter18.json`）。
- `students.json` は `chapter18/data/students.json` をコピーして `json-maven/data/` に置きます。

### ③ `pom.xml` を書く

`json-maven/pom.xml` を作って、次の内容を書きます。

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <!-- このプロジェクトの名前（だれが・何を・どのバージョン） -->
    <groupId>chapter18</groupId>
    <artifactId>json-maven</artifactId>
    <version>1.0</version>

    <properties>
        <!-- 使う Java のバージョン -->
        <maven.compiler.release>25</maven.compiler.release>
        <!-- ソースファイルの文字コード（日本語の文字化け防止） -->
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    </properties>

    <!-- 使うライブラリ（依存関係） -->
    <dependencies>
        <dependency>
            <groupId>com.fasterxml.jackson.core</groupId>
            <artifactId>jackson-databind</artifactId>
            <version>2.23.0</version>
        </dependency>
    </dependencies>

    <!-- mvn exec:java で実行するための設定 -->
    <build>
        <plugins>
            <plugin>
                <groupId>org.codehaus.mojo</groupId>
                <artifactId>exec-maven-plugin</artifactId>
                <version>3.7.0</version>
                <configuration>
                    <mainClass>chapter18.json.JsonSample</mainClass>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

ポイントは `<dependency>` の部分です。ライブラリは **3 つの情報** で指定します。

| 項目 | 意味 | 今回の値 |
| --- | --- | --- |
| `groupId` | 作った組織・グループ | `com.fasterxml.jackson.core` |
| `artifactId` | ライブラリの名前 | `jackson-databind` |
| `version` | バージョン | `2.23.0` |

> この 3 つは [Maven Central の検索ページ](https://central.sonatype.com/) でライブラリ名を検索すると、
> コピーできる形で表示されます。ほかのライブラリを使いたくなったら、同じように探して `<dependencies>` の中に追加します。

> `<maven.compiler.release>` の `25` は、自分の `java -version` に合わせて変えてください（例：21）。

### ④ プログラムを書く

`src/main/java/chapter18/json/JsonSample.java`

```java
package chapter18.json;

import java.io.File;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class JsonSample {
    public static void main(String[] args) throws Exception {
        ObjectMapper mapper = new ObjectMapper();

        // json-maven フォルダから見た場所
        JsonNode root = mapper.readTree(new File("data/students.json"));

        JsonNode students = root.get("students");

        for (JsonNode student : students) {
            int id = student.get("id").asInt();
            String name = student.get("name").asText();
            int age = student.get("age").asInt();

            System.out.println(id + " : " + name + " : " + age);
        }
    }
}
```

`import com.fasterxml.jackson...` の部分が、Maven が持ってきてくれた Jackson を使っているところです。

> 今ある `chapter18/file/JsonSample.java` は、ファイルの場所が `"dbms/java/data_struct/students.json"` になっていて
> このリポジトリでは見つかりません。また `package` 文もありません。移すときは上のように書き直してください。

### ⑤ 実行する

ターミナルで **`json-maven` フォルダに移動して** 実行します（`pom.xml` がある場所で `mvn` を打つのがルールです）。

```
cd chapter18/json-maven
mvn compile exec:java
```

- `compile` … コンパイルする（1 回目は Jackson のダウンロードが始まるので少し時間がかかります）
- `exec:java` … `pom.xml` の `<mainClass>` に書いたクラスを実行する

次のように表示されれば成功です。

```
1 : 田中 : 20
2 : 佐藤 : 19
```

> 日本語が文字化けするときは、先に `chcp 65001` を実行してから試してください。

`-cp` を 1 回も書いていないのに Jackson が使えています。これが Maven の便利なところです。

### ⑥ VS Code で使う

**Extension Pack for Java** が入っていれば、`pom.xml` があるフォルダを自動で Maven プロジェクトとして認識します。

- エクスプローラーの下の **JAVA PROJECTS** に `json-maven` が表示され、
  **Maven Dependencies** の中に `jackson-databind` などの jar が見えれば OK です。
- `JsonSample.java` を開いて **Run ボタン** で実行できます。
- 表示されないときは、コマンドパレット（`Ctrl + Shift + P`）で
  **「Java: Clean Java Language Server Workspace」** を実行するか、VS Code を開き直してください。

---

## ダウンロードした jar はどこにある？

Maven がダウンロードしたライブラリは、プロジェクトの中ではなく、パソコンの次の場所に保存されます。

```
C:\Users\（ユーザー名）\.m2\repository
```

これを **ローカルリポジトリ** といいます。一度ダウンロードしたものはここに残るので、
2 回目からはダウンロードせずにすぐ使えます。ほかの Maven プロジェクトとも共有されます。

どのライブラリが入っているかは、次のコマンドで確認できます。

```
mvn dependency:tree
```

```
chapter18:json-maven:jar:1.0
\- com.fasterxml.jackson.core:jackson-databind:jar:2.23.0:compile
   +- com.fasterxml.jackson.core:jackson-annotations:jar:2.23:compile
   \- com.fasterxml.jackson.core:jackson-core:jar:2.23.0:compile
```

`jackson-databind` 1 つを書いただけで、3 つの jar が用意されていることがわかります。

---

## Git に入れないもの

`mvn compile` を実行すると、`json-maven/target` フォルダが作られます。
ここにはコンパイルしたクラスファイルが入っていて、いつでも作り直せるので Git には入れません。
`chapter18/.gitignore` に次の 1 行を追加しておきましょう。

```
json-maven/target/
```

---

## よく使う Maven コマンド

| コマンド | やること |
| --- | --- |
| `mvn compile` | コンパイルする |
| `mvn compile exec:java` | コンパイルして実行する |
| `mvn clean` | `target` フォルダを消す（作り直したいとき） |
| `mvn package` | jar ファイルを作る（`target` の中にできる） |
| `mvn dependency:tree` | 使っているライブラリの一覧を表示する |

---

## まとめ

- **Maven** は、ライブラリの用意とビルドを自動でやってくれる道具
- 使うライブラリは **`pom.xml`** の `<dependencies>` に `groupId` / `artifactId` / `version` で書く
- jar を直接置く方法とちがい、**ライブラリが必要とする別のライブラリも自動で用意** してくれる
- ソースは **`src/main/java`** に置くと決まっている
- 実行は `pom.xml` のあるフォルダで `mvn compile exec:java`
