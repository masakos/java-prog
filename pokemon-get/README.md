# ポケモン図鑑をつくろう！ 〜 Web API・JSON・Maven 〜

## 今日のゴール

ポケモンの名前を入力すると、インターネットからデータを取ってきて表示する
**コマンドライン（CLI）アプリ** をつくります。

```
=== ポケモン図鑑 ===
ポケモンの名前(英語) か 番号を入力してください（q で終了）> pikachu
-------------------------
図鑑番号: 25
名前    : pikachu
高さ    : 0.4 m
重さ    : 6.0 kg
タイプ  : electric
-------------------------
ポケモンの名前(英語) か 番号を入力してください（q で終了）> q
おわり
```

このアプリをつくりながら、次の3つを学びます。

| | 学ぶこと | ひとことで |
| --- | --- | --- |
| ① | **Web API** | インターネット上のサーバーから **データを利用するためのしくみ** |
| ② | **JSON** | Web API が返してくる **データの形式** |
| ③ | **Maven** | 便利な部品（ライブラリ）を **自動でダウンロード** してくれる道具 |

### 全体の流れ

```mermaid
sequenceDiagram
    actor U as ユーザー
    participant M as Javaプログラム<br>(Main.java)
    participant J as Jackson<br>(Mavenで用意)
    participant API as PokeAPI<br>(サーバー)

    U->>M: ① 「pikachu」と入力
    M->>API: ② リクエスト<br>GET /api/v2/pokemon/pikachu
    API-->>M: ③ レスポンス<br>ステータスコード 200 + JSON
    M->>J: ④ JSON の文字列を渡す
    J-->>M: ⑤ 名前・高さ・重さ・タイプ を取り出す
    M-->>U: ⑥ 画面に表示する
```

| 番号 | やること | 学ぶ Step |
| --- | --- | --- |
| ① | `Scanner` でポケモンの名前を入力する | Step 4 |
| ②③ | `HttpClient` で Web API にアクセスし、JSON を受け取る | Step 2 |
| ④⑤ | Maven で用意した Jackson で、JSON から値を取り出す | Step 1・3 |
| ⑥ | `Pokemon` クラスの `show` で表示する | Step 4 |

> **💡 図が表示されないときは**
> この図は **Mermaid（マーメイド）** という書き方でかいています。GitHub ではそのまま図になります。
> VS Code のプレビューで見るときは、拡張機能 **「Markdown Preview Mermaid Support」** を入れてください。

### 今日の進め方

| Step | やること | つくるファイル |
| --- | --- | --- |
| 0 | ブラウザで Web API を見てみる | なし |
| 1 | Maven プロジェクト `pokemon-get` をつくる | `pom.xml` |
| 2 | Java から Web API にアクセスする | `Step1.java` |
| 3 | JSON からデータを取り出す | `Step2.java` |
| 4 | CLI アプリを完成させる | `Pokemon.java` `Main.java` |

### 関連資料

| 資料 | 内容 |
| --- | --- |
| [Maven のインストール手順](maven-install.md) | `mvn` コマンドが使えない人はこちら |
| [実行のしかた](how-to-run.md) | `mvn` コマンドと VS Code の Run ボタン、2つの実行方法 |

---

## Step 0：Web API とは？

### ふつうのWebページと Web API のちがい

ブラウザでいつも見ている Webページ は、**人間が見るため** のものです。
色やレイアウト、画像などが入っています（HTMLといいます）。

**Web API** は、**プログラムが使うため** のものです。
見た目の情報はなく、**データだけ** が返ってきます。

| | ふつうのWebページ | Web API |
| --- | --- | --- |
| だれが使う？ | 人間 | プログラム |
| 返ってくるもの | HTML（見た目つき） | JSON（データだけ） |
| 例 | ポケモン公式サイト | PokeAPI |

### やってみよう：ブラウザで PokeAPI にアクセス

今日使うのは **PokeAPI**（https://pokeapi.co/ ）という、無料で使えるポケモンの Web API です。
ブラウザで次のURLを開いてみましょう。

```
https://pokeapi.co/api/v2/pokemon/pikachu
```

文字がずらーっと表示されたら成功です。これが **JSON** です。

### URL のしくみ

