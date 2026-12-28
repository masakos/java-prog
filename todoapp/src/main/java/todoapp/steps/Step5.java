package todoapp.steps;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

// Step5: 日付を扱う（LocalDate）
public class Step5 {
    public static void main(String[] args) {
        // ① 日付をつくる
        LocalDate today = LocalDate.now();                    // 今日
        LocalDate report = LocalDate.of(2026, 12, 20);        // 年・月・日を指定する
        LocalDate review = LocalDate.parse("2026-12-25");     // 文字列からつくる
        System.out.println("今日       : " + today);
        System.out.println("Javaの課題 : " + report);
        System.out.println("DBの復習   : " + review);

        // ② 日付の大小を比較する
        System.out.println("課題は復習より前？ : " + report.isBefore(review));
        System.out.println("課題は復習より後？ : " + report.isAfter(review));
        System.out.println("課題と復習は同じ日？ : " + report.equals(review));

        // ③ 1週間後や1か月後の日付を計算する
        System.out.println("課題の1週間後 : " + report.plusWeeks(1));
        System.out.println("課題の1か月後 : " + report.plusMonths(1));

        // ④ 2つの日付の間の日数を求める
        long days = ChronoUnit.DAYS.between(report, review);
        System.out.println("課題から復習まで : " + days + "日");

        // ⑤ 年・月・日を取り出す
        System.out.println(report.getYear() + "年"
                + report.getMonthValue() + "月"
                + report.getDayOfMonth() + "日");

        // ⑥ 期限切れかどうか調べる（今日が期限より後なら、期限切れ）
        System.out.println("課題は期限切れ？ : " + today.isAfter(report));
    }
}
