package com.datnamedoo.www.rendering;

import java.nio.IntBuffer;
import java.util.List;

import com.datnamedoo.www.TileMap;
import com.datnamedoo.www.rendering.RayData.HitInfo;
import com.datnamedoo.www.rendering.RayData.HitType;
import com.datnamedoo.www.rendering.RayData.RaycasterConfig;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.PixelBuffer;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.WritableImage;

import javafx.scene.paint.Paint;

public class Renderer3D {

    private TileMap tm;
    private List<Texture> TextureAtlas; 

    // default values
    private int Width = 480;
    private int Height = 480;
    private int TileSize = 64;
    private int LineWidth = 1;

    
    public Renderer3D(TileMap tileMap, List<Texture> textureAtlas){
        this.TextureAtlas=textureAtlas;
        this.tm=tileMap;
    }

    // primary algoirithm/routine used for stepping through the 2d grid 
    // and mapping it to the screen
    public void generateFrame(RaycasterConfig config, int[] pixelArray) {
        double fov = 60.0;
        double rayOffset=fov/Width;
        double startingAngle = (config.angle()-fov/2);

        int x = config.x(); int y = config.y();
        int maxDepth = 50; int rayNum = 0;

        for (double newAngle = startingAngle; newAngle < startingAngle+fov; newAngle+=rayOffset) {

            int mapX = x >> 6; int mapY = y >> 6;
            int localizedX = x & 63; int localizedY = y & 63;

            double rx = Math.cos(Math.toRadians(newAngle)); double ry = Math.sin(Math.toRadians(newAngle));
            double deltaDistX = Math.sqrt(1+Math.pow((ry/rx), 2)); double deltaDistY = Math.sqrt(1+Math.pow((rx/ry), 2));

            double sideDistX; double sideDistY;
            int stepX; int stepY;

            // facing left
            if (rx < 0) {
                stepX = -1;
                sideDistX = (localizedX/64.0) * deltaDistX;
            } 
            // facing right
            else {stepX = 1; sideDistX = ((64.0-localizedX)/64.0) * deltaDistX;}
            
            // facing down
            if (ry > 0) {
                stepY = 1;
                sideDistY =((64.0-localizedY)/64.0)*deltaDistY;
            } 

            //facing up
            else {stepY = -1; sideDistY = (localizedY/64.0) * deltaDistY;}

            // variables used while stepping through the loop
            int depth = 0; int sideHit = 0; int collisionVal = 0; boolean stopped = false;

            // continue while stopped flagged isn't flipped
            while (!stopped) {
                depth += 1;
                // stop if out of bounds
                if (mapX < 0 || mapX >= tm.getWidth() || mapY < 0 || mapY >= tm.getHeight()) {
                    break;
                }

                // stop if reached max depth
                if (depth == maxDepth) {
                    break;
                }
            
                collisionVal = tm.getTile(mapX, mapY);
                if (collisionVal != 0) {

                        // calculates total distance from player
                        double correctionVal = Math.cos(Math.toRadians(config.angle()-newAngle)+0.000000000001);
                        double finalDist;
                        if (sideHit == 0) {finalDist = (sideDistX-deltaDistX);
                        } 
                        else {finalDist = sideDistY-deltaDistY;}

                        double hitX = config.x() + (rx * finalDist * 64);
                        double hitY = config.y() + (ry * finalDist * 64);

                        // multiplies by difference in player angle and ray angle to fix fisheye effect
                        finalDist *= correctionVal;

                        // gets the percent of the wall the 
                        double wallColumnPercent;
                        if (sideHit == 0) {wallColumnPercent=((int)hitY & 63)/64.0;} 
                        else {wallColumnPercent = ((int)hitX & 63)/64.0;}
                        
                        HitInfo hit =  new HitInfo((int)hitX, (int)hitY, config.angle(), newAngle, finalDist, 
                        tm.getTile(mapX, mapY), wallColumnPercent, HitType.WALL, rayNum);
                        
                        drawVertStrip(rayNum*getLineWidth(), 0, hit, pixelArray);
                        stopped=true;
                        rayNum++;
                        break;    

                }
                if (sideDistX < sideDistY) {
                    sideDistX+=deltaDistX;
                    mapX+=stepX;
                    sideHit = 0;
                } else {
                    sideDistY+=deltaDistY;
                    mapY+=stepY;
                    sideHit = 1;
                }
            }
        }


    }

    // draws a tile given dimensions
    private void drawVertStrip(int posX, int posY, HitInfo hitInfo, int[] pixelArray) {
        // height and offset of column drawn on screen
        int lineHeight = (int) (Height/hitInfo.distance());

        // interpolation value for texture y
        double yStep = 64.0/lineHeight;


        int line0 = (Height/2) - (lineHeight/2);
        if (line0 < 0) line0 = 0;

        Texture tex;
        // stuff for pullling pixel from texture
        if (hitInfo.texureIdx() > 0) {
        tex = TextureAtlas.get(hitInfo.texureIdx()-1);
        } else {
            tex = TextureAtlas.get(Math.abs(hitInfo.texureIdx())-1);
        }

        double texPerc = hitInfo.texPerc();
        double mapY = (line0-Height/2 + lineHeight/2) * yStep;
        
        // begins at offset and draws column from texture
        for (int y = line0; y < (line0+lineHeight); y++) {
            // exit if y exceeds screen value
            if (y >= Height) break;
            for (int x = posX; x < posX+LineWidth; x++) {    
                
                // calculates new texture y pos (capped at texture height; 64px)
                mapY += yStep;
                if (mapY >= 64) mapY = 64-1;

                // gets pixel from texture and draws it
                int pixel = tex.getPixel((int)Math.floor(texPerc*tex.getWidth()), (int)mapY);
                if (pixel == 0) {continue;}

                pixelArray[y*Width+x] = applyShadding(pixel, hitInfo.distance());
            }
        }
    }

    // wip function for shading pixels by distance from player
    private int applyShadding(int pixel, double distance) {
        // main variable for controlling shading
        double maxDist = 12.0;
        double factor = 1.0;
        double shadingFactor = factor - (distance/maxDist);
        if (shadingFactor < 0) shadingFactor = 0; 
        if (shadingFactor > 1.0) shadingFactor = 1.0;

        int A = (int)((pixel>>24));
        int R = (int)(((pixel >> 16)&255)*shadingFactor);
        int G = (int)(((pixel >> 8)&255)*shadingFactor);
        int B = (int)((pixel&255)*shadingFactor);

        return 0 | (A << 24) | (R << 16) | (G << 8) | B;

    }

    // fills sky and background
    public void fillBackground(int floorColor, int ceilColor, int[] pixelArray) {

        // fills floor and ceiling with desired colors

        for (int y = 0; y < (Height>>1); y++) {
            for (int x = 0; x < Width; x++) {
                pixelArray[y*Width+x] = ceilColor;
            }
        }

        // fills bottom half of screen with floor color
        for (int y = Height>>1; y < Height; y++) {
            for (int x = 0; x < Width; x++) {
                pixelArray[y*Width+x] = floorColor;
            }
        }
    }


    //  GETTERS AND SETTERS //

    public int getHeight() {
        return this.Height;
    }

    public int getWidth() {
        return this.Width;
    }

    public int getTileSize() {
        return this.TileSize;
    }

    public int getLineWidth() {
        return this.LineWidth;
    }
}
