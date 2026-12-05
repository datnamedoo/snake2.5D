package com.datnamedoo.www.game;

import java.util.ArrayList;

import com.datnamedoo.www.game.GameConsts.Direction;
import com.datnamedoo.www.game.GameConsts.GameState;
import com.datnamedoo.www.rendering.TileMap;


// A simple POJ object for holding 
// relevant game data
public class Session {
    public Direction dir;
    public SnakeContainer snake;
    public TileMap tm;
    public int applePos;
    public GameState gameState;
    public ArrayList<Direction> inputBuffer;
    
    public Session (
        Direction dir,
        TileMap tm,
        SnakeContainer snake,
        int applePos,
        GameState state,
        ArrayList<Direction> inputBuffer
    ) {
        this.inputBuffer=inputBuffer;
        this.gameState=state;
        this.dir=dir;
        this.tm=tm;
        this.applePos=applePos;
        this.snake=snake;
    }
}
