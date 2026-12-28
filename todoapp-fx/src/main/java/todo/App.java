package todo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

// TODO 管理の GUI アプリ（表示・登録・更新）
public class App extends Application {
    private TaskRepository repository = new TaskRepository();
    private List<Task> tasks = new ArrayList<>();   // 表示中のタスク（listView と同じ順番）
    private ListView<String> listView = new ListView<>();

    @Override
    public void start(Stage stage) throws Exception {
        repository.createTable();

        // ① 部品をつくる
        TextField titleField = new TextField();
        titleField.setPromptText("タイトル");
        DatePicker datePicker = new DatePicker(LocalDate.now());
        Button addButton = new Button("登録");
        Button completeButton = new Button("選んだタスクを完了にする");

        // ② ボタンを押したときの処理
        addButton.setOnAction(e -> {
            String title = titleField.getText().trim();
            if (title.isEmpty()) {
                return;
            }
            try {
                repository.add(title, datePicker.getValue());
                titleField.clear();
                refresh();
            } catch (Exception ex) {
                System.out.println("登録できませんでした: " + ex.getMessage());
            }
        });

        completeButton.setOnAction(e -> {
            int index = listView.getSelectionModel().getSelectedIndex();
            if (index == -1) {
                return;
            }
            Task selected = tasks.get(index);
            try {
                repository.complete(selected.getId());
                refresh();
            } catch (Exception ex) {
                System.out.println("更新できませんでした: " + ex.getMessage());
            }
        });

        // ③ 部品をならべる（HBox: 横にならべる / VBox: 縦にならべる）
        HBox inputRow = new HBox(8, titleField, datePicker, addButton);
        VBox root = new VBox(8, inputRow, listView, completeButton);
        root.setPadding(new Insets(10));

        // ④ ウィンドウに表示する
        refresh();
        stage.setTitle("TODO アプリ");
        Scene scene = new Scene(root, 520, 400);
        scene.getStylesheets().add("style.css");   // CSS を読み込む
        stage.setScene(scene);
        stage.show();
    }

    // DB からタスクを読み直して、リストに表示する
    private void refresh() throws Exception {
        tasks = repository.findAll();
        listView.getItems().clear();
        for (Task task : tasks) {
            listView.getItems().add(task.getDisplayText());
        }
    }
}
