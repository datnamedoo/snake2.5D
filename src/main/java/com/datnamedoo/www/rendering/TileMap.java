package com.datnamedoo.www.rendering;

public class TileMap {
    private int[] map;
    private final int HEIGHT;
    private final int WIDTH;    

    public TileMap(int height, int width) {
        this.map = new int[width*height];
        this.HEIGHT=height;
        this.WIDTH  =width;
    }

    // set by x and y pos
    public void setTile(int x, int y, int val) {
        this.map[y*WIDTH+x]=val;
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
        for (int y = 0; y < HEIGHT; y++) {
            this.map[y*WIDTH] = val;
            this.map[y*WIDTH+(WIDTH-1)] = val;
        }
        for (int x = 0; x < WIDTH; x++) {
            this.map[x] = val;
            this.map[(HEIGHT-1)*WIDTH+x] = val;
        }
    }

    // tile by cords
    // bounded by width and height
    // returns negative -1 if passed invalid cords
    public int getTile(int x, int y) {   
        if (x < 0 || x >= WIDTH || y < 0 || y >= HEIGHT)return -1;
        return map[y*WIDTH+x];
    }

    // tile my arrayIdx
    // not bounded by width and height
    public int getTile(int arrIdx) {
        if (arrIdx < 0 || arrIdx > map.length) return -1;
        return map[arrIdx];
    }



    public int getHeight() {
        return this.HEIGHT;
    }

    public int getWidth() {
        return this.WIDTH;
    }
    
    public int getArrayLen() {
        return this.map.length;
    }

    

}
