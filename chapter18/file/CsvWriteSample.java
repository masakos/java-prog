package chapter18.file;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

// 買い物リストのCSVを読み込んで、小計と合計を計算し、レシートのCSVを書き出す
public class CsvWriteSample {
    public static void main(String[] args) throws Exception {
        // ① CSVを読み込む（1行ずつ List に入る）
        List<String> lines = Files.readAllLines(Path.of("chapter18/data/shopping.csv"));

        // ② 書き出す内容を入れておくリスト（1行目は見出し）
        List<String> output = new ArrayList<>();
        output.add("商品,値段,個数,小計");

        int total = 0; // 合計金額

        // 1行目は見出しなので、i = 1 から始める
        for (int i = 1; i < lines.size(); i++) {
            String[] data = lines.get(i).split(",");

            String item = data[0];
            int price = Integer.parseInt(data[1]);
            int count = Integer.parseInt(data[2]);

            // 加工する：小計を計算して、合計に足す
            int subtotal = price * count;
            total += subtotal;

            // 「,」でつないで1行の文字列にして、リストに追加
            output.add(item + "," + price + "," + count + "," + subtotal);
        }

        // 最後に合計の行を追加
        output.add("合計,,," + total);

        // ③ ファイルに書き出す（リストの中身が1行ずつ書き込まれる）
        Files.write(Path.of("chapter18/data/receipt.csv"), output);

        System.out.println("chapter18/data/receipt.csv に書き出しました");
    }
}
