package com.datnamedoo.www.rendering;


import com.datnamedoo.www.TileMap;
import com.datnamedoo.www.rendering.Palettes.Themes;

public class Renderer2D {
    private int displayWidth;
    private int displayHeight;
    private int tileSizeX;
    private int tileSizeY;
    private Palette activePalette = Themes.CLASSIC.getPalette();

    public Renderer2D(int displayWidth, int displayHeight, int gameWidth, int gameHeight) {
        this.displayHeight=displayHeight;
        this.displayWidth=displayWidth;

        // proper tileSize values for the given resolution
        this.tileSizeX=Math.round(displayWidth/gameWidth-0.5f);
        this.tileSizeY=Math.round(displayHeight/gameHeight-0.5f);
        System.out.printf("X: %d, Y: %d", tileSizeX, tileSizeY);
    }

    // takes a TileMap tileMap and renders it
    // to int[] outputBuffer that is updated then pushed to the 
    // graphics context in the main game loop
    public void renderTileMap(TileMap tm, int[] outputBuffer) {
        int screenX;
        int screenY;
        int width=tm.getWidth();
        int height=tm.getHeight();
        for (int y = 0; y < height; y++) {
            screenY = y * tileSizeY;
            if (screenY+tileSizeY > displayHeight) return;

            for (int x = 0; x < width; x++) {
                screenX = x * tileSizeX;
                if (screenX+tileSizeX > displayWidth) break;

                int color = switch (tm.getTile(x, y)) {
                    case 1 -> activePalette.EmptyColor;
                    case 2 -> activePalette.SnakeColor;
                    case 3 -> activePalette.AppleColor;
                    default -> activePalette.EmptyColor;
                };
                drawTile(screenX, screenY, outputBuffer, color);


            }
        }

    }

    // draws a tile with a desired color to an int[] output buffer at
    // a given x and y position using tileSize for spacing
    private void drawTile(int x, int y, int[] outputBuffer, int colorVal) {
                int tileX;
                int tileY;

                for (int incrementY = 1; incrementY<tileSizeY; incrementY ++) {
                    tileY=y+incrementY;
                    if (tileY > displayHeight) break;
                    for (int incrementX = 1; incrementX<tileSizeX; incrementX++) {
                        tileX=x+incrementX;
                        if (tileX > displayWidth) break;
                        else {
                            outputBuffer[tileY*displayWidth + tileX] = colorVal;
                        }
                    }
                }

    }


    // fills buffer with specified BGColor  
    // of the currently active palette
    public void fillBackground(int[] outputBuffer) {
        for (int i = 0; i < outputBuffer.length; i++) {
            outputBuffer[i]=activePalette.BGColor;
        }
    }


}