```
https://pokeapi.co/api/v2/pokemon/pikachu
└──────┬──────┘└──┬──┘└──┬──┘└──┬──┘
   サーバー     API   種類    どのポケモン？
              (v2版)        （名前 または 番号）
```

最後の部分を変えると、別のポケモンのデータがもらえます。

| URL | もらえるデータ |
| --- | --- |
| `https://pokeapi.co/api/v2/pokemon/pikachu` | ピカチュウ |
| `https://pokeapi.co/api/v2/pokemon/25` | ピカチュウ（番号でもOK） |
| `https://pokeapi.co/api/v2/pokemon/charizard` | リザードン |
| `https://pokeapi.co/api/v2/pokemon/aaaa` | `Not Found`（そんなポケモンはいない） |

> **✏️ やってみよう**
> ポケモンの番号でアクセスしてみましょう（1〜1025くらいまであります）。

### ステータスコード

サーバーは、データといっしょに **「うまくいったかどうか」を表す番号** を返してくれます。
これを **ステータスコード** といいます。

| ステータスコード | 意味 |
| --- | --- |
| **200** | OK！成功 |
| **404** | Not Found（見つからない） |
| 500 | サーバーの中でエラーが起きた |

存在しないポケモン（`aaaa`）にアクセスすると、404 が返ってきます。

### JSON の読み方

ピカチュウのJSONはとても長いので、今日使うところだけを見やすく並べるとこうなります。

```json
{
  "id": 25,
  "name": "pikachu",
  "height": 4,
  "weight": 60,
  "types": [
    {
      "slot": 1,
      "type": {
        "name": "electric",
        "url": "https://pokeapi.co/api/v2/type/13/"
      }
    }
  ]
}
```

JSON のルールは、たった3つです。

| 書き方 | 意味 | 例 |
| --- | --- | --- |
| `"キー": 値` | 名前（キー）と値のペア | `"name": "pikachu"` |
| `{ }` | **オブジェクト**：ペアのまとまり | `{ "id": 25, "name": "pikachu" }` |
| `[ ]` | **配列**：値をならべたもの | `[ "electric", "water" ]` |

- 文字列は `"` で囲む（`"pikachu"`）
- 数値はそのまま書く（`25`）
- `{ }` や `[ ]` の中に、さらに `{ }` や `[ ]` を入れることができる（入れ子）

> **💡 Java で例えると…**
> - `{ }`（オブジェクト）は **クラスのインスタンス** のようなもの（`name` や `id` というフィールドを持つ）
> - `[ ]`（配列）は **ArrayList** のようなもの

> **⚠️ 単位に注意**
> PokeAPI の `height` は **0.1m 単位**、`weight` は **0.1kg 単位** です。
> ピカチュウは `height: 4` → **0.4m**、`weight: 60` → **6.0kg** です。

> **✏️ やってみよう**
> リザードン（charizard）のJSONを開いて、`types` の中にタイプがいくつ入っているか確認しましょう。

---

## Step 1：Maven プロジェクトをつくる

### Maven ってなに？

JSON を Java で読むのは、自分でゼロから書くととても大変です。
そこで、ほかの人がつくってくれた便利な部品 **ライブラリ** を使います。
今日は **Jackson（ジャクソン）** という、JSON を読むためのライブラリを使います。

でも、ライブラリを使うには…

1. インターネットで探して
2. jar ファイルをダウンロードして
3. `javac -cp ...` のように、コンパイルのたびに場所を指定して…

と、とても面倒です（chapter18 で sqlite の jar を使ったときを思い出してください）。

**Maven（メイヴン）** を使うと、**「このライブラリを使います」と書くだけ** で、
ダウンロードからコンパイル・実行までを自動でやってくれます。

```
 pom.xml に「Jackson を使う」と書く
        │
        ▼  mvn compile
 Maven が インターネット（Maven Central）から Jackson を自動ダウンロード
        │
        ▼
 コンパイル → 実行
```

### Maven が入っているか確認

ターミナルで次のコマンドを実行します。

```
mvn -v
```

`Apache Maven 3.x.x` のように表示されればOKです。

> **📄 まだ入っていない人は**
> [Maven のインストール手順](maven-install.md) を見てインストールしましょう。

### プロジェクトのフォルダをつくる

Maven は **フォルダの形が決まっています**。この形のとおりにフォルダをつくります。

