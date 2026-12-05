package com.datnamedoo.www.game;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import com.datnamedoo.www.game.GameConsts.Direction;
import com.datnamedoo.www.game.GameConsts.GameState;
import com.datnamedoo.www.game.GameConsts.TileValue;

public class Simulation {
    // used for preventing player from moving
    // in opposing directions
    private final Map<Direction, Direction> OPPOSINGDIRECTIONS = new HashMap<Direction, Direction>() {{
        put(Direction.DOWN, Direction.UP);
        put(Direction.UP, Direction.DOWN);
        put(Direction.LEFT, Direction.RIGHT);
        put(Direction.RIGHT, Direction.LEFT);
    }};

        // empty constructor, Simulation itself carries no state
        public Simulation () {}

    public void newApple(Random rng, Session gs) {
        int idx;
        while(true) {
            idx = rng.nextInt(0, gs.tm.getArrayLen());
            int tile = gs.tm.getTile(idx);
            if (tile == TileValue.EMPTY.getVal()) {
                gs.tm.setTile(idx, TileValue.FOOD.getVal());
                gs.applePos=idx;
                break;
            } else {
                continue;
            }
        }
    }

    public void updateGameState(Random rng, Session gs) {
        int headX = gs.snake.getHeadX();
        int headY = gs.snake.getHeadY(); 

        Direction direction=gs.dir;

        if (!gs.inputBuffer.isEmpty()) {
            direction=gs.inputBuffer.get(0);
            gs.inputBuffer.remove(0);
        }
        if (direction==OPPOSINGDIRECTIONS.get(gs.dir)) {
            direction=gs.dir;
        }

        switch (direction) {
            case UP -> headY-=1;
            case DOWN -> headY+=1;
            case LEFT -> headX-=1;
            case RIGHT -> headX+=1;
        }

        int newTile = gs.tm.getTile(headX, headY);

        // snake dies if it touches 
        // itself or the walll
        if ((newTile == TileValue.SNAKE.getVal()) || (newTile == TileValue.WALL.getVal())) {
            gs.gameState=GameState.DEAD;
            return;
        }

        // snake grows if it touches food
        if (newTile == TileValue.FOOD.getVal()) {
            gs.snake.setNewHead(headX, headY, true);
            newApple(rng, gs);
            gs.dir=direction;
        }
        else {
            gs.dir=direction;
            gs.snake.setNewHead(headX, headY, false);
        }
    }

    
}
