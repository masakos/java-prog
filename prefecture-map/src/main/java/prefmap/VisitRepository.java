package prefmap;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// データベース（visits テーブル）とやりとりする係
public class VisitRepository {
    private static final String URL = "jdbc:sqlite:visits.db";

    // テーブルをつくる
    public void createTable() throws SQLException {
        try (Connection conn = DriverManager.getConnection(URL);
                Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS visits (
                        id         INTEGER PRIMARY KEY AUTOINCREMENT,
                        pref_code  INTEGER NOT NULL,
                        visit_date TEXT,
                        memo       TEXT    NOT NULL
                    )
                    """);
        }
    }

    // 記録を追加する（date は null でもよい）
    public void add(int prefCode, LocalDate date, String memo) throws SQLException {
        try (Connection conn = DriverManager.getConnection(URL);
                PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO visits (pref_code, visit_date, memo) VALUES (?, ?, ?)")) {
            ps.setInt(1, prefCode);
            ps.setString(2, date == null ? null : date.toString()); // LocalDate → "2026-12-20"
            ps.setString(3, memo);
            ps.executeUpdate();
        }
    }

    // 記録を全部取り出す（新しい順。日付不明は最後）
    public List<Visit> findAll() throws SQLException {
        List<Visit> visits = new ArrayList<>();
        try (Connection conn = DriverManager.getConnection(URL);
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(
                        "SELECT * FROM visits ORDER BY visit_date DESC NULLS LAST, id DESC")) {
            while (rs.next()) {
                String date = rs.getString("visit_date");
                visits.add(new Visit(rs.getInt("id"), rs.getInt("pref_code"),
                        date == null ? null : LocalDate.parse(date), rs.getString("memo")));
            }
        }
        return visits;
    }

    // 記録を削除する
    public void delete(int id) throws SQLException {
        try (Connection conn = DriverManager.getConnection(URL);
                PreparedStatement ps = conn.prepareStatement("DELETE FROM visits WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
