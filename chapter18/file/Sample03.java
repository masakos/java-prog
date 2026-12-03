package chapter18.file;

import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;
import java.util.List;

public class Sample03 {
    public static void main(String[] args) throws IOException {

        // ファイルの内容をすべて読み込む
        List<String> lines =
            Files.readAllLines(Path.of("chapter18/data/books.csv"));

        // 1行ずつ取り出して表示する
        for (String line : lines) {
            System.out.println(line);
        }
    }
}