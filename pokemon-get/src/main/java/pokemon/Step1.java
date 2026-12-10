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
