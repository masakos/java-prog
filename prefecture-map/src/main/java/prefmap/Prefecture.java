package prefmap;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * 都道府県1つ分の情報。
 *
 * @param code   都道府県コード(1:北海道 ～ 47:沖縄県)
 * @param name   名前
 * @param labelX 地図上で名前を表示するX座標
 * @param labelY 地図上で名前を表示するY座標
 * @param path   形を表すSVGパス
 */
public record Prefecture(int code, String name, double labelX, double labelY, String path) {

    /** 「県」「府」「都」を除いた短い名前(北海道はそのまま)。 */
    public String shortName() {
        return name.equals("北海道") ? name : name.substring(0, name.length() - 1);
    }

    /** リソースファイルから47都道府県をコード順に読み込む。 */
    public static List<Prefecture> loadAll() {
        try (var reader = new BufferedReader(new InputStreamReader(
                Prefecture.class.getResourceAsStream("/prefectures.tsv"), StandardCharsets.UTF_8))) {
            return reader.lines().map(Prefecture::parse).toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static Prefecture parse(String line) {
        String[] c = line.split("\t");
        return new Prefecture(Integer.parseInt(c[0]), c[1],
                Double.parseDouble(c[2]), Double.parseDouble(c[3]), c[4]);
    }

    @Override
    public String toString() {
        return name;
    }
}
