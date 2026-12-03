package chapter18.file;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class CsvSample {
    public static void main(String[] args) throws Exception {

        List<String> lines =
            Files.readAllLines(Path.of("chapter18/data/students.csv"));

        for (int i = 1; i < lines.size(); i++) {
            // lines.get(i)：i 行目の文字列を取り出す（例："1,田中,20"）
            // .split(",")：その文字列を「,」で区切って、String の配列にする
            //
            //   "1,田中,20"  →  data[0] = "1"
            //                    data[1] = "田中"
            //                    data[2] = "20"
            //
            // ※ 配列の中身はすべて String（文字列）。
            //    数値として使いたいときは Integer.parseInt で int に変換する
            String[] data = lines.get(i).split(",");

            int id = Integer.parseInt(data[0]);
            String name = data[1];
            int age = Integer.parseInt(data[2]);

            System.out.println(
                id + " : " + name + " : " + age
            );
        }
    }
}
