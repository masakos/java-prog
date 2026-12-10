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