```
pokemon-get/                  ← プロジェクトのフォルダ（ここがルート）
├── pom.xml                   ← Maven の設定ファイル（買い物リスト）
└── src/
    └── main/
        └── java/             ← Java のソースコードはこの中に置く
            └── pokemon/      ← パッケージ名のフォルダ
                ├── Step1.java
                ├── Step2.java
                ├── Pokemon.java
                └── Main.java
```

1. 作業用のフォルダに `pokemon-get` フォルダをつくる
2. **VS Code で「フォルダーを開く」から `pokemon-get` を開く**（ここが大事！）
3. `pokemon-get` の中に `src` → `main` → `java` → `pokemon` とフォルダをつくる

> **⚠️ 注意**
> VS Code では、必ず **`pokemon-get` フォルダそのもの** を開いてください。
> ひとつ上のフォルダを開くと、Maven プロジェクトとして認識されず、赤い波線（エラー）が出ることがあります。

### pom.xml を書く

`pokemon-get` の直下に `pom.xml` をつくり、次の内容を書きます。

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <!-- ① このプロジェクトの名前 -->
    <groupId>com.example</groupId>
    <artifactId>pokemon-get</artifactId>
    <version>1.0</version>

    <!-- ② 設定（Javaのバージョンと文字コード） -->
    <properties>
        <maven.compiler.release>25</maven.compiler.release>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
        <!-- mvn exec:java で実行するクラス（-Dexec.mainClass=... で変更できる） -->
        <exec.mainClass>pokemon.Main</exec.mainClass>
    </properties>

    <!-- ③ 使いたいライブラリ（JSONを読むための Jackson） -->
    <dependencies>
        <dependency>
            <groupId>com.fasterxml.jackson.core</groupId>
            <artifactId>jackson-databind</artifactId>
            <version>2.23.0</version>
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

長く見えますが、大事なのは4か所だけです。

| 場所 | 意味 |
| --- | --- |
| ① `groupId` `artifactId` `version` | プロジェクトの名前。`artifactId` はフォルダ名と同じにしておくとわかりやすい |
| ② `properties` | Java 25 を使う、文字コードは UTF-8、実行するクラスは `pokemon.Main` |
| ③ `dependencies` | **使いたいライブラリのリスト（買い物リスト）**。ここに Jackson を書いた |
| ④ `plugins` | `mvn exec:java` というコマンドで実行できるようにする設定 |

> **💡 ライブラリの書き方はどこで調べるの？**
> Maven のライブラリは **Maven Central**（https://central.sonatype.com/ ）で探せます。
> 検索するとページに `<dependency>...</dependency>` が書いてあるので、それをコピーして貼るだけです。

### よく使う Maven のコマンド

コマンドは、**`pom.xml` があるフォルダ（`pokemon-get`）** で実行します。

| コマンド | やること |
| --- | --- |
| `mvn compile` | コンパイルする（初回はライブラリのダウンロードもする） |
| `mvn exec:java` | 実行する（`pom.xml` の `exec.mainClass` に書いたクラス） |
| `mvn compile exec:java` | コンパイルしてから実行する（**いつもこれでOK**） |
| `mvn compile exec:java -Dexec.mainClass=pokemon.Step1` | 実行するクラスを指定する |
| `mvn clean` | コンパイルでできた `target` フォルダを消す |

- コンパイルしてできた `.class` ファイルは、`target` フォルダに入ります。
- 初回は **ダウンロードに少し時間がかかります**。`BUILD SUCCESS` と出れば成功です。
- ダウンロードしたライブラリは、自分のPCの `ユーザーフォルダ/.m2` に保存されるので、2回目からは速くなります。
- 余計なメッセージを減らしたいときは `-q` をつけます（例：`mvn -q compile exec:java`）。

> **💡 `mvn` コマンドで実行しないといけないの？**
> いいえ。VS Code の Java 拡張機能も `pom.xml` を読んでくれるので、
> `main` メソッドの上の **`Run`** をクリックするだけでも実行できます。
> くわしくは [実行のしかた](how-to-run.md) を見てください。

---

## Step 2：Java から Web API にアクセスする（Step1.java）

まずは、ブラウザでやったことを Java でやってみます。
Java には、Web API にアクセスするための **`HttpClient`** というクラスが最初から入っています（ライブラリ不要）。

