package chapter17;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

// throws：例外の処理を「呼び出し元」に任せる
public class Sample06 {
    public static void main(String[] args) {
        // ③ 呼び出し元（main）で例外をつかまえる
        try {
            String text = readFile("chapter17/nofile.txt"); // 存在しないファイル
            System.out.println(text);
        } catch (IOException e) {
            System.out.println("ファイルを読み込めませんでした：" + e.getMessage());
        }
    }

    // ① throws IOException と書くと、
    //    「このメソッドは IOException が起きるかもしれません。処理は呼び出した側でお願いします」という意味
    // ② このメソッドの中では try-catch を書かなくてよい
    static String readFile(String fileName) throws IOException {
        // Files.readString：ファイルの中身をまとめて文字列として読み込む（UTF-8）
        return Files.readString(Path.of(fileName));
    }
}
