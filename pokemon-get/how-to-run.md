# Maven プロジェクトの実行のしかた

## Q. Maven を使うと、`mvn` コマンドで実行しないといけないの？

**A. いいえ。VS Code の Run▷ボタンでも実行できます。授業では Run▷ボタンを使います（Maven のインストールは不要）。**

まず、Maven が何をしてくれているのかを整理しましょう。

---

## Maven の仕事は「準備」

Maven の一番大事な仕事は、**ライブラリ（Jackson）を用意して、Java に「ここにあるよ」と教えること** です。

| | 仕事 | 説明 |
| --- | --- | --- |
| ① | ライブラリを集める | `pom.xml` を読んで、Jackson をインターネットからダウンロードする |
| ② | 場所を教える | 「Jackson はここにあるよ」と `javac` や `java` に教えて、コンパイル・実行する |

### なぜ `javac` と `java` だけではダメなの？

これまでのように `javac` でコンパイルしようとすると、次のエラーになります。

```
> javac src/main/java/pokemon/Step2.java
src\main\java\pokemon\Step2.java:8: エラー: パッケージcom.fasterxml.jackson.databindは存在しません
import com.fasterxml.jackson.databind.JsonNode;
```

「`com.fasterxml.jackson.databind` というパッケージなんて知らないよ」というエラーです。
`javac` は、Jackson がどこにあるのかを知らないからです。

ここを自動でやってくれるのが Maven です。
そして **VS Code の Java 拡張機能も、`pom.xml` を読んで同じことをやってくれます**。

```
              pom.xml（Jackson を使います）
                 │
     ┌───────────┴───────────┐
     ▼                       ▼
 mvn コマンド             VS Code の Java拡張機能
 （ターミナルで実行）        （Run▷ボタンで実行）
     │                       │
     └───────────┬───────────┘
                 ▼
     Jackson を用意して、コンパイル・実行
```

---

## 実行のしかた 2つ

| | 方法 | Maven のインストール | おすすめの場面 |
| --- | --- | --- | --- |
| A | **VS Code の Run▷ボタン** | **不要** | ふだんの授業・練習 |
| B | **`mvn` コマンド**（参考） | 必要 | 自分でコマンドを打ってコンパイル・実行したいとき。VS Code 以外でも動かしたいとき |

どちらで実行しても、結果は同じです。**授業では A を使います。** B は興味のある人向けの参考です。

---

## A. VS Code の Run▷ボタンで実行する（おすすめ）

### 準備：拡張機能を確認

VS Code の拡張機能に **Extension Pack for Java** が入っていることを確認します。
（この中に、Maven を扱うための **Maven for Java** も入っています）

### ① `pokemon-get` フォルダを開く

VS Code の「ファイル」→「フォルダーを開く」で、**`pokemon-get` フォルダ** を開きます。

> **⚠️ 大事**
> `pokemon-get` の **ひとつ上のフォルダ** を開くと、`pom.xml` が見つけられず、うまく動かないことがあります。
> 必ず `pom.xml` が **一番上に見える状態** で開いてください。

### ② プロジェクトの読み込みを待つ

開くと、VS Code が `pom.xml` を読んで、Jackson を自動でダウンロードします。
右下（ステータスバー）に `Java: Importing Maven project(s)` や `Java: Building` と出ている間は待ちます。
👍 マークや `Java: Ready` になったら準備完了です。

> **💡 Maven をインストールしていなくても大丈夫なの？**
> はい。VS Code の Java 拡張機能の中に Maven のしくみが組み込まれているので、
> `mvn` をインストールしていなくても、`pom.xml` を読んでライブラリを用意してくれます。

### ③ Run▷ボタンをクリック

実行したいファイル（例：`Step1.java`）を開くと、エディタの **右上** に **▷** のボタンが表示されます。
これが **Run▷ボタン** です。クリックすると実行されます。

```
                                          ┌──────┐
  Step1.java ×                            │  ▷  ∨ │ ← ここをクリック！
                                          └──────┘
```

- 結果は、下の **ターミナル** に表示されます。
- `Main.java` のように `Scanner` で入力するプログラムも、そのターミナルに入力できます。
- `Step1` `Step2` `Main` を切り替えたいときは、**そのファイルを開いて Run▷ボタンを押すだけ** です。
- ショートカット **`Ctrl + F5`**（デバッグなしで実行）でも実行できます。

> **⚠️ ▷ にマウスを乗せて「Run Java」と出るか確認**
> Code Runner 拡張機能を入れていると、▷ が「**Run Code**」（Code Runner の実行ボタン）になっていることがあります。
> Code Runner は `pom.xml` を読まないので、`パッケージcom.fasterxml.jackson.databindは存在しません` のエラーになります。
> その場合は、▷ の横の **「∨」** をクリックして「**Run Java**」を選んでください。

### pom.xml を書きかえたとき

`pom.xml` にライブラリを追加したときなどは、VS Code にもう一度読み込ませる必要があります。

- 保存すると、右下に「**ビルド ファイルが変更されました…**」というメッセージが出るので、「**はい**」（または「常に」）をクリック
- メッセージが出ないときは、`Ctrl + Shift + P` →「**Java: Reload Projects**」を実行

---

## B. （参考）`mvn` コマンドで実行する

Maven をインストールした人は、ターミナルでも実行できます（インストールは [Maven のインストール手順](maven-install.md)）。
**`pom.xml` があるフォルダ（`pokemon-get`）** で実行します。

```
# 完成版（pom.xml の exec.mainClass に書いた pokemon.Main）を実行
mvn compile exec:java

# 実行するクラスを指定する
mvn compile exec:java -Dexec.mainClass=pokemon.Step1

# 余計なメッセージを出さない（-q）
mvn -q compile exec:java
```

| 部分 | 意味 |
| --- | --- |
| `mvn` | Maven を使う |
| `compile` | コンパイルする（初回はライブラリのダウンロードもする） |
| `exec:java` | 実行する（`exec-maven-plugin` の機能） |
| `-Dexec.mainClass=...` | どのクラスの `main` を実行するか |
| `-q` | quiet（静か）。`[INFO]` などのメッセージを省略する |

### VS Code の MAVEN パネルからも実行できる

VS Code の左側のエクスプローラーの一番下に **MAVEN** というパネルがあります。
`mvn` コマンドを、クリックで実行できます（Maven のインストールが必要です）。

```
MAVEN
└── pokemon-get
    ├── Lifecycle
    │   ├── clean      ▷  ← mvn clean
    │   ├── compile    ▷  ← mvn compile
    │   └── ...
    └── Plugins
        └── exec
            └── java   ▷  ← mvn exec:java
```

項目にマウスを乗せると出てくる ▷ をクリックすると、ターミナルでそのコマンドが実行されます。

---

## まとめ

- Maven の仕事は、**`pom.xml` を読んでライブラリを用意すること**
- 実行は **`mvn` コマンドでも、VS Code の Run▷ボタンでもOK**
  - VS Code の Java 拡張機能も `pom.xml` を読んでくれるから
- 授業では **Run▷ボタン** を使う（Maven のインストールは不要）
- 自分でコマンドを打ってコンパイル・実行したい人は、Maven をインストールして **`mvn compile exec:java`**
- どちらの方法でも、`pom.xml` は必要（これが「買い物リスト」）
