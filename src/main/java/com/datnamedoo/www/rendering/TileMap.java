package com.datnamedoo.www.rendering;

public class TileMap {
    private int[] map;
    private final int Height;
    private final int Width;    

    public TileMap(int height, int width) {
        this.map = new int[width*height];
        this.Height=height;
        this.Width=width;
    }

    // set by x and y pos
    public void setTile(int x, int y, int val) {
        this.map[y*Width+x]=val;
    }

    // set by array idx
    public void setTile(int arrIdx, int val) {
        this.map[arrIdx]=val;
    }

    // sets all tiles to a specific value
    public void setAllTile(int val) {
        for (int i = 0; i < map.length; i++) {
            map[i]=val;
        }
    }



    // draws a border around the map with a specific value
    public void setBorder(int val) {
        for (int y = 0; y < Height; y++) {
            this.map[y*Width] = val;
            this.map[y*Width+(Width-1)] = val;
        }
        for (int x = 0; x < Width; x++) {
            this.map[x] = val;
            this.map[(Height-1)*Width+x] = val;
        }
    }

    // tile by cords
    // bounded by width and height
    // returns negative -1 if passed invalid cords
    public int getTile(int x, int y) {   
        if (x < 0 || x >= Width || y < 0 || y >= Height)return -1;
        return map[y*Width+x];
    }

    // tile my arrayIdx
    // not bounded by width and height
    public int getTile(int arrIdx) {
        if (arrIdx < 0 || arrIdx > map.length) return -1;
        return map[arrIdx];
    }



    public int getHeight() {
        return this.Height;
    }

    public int getWidth() {
        return this.Width;
    }
    
    public int getArrayLen() {
        return this.map.length;
    }

    

}
