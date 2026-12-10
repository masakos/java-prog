# （参考）Maven のインストール手順（Windows）

## ゴール

PowerShell で `mvn -v` と入力して、Maven のバージョンが表示される状態にする。

> **💡 授業ではインストール不要です**
> 授業では VS Code の **Run▷ボタン** で実行します。VS Code の Java 拡張機能の中に Maven が組み込まれているので、
> Maven をインストールしなくても動きます（くわしくは [実行のしかた](how-to-run.md)）。
> この資料は、**ターミナルで `mvn` コマンドを使って、自分でコンパイル・実行したい人** 向けの参考です。

---

## 0. すでに入っているか確認

PowerShell（または VS Code のターミナル）で次を実行します。

```
mvn -v
```

| 表示 | 状態 |
| --- | --- |
| `Apache Maven 3.9.x ...` と表示された | **インストール済み。この資料は終わりです** |
| `mvn : 用語 'mvn' は、コマンドレット、関数、…として認識されません` | まだ入っていない → 1. へ進む |

---

## 1. Java が使えるか確認

Maven は Java で動いています。先に Java が使える状態か確認します。

```
java --version
```

`java 25.0.x ...` のように表示されればOKです。
表示されない人は、先に JDK をインストールしてください（リポジトリのトップの README を参照）。

---

## 2. Maven をダウンロードする

1. ブラウザで Maven のダウンロードページを開く
   - https://maven.apache.org/download.cgi
2. **Files** の表の中から、**Binary zip archive** の行のリンクをクリック
   - ファイル名：`apache-maven-3.9.16-bin.zip`（数字は最新のものでOK）

| 種類 | ファイル名の例 | どれを選ぶ？ |
| --- | --- | --- |
| Binary tar.gz archive | `apache-maven-3.9.16-bin.tar.gz` | Mac / Linux 向け |
| **Binary zip archive** | **`apache-maven-3.9.16-bin.zip`** | **← Windows はこれ** |
| Source ... | `apache-maven-3.9.16-src.zip` | Maven自体のソースコード。使わない |

> **⚠️ 注意**
> `src` と書いてあるものは **まちがい** です。必ず `bin` と書いてあるものを選びましょう。

---

## 3. 解凍して、置き場所を決める

1. `C:\tools` フォルダをつくる（なければ）
2. ダウンロードした zip を右クリック →「すべて展開」
3. 展開してできた `apache-maven-3.9.16` フォルダを `C:\tools` の中に移動する

最終的に、次の形になっていればOKです。

```
C:\tools\
└── apache-maven-3.9.16\
    ├── bin\           ← mvn コマンドが入っている（ここが大事）
    │   ├── mvn
    │   └── mvn.cmd
    ├── boot\
    ├── conf\
    └── lib\
```

> **⚠️ よくあるまちがい**
> 展開すると `apache-maven-3.9.16\apache-maven-3.9.16\bin` のように、**同じ名前のフォルダが2重** になることがあります。
> その場合は、中のほうのフォルダを `C:\tools` に移動してください。
> `C:\tools\apache-maven-3.9.16\bin` を開いて、`mvn.cmd` が見えれば正解です。

---

## 4. PATH（パス）を通す

### PATH ってなに？

PowerShell で `mvn` と入力したとき、パソコンは「`mvn` というプログラムはどこにあるんだろう？」と探します。
そのとき **探しに行くフォルダのリスト** が **PATH（パス）** です。

```
mvn と入力
   │
   ▼  PATH に書いてあるフォルダを順番に探す
   ├─ C:\Program Files\Common Files\Oracle\Java\javapath   … ない
   ├─ C:\Windows\system32                                  … ない
   └─ C:\tools\apache-maven-3.9.16\bin                     … あった！ → 実行
```

PATH に Maven の `bin` フォルダを追加しないと、`mvn` は「認識されません」になります。

### 手順

1. Windows の検索（スタートボタンの横）で **「環境変数」** と入力
2. **「環境変数を編集」**（※「システム環境変数の編集」ではない方）をクリック
3. 上の段「**ユーザー環境変数**」の一覧から **`Path`** を選んで「**編集**」をクリック
4. 「**新規**」をクリックして、次を入力する

   ```
   C:\tools\apache-maven-3.9.16\bin
   ```

5. 「OK」→「OK」で閉じる

> **💡 ポイント**
> - 「ユーザー環境変数」に追加するので、**管理者権限は必要ありません**。
> - 最後は必ず **`\bin`** まで書きます。`C:\tools\apache-maven-3.9.16` だけでは見つかりません。

---

## 5. 確認する

> **⚠️ 大事**
> PATH の変更は、**開きなおしたターミナルにしか反映されません**。
> PowerShell は一度 **閉じて、開きなおして** ください。
> VS Code のターミナルを使う場合は、**VS Code ごと閉じて、開きなおして** ください。

```
mvn -v
```

次のように表示されれば **インストール完了** です！

```
Apache Maven 3.9.16 (...)
Maven home: C:\tools\apache-maven-3.9.16
Java version: 25.0.x, vendor: Oracle Corporation, runtime: C:\Program Files\Java\jdk-25.0.x
...
```

`Java version` の行に、自分の入れた Java のバージョンが出ていることも確認しましょう。

---

## うまくいかないとき

| 症状 | 原因と対処 |
| --- | --- |
| `mvn` が認識されない | ① ターミナル（VS Code）を開きなおしたか？ ② PATH の最後が `\bin` になっているか？ ③ そのフォルダに `mvn.cmd` が本当にあるか？ |
| `The JAVA_HOME environment variable is not defined correctly` | 下の「JAVA_HOME を設定する」を行う |
| `Java version` が古い（17 など） | 古い Java が先に見つかっている。下の「JAVA_HOME を設定する」で新しい JDK を指定する |
| 初めての `mvn compile` がなかなか終わらない | ライブラリをダウンロード中。初回は数分かかることもあるので待つ |

### JAVA_HOME を設定する（エラーが出た人だけ）

Maven に「この Java を使ってね」と教えるための設定です。ふつうは不要ですが、上のエラーが出た人は設定します。

1. 「環境変数を編集」を開く（4. と同じ）
2. 「ユーザー環境変数」の「**新規**」をクリック
3. 次のように入力して「OK」

   | 項目 | 入力する値 |
   | --- | --- |
   | 変数名 | `JAVA_HOME` |
   | 変数値 | `C:\Program Files\Java\jdk-25.0.x`（自分のPCにあるフォルダ名に合わせる。`\bin` は **つけない**） |

4. ターミナルを開きなおして、もう一度 `mvn -v`

> **💡 JDK のフォルダの探し方**
> エクスプローラーで `C:\Program Files\Java` を開くと、`jdk-25.0.x` のようなフォルダがあります。
