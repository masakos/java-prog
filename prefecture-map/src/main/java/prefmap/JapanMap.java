package prefmap;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.IntUnaryOperator;

import javafx.scene.Group;
import javafx.scene.control.Tooltip;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineJoin;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.scene.transform.Scale;
import javafx.util.Duration;

/** 日本地図。訪問回数に応じて色を塗り、クリックされた都道府県を通知する。 */
public class JapanMap extends Pane {

    /** 地図データの座標系の大きさ(prefectures.tsv と合わせる)。 */
    static final double MAP_WIDTH = 1000;
    static final double MAP_HEIGHT = 1000;

    /** 訪問回数ごとの色。0回、1回、2回、3回以上。 */
    static final List<Color> COLORS = List.of(
            Color.web("#e3e6ea"), Color.web("#ffc078"), Color.web("#f76707"), Color.web("#b02a0c"));

    private final Map<Integer, SVGPath> shapes = new HashMap<>();
    private final Map<Integer, Tooltip> tooltips = new HashMap<>();
    private final List<Prefecture> prefectures;
    private final Group shapeLayer = new Group();
    private final Group map = new Group();
    private final Scale scale = new Scale();
    private SVGPath selected;

    public JapanMap(List<Prefecture> prefectures, Consumer<Prefecture> onSelect) {
        this.prefectures = prefectures;
        getStyleClass().add("japan-map");
        setMinSize(300, 300);
        setPrefSize(760, 760);

        Group labelLayer = new Group();
        labelLayer.setMouseTransparent(true);
        for (Prefecture p : prefectures) {
            SVGPath shape = new SVGPath();
            shape.setContent(p.path());
            shape.setStrokeLineJoin(StrokeLineJoin.ROUND);
            setBorder(shape, false);
            shape.setOnMouseClicked(e -> onSelect.accept(p));
            shape.setOnMouseEntered(e -> shape.setOpacity(0.75));
            shape.setOnMouseExited(e -> shape.setOpacity(1));

            Tooltip tooltip = new Tooltip();
            tooltip.setShowDelay(Duration.millis(150));
            Tooltip.install(shape, tooltip);

            Text label = new Text(p.shortName());
            label.setFont(Font.font(14));
            label.setX(p.labelX() - label.getLayoutBounds().getWidth() / 2);
            label.setY(p.labelY() + 5);
            label.setFill(Color.web("#22303c"));
            // どの色の上でも読めるように白くふちどる
            label.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.WHITE, 2.5, 0.6, 0, 0));

            shapes.put(p.code(), shape);
            tooltips.put(p.code(), tooltip);
            shapeLayer.getChildren().add(shape);
            labelLayer.getChildren().add(label);
        }

        map.getChildren().addAll(shapeLayer, okinawaFrame(), labelLayer);
        map.getTransforms().add(scale);
        map.setManaged(false);
        getChildren().add(map);
    }

    /** 沖縄と奄美は実際の位置ではなく左上に描いているので、区切り線を入れる。 */
    private Group okinawaFrame() {
        Line bottom = new Line(20, 330, 390, 330);
        Line right = new Line(390, 330, 470, 230);
        for (Line line : List.of(bottom, right)) {
            line.setStroke(Color.web("#9aa5b1"));
        }
        return new Group(bottom, right);
    }

    /** 訪問回数に合わせて色とツールチップを更新する。 */
    public void refresh(IntUnaryOperator countOf) {
        for (Prefecture p : prefectures) {
            int count = countOf.applyAsInt(p.code());
            int level = Math.min(count, COLORS.size() - 1);
            shapes.get(p.code()).setFill(COLORS.get(level));
            tooltips.get(p.code()).setText(p.name() + (count == 0 ? ":未訪問" : ":" + count + "回"));
        }
    }

    /** 選択中の都道府県を太い枠で囲む。 */
    public void select(Prefecture p) {
        if (selected != null) {
            setBorder(selected, false);
        }
        selected = shapes.get(p.code());
        setBorder(selected, true);
        selected.toFront(); // 枠が隣の県に隠れないようにする
    }

    private static void setBorder(SVGPath shape, boolean isSelected) {
        shape.setStroke(isSelected ? Color.web("#1c4fd8") : Color.WHITE);
        shape.setStrokeWidth(isSelected ? 3 : 1);
    }

    /** ウィンドウの大きさに合わせて、縦横比を保ったまま地図を拡大縮小する。 */
    @Override
    protected void layoutChildren() {
        double s = Math.min(getWidth() / MAP_WIDTH, getHeight() / MAP_HEIGHT);
        scale.setX(s);
        scale.setY(s);
        map.setLayoutX((getWidth() - MAP_WIDTH * s) / 2);
        map.setLayoutY((getHeight() - MAP_HEIGHT * s) / 2);
    }
}
