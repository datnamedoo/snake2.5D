package com.datnamedoo.www.game;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;

import javax.imageio.ImageIO;

import com.datnamedoo.www.rendering.Texture;

// just a class with funcctions
// for loading textures
public class Textures {

    private Textures() {}


    public static ArrayList<Texture> loadFromFilePath(String path) {
        ArrayList<Texture> textures = new ArrayList<>();
        File dirFile = new File(path);
        File[] files = dirFile.listFiles();
        Arrays.sort(files, new Comparator<File>() {
            public int compare(File a, File b) {
                return a.getName().compareTo(b.getName());
            }
        });
                try {
            // textures for walls and other surfaces
            for (File i : files) {
                BufferedImage tex = ImageIO.read(i);
                int[] bitmap = convertImgToArray(tex);
                Texture texture = new Texture(bitmap, tex.getWidth(), tex.getHeight());
                textures.add(texture);
            }


        } catch (IOException e) {
            System.out.println("Unable to load static textures");
            System.exit(1);
            
        }
        return textures;

    }

    // converts BufferedImage to int[]
    private static int[] convertImgToArray(BufferedImage img) {
        int width = img.getWidth(); int height = img.getHeight();

        int[] array = new int[height*width];
        for (int y=0; y < height; y++) {
            for (int x=0; x < width; x++) {
                int pixel = img.getRGB(x, y);
                array[y*width+x]=pixel;
            }
        }
        return  array;
    }




    
}
