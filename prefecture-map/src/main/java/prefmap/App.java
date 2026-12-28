package prefmap;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;

/** 行ったことのある都道府県を地図で見られるアプリ。 */
public class App extends Application {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy年M月d日");

    private final List<Prefecture> prefectures = Prefecture.loadAll();
    private final VisitRepository repository = new VisitRepository();
    private List<Visit> visits = new ArrayList<>(); // 全部の記録（新しい順）

    private JapanMap map;
    private final Label summary = new Label();
    private final ProgressBar progress = new ProgressBar();
    private final ComboBox<Prefecture> prefBox = new ComboBox<>();
    private final ListView<Visit> visitList = new ListView<>();
    private final DatePicker datePicker = new DatePicker(LocalDate.now());
    private final TextField memoField = new TextField();

    @Override
    public void start(Stage stage) {
        try {
            repository.createTable();
            visits = repository.findAll();
        } catch (SQLException e) {
            showError("記録を読み込めませんでした。", e);
            return;
        }

        map = new JapanMap(prefectures, prefBox::setValue);

        BorderPane root = new BorderPane(map);
        root.setTop(createHeader());
        root.setRight(createSidePanel());

        prefBox.valueProperty().addListener((obs, old, pref) -> {
            map.select(pref);
            showVisits();
        });
        prefBox.setValue(prefectures.get(12)); // 最初は東京都を選んでおく

        stage.setTitle("行った都道府県マップ");
        Scene scene = new Scene(root, 900, 715);
        scene.getStylesheets().add("style.css"); // CSS を読み込む
        stage.setScene(scene);
        stage.show();
    }

    private HBox createHeader() {
        summary.getStyleClass().add("summary");
        progress.setPrefWidth(200);

        HBox legend = new HBox(6);
        legend.setAlignment(Pos.CENTER_LEFT);
        String[] names = {"未訪問", "1回", "2回", "3回以上"};
        for (int i = 0; i < names.length; i++) {
            legend.getChildren().addAll(new Rectangle(16, 16, JapanMap.COLORS.get(i)), new Label(names[i]));
        }

        HBox header = new HBox(20, summary, progress, legend);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(12, 16, 12, 16));
        return header;
    }

    private VBox createSidePanel() {
        prefBox.getItems().setAll(prefectures);
        prefBox.setMaxWidth(Double.MAX_VALUE);

        visitList.setPlaceholder(new Label("まだ記録がありません"));
        visitList.setCellFactory(list -> new VisitCell());
        VBox.setVgrow(visitList, Priority.ALWAYS);

        Button deleteButton = new Button("選んだ記録を削除");
        deleteButton.setMaxWidth(Double.MAX_VALUE);
        deleteButton.disableProperty().bind(
                visitList.getSelectionModel().selectedItemProperty().isNull());
        deleteButton.setOnAction(e -> deleteVisit());

        datePicker.setMaxWidth(Double.MAX_VALUE);
        datePicker.setEditable(false); // 手入力の書式ミスを防ぐ
        Button clearDate = new Button("日付不明");
        clearDate.setMinWidth(Button.USE_PREF_SIZE);
        clearDate.setOnAction(e -> datePicker.setValue(null));
        datePicker.setPromptText("日付不明");
        HBox dateRow = new HBox(6, datePicker, clearDate);
        HBox.setHgrow(datePicker, Priority.ALWAYS);

        memoField.setPromptText("例:家族旅行、清水寺");
        memoField.setOnAction(e -> addVisit());

        Button addButton = new Button("記録を追加");
        addButton.setMaxWidth(Double.MAX_VALUE);
        addButton.getStyleClass().add("add-button");
        addButton.setOnAction(e -> addVisit());

        VBox panel = new VBox(8,
                new Label("都道府県(地図のクリックでも選べます)"), prefBox,
                new Label("訪問の記録"), visitList, deleteButton,
                new Label("行った日"), dateRow,
                new Label("メモ"), memoField, addButton);
        panel.setPadding(new Insets(12));
        panel.setPrefWidth(300);
        return panel;
    }

    private void addVisit() {
        try {
            repository.add(prefBox.getValue().code(), datePicker.getValue(), memoField.getText().strip());
            visits = repository.findAll();
        } catch (SQLException e) {
            showError("記録を保存できませんでした。", e);
            return;
        }
        memoField.clear();
        showVisits();
    }

    private void deleteVisit() {
        try {
            repository.delete(visitList.getSelectionModel().getSelectedItem().id());
            visits = repository.findAll();
        } catch (SQLException e) {
            showError("記録を削除できませんでした。", e);
            return;
        }
        showVisits();
    }

    /** 記録の内容を画面全体に反映する。 */
    private void showVisits() {
        long visited = visits.stream().mapToInt(Visit::prefCode).distinct().count();
        summary.setText("%d / %d 都道府県".formatted(visited, prefectures.size()));
        progress.setProgress((double) visited / prefectures.size());
        map.refresh(code -> visitsOf(code).size());
        visitList.getItems().setAll(visitsOf(prefBox.getValue().code()));
    }

    private List<Visit> visitsOf(int prefCode) {
        return visits.stream().filter(v -> v.prefCode() == prefCode).toList();
    }

    private static void showError(String message, Exception e) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message + "\n\n" + e.getMessage());
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    /** 訪問記録を「日付+メモ」で表示するセル。 */
    private static class VisitCell extends ListCell<Visit> {
        VisitCell() {
            setWrapText(true);
            setPrefWidth(0); // リストの幅で折り返す
        }

        @Override
        protected void updateItem(Visit v, boolean empty) {
            super.updateItem(v, empty);
            if (empty || v == null) {
                setText(null);
                return;
            }
            String date = v.date() == null ? "日付不明" : v.date().format(DATE_FORMAT);
            setText(v.memo().isEmpty() ? date : date + "\n" + v.memo());
        }
    }
}
