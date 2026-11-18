package com.datnamedoo.www.rendering;

import java.awt.image.BufferedImage;

public class Texture {
    private final int[] Texture;
    private final double Width;
    private final double Height;

    public Texture(int[] texture, int Width, int Height) {
        this.Height=Height;
        this.Width=Width;
        this.Texture=texture;
    }
    
    public int getPixel(int x, int y) {
        return this.Texture[y*(int)Width+x];
    }

    public double getHeight() {
        return this.Height;
    }

    public double getWidth() {
        return this.Width;
    }
    
}