`src/main/java/pokemon/Step1.java`

```java
package pokemon;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

// Step1: Web API にアクセスして、返ってきた JSON をそのまま表示する
public class Step1 {
    public static void main(String[] args) throws Exception {
        // ① アクセスしたいURL（ピカチュウのデータ）
        String url = "https://pokeapi.co/api/v2/pokemon/pikachu";

        // ② リクエスト（お願い）をつくる
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .build();

        // ③ 送って、レスポンス（返事）を文字列で受け取る
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        // ④ 結果を表示する
        System.out.println("ステータスコード: " + response.statusCode());
        String json = response.body();
        System.out.println(json.substring(0, 300)); // 長いので最初の300文字だけ表示
    }
}
```

### 実行

VS Code で `Step1.java` を開いて、`main` の上の **`Run`** をクリック。
またはターミナルで次のコマンドを実行します。

```
mvn compile exec:java -Dexec.mainClass=pokemon.Step1
```

### 実行結果

```
ステータスコード: 200
{"id":25,"name":"pikachu","base_experience":112,"height":4,"is_default":true, ...
```

### ポイント

| 登場人物 | 役割 | レストランで例えると |
| --- | --- | --- |
| `HttpClient` | リクエストを送る係 | 店員さん |
| `HttpRequest` | リクエストの中身（どのURLか） | 注文票 |
| `HttpResponse` | 返ってきたレスポンス | 出てきた料理 |
| `response.statusCode()` | ステータスコード（200 や 404） | 「お待たせしました」or「品切れです」 |
| `response.body()` | 本体のデータ（JSON の文字列） | 料理そのもの |

- `throws Exception` は chapter18 と同じく、「ネットにつながらないとき などはエラーで止めていいよ」という意味です。
- ここではまだ JSON は **ただの長い文字列（String）** です。
  この文字列から `"name"` の値だけを取り出すのは、`String` のメソッドだけではとても大変です。
  → 次の Step で、**Jackson** を使って取り出します。

> **✏️ やってみよう**
> URL を `https://pokeapi.co/api/v2/pokemon/aaaa` に変えて実行し、ステータスコードがいくつになるか確認しましょう。

---

## Step 3：JSON からデータを取り出す（Step2.java）

Maven でダウンロードした **Jackson** を使って、JSON から値を取り出します。

`src/main/java/pokemon/Step2.java`

```java
package pokemon;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

// Step2: JSON の中から、ほしいデータだけを取り出す
public class Step2 {
    public static void main(String[] args) throws Exception {
        // ---- ここまでは Step1 と同じ ----
        String url = "https://pokeapi.co/api/v2/pokemon/pikachu";
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        String json = response.body();

        // ① JSON の文字列を、Java で扱える形（JsonNode）に変換する
        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(json);

        // ② キーを指定して値を取り出す
        int id = root.get("id").asInt();             // 数値として取り出す
        String name = root.get("name").asText();     // 文字列として取り出す
        int height = root.get("height").asInt();     // 単位は 0.1m
        int weight = root.get("weight").asInt();     // 単位は 0.1kg

        System.out.println("図鑑番号: " + id);
        System.out.println("名前    : " + name);
        System.out.println("高さ    : " + (height / 10.0) + " m");
        System.out.println("重さ    : " + (weight / 10.0) + " kg");

        // ③ 配列（[ ]）は for 文で1つずつ取り出す
        //    "types": [ { "type": { "name": "electric" } } ]
        JsonNode types = root.get("types");
        for (JsonNode t : types) {
            String typeName = t.get("type").get("name").asText();
            System.out.println("タイプ  : " + typeName);
        }
    }
}
```

### 実行

VS Code で `Step2.java` を開いて、`main` の上の **`Run`** をクリック。
またはターミナルで次のコマンドを実行します。

```
mvn compile exec:java -Dexec.mainClass=pokemon.Step2
```

### 実行結果

```
図鑑番号: 25
名前    : pikachu
高さ    : 0.4 m
重さ    : 6.0 kg
タイプ  : electric
```

### ポイント：Jackson の使い方

