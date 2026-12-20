package tilematch.model;

public class Tile {
    private int id;
    private String flowerType;
    private int row;
    private int col;
    private int layer;
    private boolean matched;
    private boolean selected;

    public Tile(int id, String flowerType, int row, int col, int layer) {
        this.id = id;
        this.flowerType = flowerType;
        this.row = row;
        this.col = col;
        this.layer = layer;
        this.matched = false;
        this.selected = false;
    }

    public int getId() {
        return id;
    }

    public String getFlowerType() {
        return flowerType;
    }

    public void setFlowerType(String flowerType) {
        this.flowerType = flowerType;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public int getLayer() {
        return layer;
    }

    public void setPosition(int row, int col, int layer) {
        this.row = row;
        this.col = col;
        this.layer = layer;
    }

    public boolean isMatched() {
        return matched;
    }

    public void setMatched(boolean matched) {
        this.matched = matched;
    }

    public boolean isSelected() {
        return selected;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
    }
}
