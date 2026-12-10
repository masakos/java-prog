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
