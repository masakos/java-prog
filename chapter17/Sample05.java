package chapter17;

import java.io.FileWriter;
import java.io.IOException;

// try-with-resources：使い終わったら自動で close() してくれる書き方
public class Sample05 {
    public static void main(String[] args) {
        // ① try の後ろの ( ) の中で開いたものは、最後に自動で閉じられる
        //    → reader.close() を書かなくてよい（finally もいらない）
        try ( FileWriter fw = new FileWriter("chapter18/data/output.txt");){
            fw.write("hello!");
        } catch (IOException e) {
            // ② ファイルが見つからない・読めないときはここに来る
            System.out.println("エラーが発生しました");
        }
    }
}
