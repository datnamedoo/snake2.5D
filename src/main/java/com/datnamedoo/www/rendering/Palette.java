package com.datnamedoo.www.rendering;

// class for holding color palette used within
// Renderer2D
public class Palette {
    public final int BorderColor;
    public final int EmptyColor;
    public final int SnakeColor;
    public final int AppleColor;
    public final int BGColor;

    public Palette(int borderColor, int emptyColor, int snakeColor, int appleColor, int bgColor) {
        this.BorderColor = borderColor;
        this.EmptyColor=emptyColor;
        this.SnakeColor=snakeColor;
        this.AppleColor=appleColor;
        this.BGColor=bgColor;
    }
}
