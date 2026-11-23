package com.datnamedoo.www.game;

import java.util.HashMap;
import java.util.Map;

// Just holds some consts and enums
// used in the game
public class GameConsts {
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

    public static Map<Direction, Double> AngleFromDir = Map.of(Direction.UP, 0.0, Direction.DOWN, 180.0,
                                                       Direction.LEFT, 270.0, Direction.RIGHT, 90.0
    );
}
