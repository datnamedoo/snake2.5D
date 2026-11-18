package com.datnamedoo.www.rendering;

import java.awt.Color;

public class Palettes {
    public static enum Themes {
        CLASSIC(new Palette(
            Color.BLACK.getRGB(), Color.decode("#2b2727").getRGB(), 
            Color.decode("#9b76df").getRGB(), Color.PINK.getRGB(), 
            Color.black.getRGB()
        ));

        private Palette palette;

        private  Themes(Palette selection) {
            this.palette = selection;
        }

        public Palette getPalette() {
            return this.palette;
        }
    }
}
