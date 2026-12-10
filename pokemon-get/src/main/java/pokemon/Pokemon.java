package pokemon;

import java.util.ArrayList;

// ポケモン1匹分のデータを入れておくクラス
public class Pokemon {
    private int id;
    private String name;
    private double height; // m
    private double weight; // kg
    private ArrayList<String> types;

    public Pokemon(int id, String name, double height, double weight, ArrayList<String> types) {
        this.id = id;
        this.name = name;
        this.height = height;
        this.weight = weight;
        this.types = types;
    }

    public void show() {
        System.out.println("-------------------------");
        System.out.println("図鑑番号: " + id);
        System.out.println("名前    : " + name);
        System.out.println("高さ    : " + height + " m");
        System.out.println("重さ    : " + weight + " kg");
        System.out.println("タイプ  : " + String.join(" / ", types));
        System.out.println("-------------------------");
    }
}