| 書き方 | 意味 |
| --- | --- |
| `import com.fasterxml.jackson...` | Jackson を使う宣言。**Maven がダウンロードしてくれたので使える！** |
| `new ObjectMapper()` | JSON を変換してくれる道具をつくる |
| `mapper.readTree(json)` | JSON の文字列を `JsonNode`（JSONの木）に変換する |
| `node.get("キー")` | キーを指定して、中身を取り出す |
| `.asText()` | 文字列（`String`）として取り出す |
| `.asInt()` | 整数（`int`）として取り出す |
| `for (JsonNode t : 配列)` | 配列 `[ ]` の中身を1つずつ取り出す（拡張for文） |

### 入れ子になった値の取り出し方

タイプの名前は、JSON の中で **3段階** の入れ子になっています。

```
root
 └─ "types" : [ ]               ← root.get("types")         … 配列
      └─ { }                    ← for 文で1つずつ取り出す t
           └─ "type" : { }      ← t.get("type")             … オブジェクト
                └─ "name"       ← t.get("type").get("name") … "electric"
```

**`get` を外側から順番につなげていく** と、奥のほうの値も取り出せます。

> **💡 import で赤い波線が出たら**
> VS Code が `pom.xml` の変更にまだ気づいていないだけのことが多いです。
> ターミナルで `mvn compile` を実行するか、`pom.xml` を保存し直してみましょう。

> **✏️ やってみよう**
> 1. URL を `charizard` に変えて、タイプが2つ表示されることを確認しましょう。
> 2. JSON の中にある `base_experience`（もらえる経験値）も表示してみましょう。

---

## Step 4：CLI アプリを完成させる（Pokemon.java / Main.java）

最後に、これまでの Step を組み合わせて、アプリを完成させます。

1. ポケモン1匹分のデータをまとめる **`Pokemon` クラス** をつくる
2. Web API からデータを取ってきて `Pokemon` にする **`getPokemon` メソッド** をつくる
3. `Scanner` で入力を受け取り、`q` が入力されるまで **くり返す**

### Pokemon.java

`src/main/java/pokemon/Pokemon.java`

```java
package pokemon;

import java.util.ArrayList;

// ポケモン1匹分のデータを入れておくクラス
public class Pokemon {
    private int id;
    private String name;
    private double height; // m
    private double weight; // kg
    private ArrayList<String> types;

    public Pokemon(int id, String name, double height, double weight, ArrayList<String> types) {
        this.id = id;
        this.name = name;
        this.height = height;
        this.weight = weight;
        this.types = types;
    }

    public void show() {
        System.out.println("-------------------------");
        System.out.println("図鑑番号: " + id);
        System.out.println("名前    : " + name);
        System.out.println("高さ    : " + height + " m");
        System.out.println("重さ    : " + weight + " kg");
        System.out.println("タイプ  : " + String.join(" / ", types));
        System.out.println("-------------------------");
    }
}
```

- `String.join(" / ", types)` は、ArrayList の中身を ` / ` でつないで1つの文字列にします。
  （例：`["fire", "flying"]` → `"fire / flying"`）

### Main.java

`src/main/java/pokemon/Main.java`

```java
package pokemon;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.Scanner;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

// Step3（完成版）: 名前か番号を入力すると、ポケモンのデータを表示する CLI アプリ
public class Main {
    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== ポケモン図鑑 ===");

        while (true) {
            System.out.print("ポケモンの名前(英語) か 番号を入力してください（q で終了）> ");
            String input = scanner.nextLine().trim().toLowerCase();

            if (input.equals("q")) {
                break;
            }
            if (input.isEmpty()) {
                continue;
            }

            Pokemon pokemon = getPokemon(input);
            if (pokemon == null) {
                System.out.println("「" + input + "」は見つかりませんでした。");
            } else {
                pokemon.show();
            }
        }

        System.out.println("おわり");
        scanner.close();
    }

    // Web API からポケモンのデータを取ってきて、Pokemon クラスにして返す
    // 見つからなかったときは null を返す
    public static Pokemon getPokemon(String nameOrId) throws Exception {
        // ① Web API にアクセスする（Step1）
        String url = "https://pokeapi.co/api/v2/pokemon/" + nameOrId;
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        // 200 以外（404 = 見つからない など）のときは null
        if (response.statusCode() != 200) {
            return null;
        }

        // ② JSON から値を取り出す（Step2）
        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(response.body());

        int id = root.get("id").asInt();
        String name = root.get("name").asText();
        double height = root.get("height").asInt() / 10.0;
        double weight = root.get("weight").asInt() / 10.0;

        ArrayList<String> types = new ArrayList<>();
        for (JsonNode t : root.get("types")) {
            types.add(t.get("type").get("name").asText());
        }

        // ③ Pokemon クラスにまとめて返す
        return new Pokemon(id, name, height, weight, types);
    }
}
```

