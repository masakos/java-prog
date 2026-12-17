# 東京のいまの天気を取得しよう 〜 Open-Meteo API 〜

**天気予報の Web API** を使います。
Maven・HttpClient・Jackson の使い方は pokemon-get と同じです。

## ゴール

`TokyoWeather.java` を実行すると、東京のいまの天気が表示されます。

```
=== 東京のいまの天気 ===
時刻: 2026-12-17T11:45
天気: 雨
気温: 5.4 ℃
```

---

## Open-Meteo とは

**Open-Meteo（オープンメテオ）** は、世界中の天気予報を取得できる Web API です。

- 公式サイト：https://open-meteo.com/
- ドキュメント：https://open-meteo.com/en/docs
- **非商用（学習・個人利用）なら無料**、**登録・APIキーも不要**（1日 10,000 回までが目安）
- 公開するものに使うときは「Open-Meteo」のデータだと出典を書く（CC BY 4.0）
- 利用規約：https://open-meteo.com/en/terms

場所は **緯度・経度** で指定します。東京は 緯度 `35.6895` / 経度 `139.6917` です。

---

## クエリパラメータ

PokeAPI では、ほしいものを URL の **最後** に書きました（`/pokemon/pikachu`）。
Open-Meteo では、URL の **`?` のあと** に書きます。これを **クエリパラメータ** といいます。

```
https://api.open-meteo.com/v1/forecast?latitude=35.6895&longitude=139.6917&current=temperature_2m,weather_code&timezone=Asia/Tokyo
```

- `?` のあとに **`名前=値`** を書く
- 2つ目からは **`&`** でつなぐ
- 1つの値に複数書くときは **`,`**（カンマ）で区切る

| パラメータ | 意味 | 例 |
| --- | --- | --- |
| `latitude` | 緯度 | `35.6895` |
| `longitude` | 経度 | `139.6917` |
| `current` | **いまの** データで、ほしいもの | `temperature_2m,weather_code` |
| `timezone` | 時刻をどこの時間で表すか | `Asia/Tokyo`（日本時間） |

`current` に指定できるデータ（一部）：

| 名前 | 意味 |
| --- | --- |
| `temperature_2m` | 気温（℃） |
| `weather_code` | 天気コード（晴れ・雨などを表す数字） |
| `relative_humidity_2m` | 湿度（%） |
| `wind_speed_10m` | 風速（km/h） |

---

## ブラウザで見てみよう

上の URL をブラウザで開くと、次のような JSON が返ってきます（一部・改行しています）。

```json
{
  "latitude": 35.7,
  "longitude": 139.6875,
  "timezone": "Asia/Tokyo",
  "current": {
    "time": "2026-12-17T11:45",
    "temperature_2m": 5.4,
    "weather_code": 61
  }
}
```

いまの天気は `"current"` の `{ }` の中に入っています。

`weather_code` は天気を表す数字です。プログラムの `toJapanese` メソッドで日本語にしています。

| コード | 天気 | コード | 天気 |
| --- | --- | --- | --- |
| 0 | 快晴 | 71〜77 | 雪 |
| 1, 2 | 晴れ | 80〜82 | にわか雨 |
| 3 | くもり | 85, 86 | にわか雪 |
| 45, 48 | 霧 | 95〜99 | 雷雨 |
| 51〜67 | 雨 | | |

---

## プログラム

`src/main/java/weather/TokyoWeather.java`

```java
package weather;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

// Open-Meteo の天気予報 API を使って、東京のいまの天気を表示する
public class TokyoWeather {
    public static void main(String[] args) throws Exception {
        // ① 東京の緯度・経度
        double latitude = 35.6895;
        double longitude = 139.6917;

        // ② URL をつくる（? のあとにクエリパラメータを & でつなぐ）
        String url = "https://api.open-meteo.com/v1/forecast"
                + "?latitude=" + latitude                         // 緯度
                + "&longitude=" + longitude                       // 経度
                + "&current=temperature_2m,weather_code"          // ほしいデータ（いまの気温・天気コード）
                + "&timezone=Asia/Tokyo";                         // 日本時間で返す

        // ③ API にアクセスする
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        // ④ JSON から "current" の中の値を取り出す
        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(response.body());
        JsonNode current = root.get("current");

        String time = current.get("time").asText();
        double temperature = current.get("temperature_2m").asDouble();
        int code = current.get("weather_code").asInt();

        // ⑤ 表示する
        System.out.println("=== 東京のいまの天気 ===");
        System.out.println("時刻: " + time);
        System.out.println("天気: " + toJapanese(code));
        System.out.println("気温: " + temperature + " ℃");
    }

    // 天気コード（WMO コード）を日本語にする
    public static String toJapanese(int code) {
        if (code == 0) {
            return "快晴";
        } else if (code <= 2) {
            return "晴れ";
        } else if (code == 3) {
            return "くもり";
        } else if (code == 45 || code == 48) {
            return "霧";
        } else if (code >= 51 && code <= 67) {
            return "雨";
        } else if (code >= 71 && code <= 77) {
            return "雪";
        } else if (code >= 80 && code <= 82) {
            return "にわか雨";
        } else if (code == 85 || code == 86) {
            return "にわか雪";
        } else if (code >= 95) {
            return "雷雨";
        } else {
            return "不明(" + code + ")";
        }
    }
}
```

### ポイント

- **② URL をつくる**：緯度・経度の変数を `+` で URL につなげています。パラメータごとに行を分けると読みやすくなります。
- **④ 値を取り出す**：`root.get("current")` で `{ }` を取り出してから、その中の値を `get` します。
  気温は `5.4` のように小数なので `asDouble()` を使います。

### 実行

VS Code で `weather-get` フォルダを開き、`TokyoWeather.java` の **Run▷ボタン**（Run Java）で実行します。
（Maven をインストールしている人は `mvn compile exec:java` でも実行できます。くわしくは [実行のしかた](../pokemon-get/how-to-run.md)）

---

## やってみよう

1. 緯度・経度を大阪（`34.6937` / `135.5023`）に変えて、大阪の天気を表示する
2. `current=` に `,relative_humidity_2m` を足して、湿度も表示する
