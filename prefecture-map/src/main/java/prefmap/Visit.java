package prefmap;

import java.time.LocalDate;

/**
 * 訪問の記録1件（visits テーブルの1行）。
 *
 * @param id       番号
 * @param prefCode 都道府県コード
 * @param date     行った日（覚えていないときは null）
 * @param memo     メモ（空文字でもよい）
 */
public record Visit(int id, int prefCode, LocalDate date, String memo) {
}
