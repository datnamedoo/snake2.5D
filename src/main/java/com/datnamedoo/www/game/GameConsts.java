package com.datnamedoo.www.game;

// Just holds somO = new Hase consts and enums
// used in the game
public class GameConsts {

    public static final double TIMECORRECTION = 0.000000000000001;


    // defines values used within
    // our tileMap
    public  static enum TileValue {
        WALL(3),
        EMPTY(0),
        SNAKE(1),
        FOOD(2);

        private int val;

        private TileValue(int val) {
            this.val=val;
        }

        public int getVal() {
            return this.val;
        }
    }
    public  static enum GameState {
        ALIVE3D(3),
        ALIVE2D(0),
        DEAD(1),
        PAUSED(2);

        private int val;

        private GameState(int val) {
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
