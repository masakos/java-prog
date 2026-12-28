# 行った都道府県マップ

行ったことのある都道府県を日本地図で色分けして見られる JavaFX アプリです。

![行った都道府県マップ](images/prefecture-map-image.png)

## 起動方法

1. VS Code で **`prefecture-map` フォルダそのもの** を開く
2. `src/main/java/prefmap/Launcher.java` を開いて Run▷ を押す

`App.java` ではなく `Launcher.java` から起動してください。
ターミナルから `mvn javafx:run` でも起動できます(JDK 25 と Maven が必要です)。

## 使い方

1. 地図の都道府県をクリックする(右上のリストからも選べます)
2. 「行った日」と「メモ」を入力して「記録を追加」を押す
   - 日付を覚えていないときは「日付不明」ボタンで空にできます
3. 訪問回数(未訪問・1回・2回・3回以上)に応じて地図の色が変わります

地図にマウスを乗せると、都道府県名と訪問回数が表示されます。
記録を消すときは、一覧で選んで「選んだ記録を削除」を押します。

## データの保存先

SQLite のデータベース `visits.db` に保存されます。最初に起動したとき、開いているフォルダの直下にできます。
フォルダを別の場所へ移すときは、`visits.db` も一緒にコピーすると記録を引き継げます。

## フォルダ構成

```
prefecture-map/                    ← VS Code ではこのフォルダを開く
├── pom.xml
└── src/main/
    ├── java/prefmap/
    │   ├── Launcher.java          ← 起動するためのクラス(Run▷はこれ)
    │   ├── App.java               ← 画面全体と操作
    │   ├── JapanMap.java          ← 地図の表示
    │   ├── Prefecture.java        ← 都道府県1つ分のデータ
    │   ├── Visit.java             ← 訪問記録1件分のデータ
    │   └── VisitRepository.java   ← DB の係
    └── resources/
        ├── style.css              ← 画面の見た目(CSS)
        └── prefectures.tsv        ← 都道府県の形(地図データ)
```

## 地図データについて

地図の形は `src/main/resources/prefectures.tsv` に入っています。
このファイルは、公開されている地図データ **Natural Earth** を、このアプリ用に変換してつくったものです。

### Natural Earth とは

地図を作成するための地理データを無料で提供しているWebサイトです。
プログラムやGIS（地理情報システム）で地図を表示するときに使う、地図の素材データをダウンロードできます。


- 公式サイト: <https://www.naturalearthdata.com/>
- 使ったデータ: Admin 1 – States, Provinces(1:10m)… 世界の州・県の境界
- 取得元: [ne_10m_admin_1_states_provinces.geojson](https://raw.githubusercontent.com/nvkelso/natural-earth-vector/master/geojson/ne_10m_admin_1_states_provinces.geojson)(約40MB、2026年12月28日に取得)

### どのように変換したか

元のデータでは、県の形が「緯度・経度の点の集まり」で書かれています。これを次の手順で変換しました。

1. 世界のデータから、日本の47都道府県だけを取り出す
2. 緯度・経度を、メルカトル図法で 1000×1000 の画面用の座標に変換する
3. 沖縄と奄美を、左上の枠内に移す
4. 県名を表示する位置を計算し、重なるところは手作業でずらす
5. 点をつないだ形を SVG パスの文字列にして、1行1県のタブ区切りで保存する

```
コード  名前    名前の位置X  名前の位置Y  形(SVG パス)
```

SVG パスは「`M` ここから始める → `L` ここまで線を引く → `Z` 最初の点に戻って閉じる」という形の書き方です。
アプリでは、これを JavaFX の `SVGPath` に渡して表示しています(`JapanMap.java`)。