### 実行

VS Code で `Main.java` を開いて、`main` の上の **`Run`** をクリック。
ターミナルで実行する場合は、`pom.xml` で `exec.mainClass` を `pokemon.Main` にしてあるので、クラスの指定はいりません。

```
mvn compile exec:java
```

### 実行結果

```
=== ポケモン図鑑 ===
ポケモンの名前(英語) か 番号を入力してください（q で終了）> pikachu
-------------------------
図鑑番号: 25
名前    : pikachu
高さ    : 0.4 m
重さ    : 6.0 kg
タイプ  : electric
-------------------------
ポケモンの名前(英語) か 番号を入力してください（q で終了）> 6
-------------------------
図鑑番号: 6
名前    : charizard
高さ    : 1.7 m
重さ    : 90.5 kg
タイプ  : fire / flying
-------------------------
ポケモンの名前(英語) か 番号を入力してください（q で終了）> aaaa
「aaaa」は見つかりませんでした。
ポケモンの名前(英語) か 番号を入力してください（q で終了）> q
おわり
```

### ポイント

| コード | 意味 |
| --- | --- |
| `while (true) { ... break; }` | `q` が入力されるまでずっとくり返す |
| `.trim().toLowerCase()` | 前後の空白を消して、小文字にする（`Pikachu` → `pikachu`）。PokeAPI の名前は小文字だけなので |
| `"https://pokeapi.co/api/v2/pokemon/" + nameOrId` | 入力された文字をURLの最後につなげる |
| `if (response.statusCode() != 200)` | 見つからなかった（404）ときは、JSON を読まずに `null` を返す |
| `return new Pokemon(...)` | 取り出したデータを `Pokemon` クラスにまとめて返す |

### シーケンス図で見る Main.java の動き

```mermaid
sequenceDiagram
    actor U as ユーザー
    participant M as main メソッド
    participant G as getPokemon メソッド
    participant API as PokeAPI
    participant P as Pokemon クラス

    loop q が入力されるまでくり返す（while）
        U->>M: 名前 か 番号を入力
        M->>G: getPokemon(input)
        G->>API: リクエスト（HttpClient）
        API-->>G: レスポンス（ステータスコード + JSON）
        alt ステータスコードが 200（見つかった）
            G->>G: Jackson で JSON から値を取り出す
            G->>P: new Pokemon(id, name, ...)
            G-->>M: Pokemon を返す
            M->>P: show()
            P-->>U: データを表示
        else 200 以外（404 など）
            G-->>M: null を返す
            M-->>U: 「見つかりませんでした」と表示
        end
    end
    U->>M: q を入力
    M-->>U: 「おわり」と表示
```

- `loop` … くり返し（`while`）
- `alt` / `else` … 条件分岐（`if` / `else`）
- 実線の矢印 `→` は「呼び出す・送る」、点線の矢印 `⇢` は「返す」

> **💡 なぜ `Pokemon` クラスにまとめるの？**
> `getPokemon` メソッドは、**データを取ってくる係**。`Pokemon` クラスの `show` メソッドは、**表示する係**。
> 役割を分けておくと、「表示の仕方だけ変えたい」「別のAPIからデータを取りたい」ときに、片方だけ直せばよくなります。

---

## まとめ

```
 ① Web API … URL にアクセスすると、データ（JSON）が返ってくる
             Java では HttpClient を使う。成功なら ステータスコード 200

 ② JSON    … { } はオブジェクト、[ ] は配列、"キー": 値 のペア
             Java では Jackson を使って get("キー").asText() / asInt() で取り出す

 ③ Maven   … pom.xml にライブラリを書くと、自動でダウンロードしてくれる
             mvn compile exec:java でコンパイル＆実行
```

### Web API を使うときのマナー

