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
