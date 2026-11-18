package com.datnamedoo.www.game;


// Just holds some consts and enums
// used in the game
public class GameConsts {
    // defines values used within
    // our tileMap
    public  static enum TileValue {
        WALL(-1),
        EMPTY(1),
        SNAKE(2),
        FOOD(3);

        private int val;

        private TileValue(int val) {
            this.val=val;
        }

        public int getVal() {
            return this.val;
        }
    }

    // defines directions the snake can go
    public static enum Direction {
        UP(1),
        DOWN(0),
        RIGHT(2),
        LEFT(3);

        private int val;

        private Direction(int val) {
            this.val=val;
        }

        public int getVal() {
            return this.val;
        }
    }
}