- PokeAPI は無料ですが、たくさんの人が使っています。
  **短い時間に何百回もアクセスするようなプログラムはつくらない** ようにしましょう。
- 世の中には、天気・郵便番号・翻訳など、いろいろな Web API があります。
  使う前に、その API の **利用規約** を確認しましょう。
  中には、登録して **APIキー**（合言葉のようなもの）をもらわないと使えないものもあります。

---

## 練習問題

### 問題1：表示する項目を増やそう

`Pokemon` クラスに **`baseExperience`（もらえる経験値）** を追加して、表示されるようにしましょう。
JSON のキーは `base_experience` です。

### 問題2：とくせい（特性）を表示しよう

JSON の `abilities` には、とくせいが配列で入っています。

```json
"abilities": [
  { "ability": { "name": "static" }, "is_hidden": false, "slot": 1 },
  { "ability": { "name": "lightning-rod" }, "is_hidden": true, "slot": 3 }
]
```

`types` と同じようにして、とくせいを `static / lightning-rod` のように表示しましょう。

### 問題3（発展）：日本語の名前を表示しよう

日本語の名前は、別の Web API に入っています。

```
https://pokeapi.co/api/v2/pokemon-species/25
```

```json
{
  "names": [
    { "language": { "name": "ja-hrkt" }, "name": "ピカチュウ" },
    { "language": { "name": "ja-roma" }, "name": "Pikachu" },
    { "language": { "name": "ja" },      "name": "ピカチュウ" },
    { "language": { "name": "en" },      "name": "Pikachu" },
    ...
  ]
}
```

`names` 配列の中から、`language` の `name` が `"ja"` のものを探して、その `name` を表示しましょう。

<details>
<summary>ヒント（クリックで開く）</summary>

1. `getPokemon` で `id` を取り出したあとに、`https://pokeapi.co/api/v2/pokemon-species/` + `id` にもう一度アクセスする
2. `for (JsonNode n : root2.get("names"))` で1つずつ見ていく
3. `n.get("language").get("name").asText().equals("ja")` なら、`n.get("name").asText()` が日本語名

</details>

<details>
<summary>解答例（クリックで開く）</summary>

`Main.java` に次のメソッドを追加します。

```java
    // 図鑑番号から、日本語の名前を取ってくる
    public static String getJapaneseName(int id) throws Exception {
        String url = "https://pokeapi.co/api/v2/pokemon-species/" + id;
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(response.body());

        for (JsonNode n : root.get("names")) {
            String language = n.get("language").get("name").asText();
            if (language.equals("ja")) {
                return n.get("name").asText();
            }
        }
        return "(日本語名なし)";
    }
```

`getPokemon` の中で、`name` を取り出したあとに呼び出します。

```java
        String name = root.get("name").asText();
        String japaneseName = getJapaneseName(id);   // ← 追加
```

あとは `Pokemon` クラスに `japaneseName` フィールドを追加して、`show` メソッドで表示します。

</details>

---

## こまったときは

| 症状 | 原因と対処 |
| --- | --- |
| `mvn` が認識されない | Maven がインストールされていない、または PATH が通っていない → [インストール手順](maven-install.md)。VS Code の Run ボタンなら Maven なしでも実行できる |
| `パッケージcom.fasterxml.jackson.databindは存在しません` | `javac` や Code Runner で実行している。Run ボタンか `mvn` で実行する → [実行のしかた](how-to-run.md) |
| `BUILD FAILURE` と出る | `[ERROR]` の行を読む。`pom.xml` の書きまちがい（タグの閉じ忘れなど）が多い |
| `import com.fasterxml...` に赤い波線 | `mvn compile` を実行する。VS Code で `pokemon-get` フォルダを開いているか確認 |
| `there is no POM in this directory` | `pom.xml` がないフォルダでコマンドを実行している。`cd pokemon-get` する |
| `ClassNotFoundException: pokemon.Step1` | ファイルの場所（`src/main/java/pokemon/`）と `package pokemon;` が合っているか確認 |
| `ConnectException` などのエラー | インターネットにつながっているか確認 |
| 日本語が文字化けする | ターミナルで `chcp 65001` を実行してからもう一度実行してみる |
| 入力しても「見つかりませんでした」 | 英語の名前のつづりを確認（例：リザードン = `charizard`）。番号で試してみる |
