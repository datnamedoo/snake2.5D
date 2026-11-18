package com.datnamedoo.www.game;

import java.awt.Color;
import java.nio.IntBuffer;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import com.datnamedoo.www.TileMap;
import com.datnamedoo.www.game.GameConsts.Direction;
import com.datnamedoo.www.game.GameConsts.TileValue;
import com.datnamedoo.www.rendering.Renderer2D;
import com.datnamedoo.www.signaling.GameSignals;

import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.PixelBuffer;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.WritableImage;
import javafx.scene.input.KeyEvent;

public class Game {
    private Random rng = new Random();
    private float updateINterval = 2.1f;
    private SnakeContainer gs;
    private int applePos;
    private Direction dir = Direction.RIGHT;
    private Direction newDir = dir;


    


    private Renderer2D renderer2D;
    private Canvas gameView;
    private TileMap tm;
    private final int[] ColorAtlas = {Color.gray.getRGB(), Color.green.getRGB(), Color.red.getRGB()};
    private final int BGColor = Color.black.getRGB();


    private GraphicsContext gc;
    private int[] pixelArray;
    private IntBuffer buffer;
    private PixelFormat<IntBuffer> format;
    private PixelBuffer<IntBuffer> pb;
    private WritableImage image;


    // used for preventing player from moving
    // in opposing directions
    private final Map<Direction, Direction> OpposingDirection = new HashMap<Direction, Direction>() {{
        put(Direction.DOWN, Direction.UP);
        put(Direction.UP, Direction.DOWN);
        put(Direction.LEFT, Direction.RIGHT);
        put(Direction.RIGHT, Direction.LEFT);
    }};



    public Game(Canvas gameView, int tmWidth, int tmHeight) {
        
        this.gameView = gameView;
        GameSignals.UserInput.connect((KeyEvent e) -> {
            handleInput(e);
        });
        init(tmWidth, tmHeight);

    }

    private void init(int tmWidth,int tmHeight) {
        this.tm = new TileMap(tmHeight, tmWidth);
        this.gs = new SnakeContainer(tmHeight, tmWidth, 9, 2, 3);
        // initialize snake segments with a capacity
        // equal to the area of the tileMap
        this.renderer2D = new Renderer2D(
                                        (int)gameView.getWidth(), 
                                        (int)gameView.getHeight(), 
                                        tmWidth, 
                                        tmHeight,
                                        ColorAtlas
                                        );

        // setup init buffer, create tileMap layout, and 
        // draw the background for the buffer
        createInitialBuffer();  

        tm.setAllTile(TileValue.EMPTY.getVal());
        renderer2D.fillBackground(pixelArray, BGColor);
        spawnApple(rng);


    }



    // main loop for game
    public void mainLoop() {
        // deltaTime variable for frame times
        // updateCounter is compared to updateInterval to 
        // determine when to update game state
        // rendering pipeline is ran every frame
        float deltaTime = 0.0f;
        AnimationTimer loop = new AnimationTimer() {
            float updateCounter = 0.0f;

            @Override
            public void handle(long now) {
                if (updateCounter>=updateINterval) {
                    if (newDir!=dir) changeDir(newDir);
                    updateGameState(dir, rng);
                    refreshTileMap(tm);
                    renderer2D.renderTileMap(tm, pixelArray);
                    drawToCanvas();

                    updateCounter=0;
        
                }
                else { updateCounter+=now*0.0000000000001;    }
            }
            
        };

        loop.start();

    }
   // updates the snakes head pos
    // based on input and growth status
    private void updateGameState(Direction direction, Random rng) {
        int headX = gs.getHeadX();
        int headY = gs.getHeadY(); 

        switch (direction) {
            case UP -> headY-=1;
            case DOWN -> headY+=1;
            case LEFT -> headX-=1;
            case RIGHT -> headX+=1;
        }

        int newTile = tm.getTile(headX, headY);

        // snake dies if it touches 
        // itself or the walll
        if ((newTile == TileValue.SNAKE.getVal()) || (newTile == TileValue.WALL.getVal())) {
            System.out.println("Dead: " + gs.getSnakeLength());
            return;
        }

        // snake grows if it touches food
        if (newTile == TileValue.FOOD.getVal()) {
            gs.setNewHead(headX, headY, true);
            spawnApple(rng);
        }
        else {
            gs.setNewHead(headX, headY, false);
        }


    }



    // changes the direction the snake is moving in
    // checks to ensure it doesn't move in opposing 
    // directions
    private void changeDir(Direction newDir) {
        if (newDir!=OpposingDirection.get(dir)) {
            dir=newDir;
        }
    }

    // dumb function for spawning apples
    // just generates a random position and 
    // checks if the chosen positino is occupied
    // TODO tm is not current, use better check for food location
    private void spawnApple(Random rng) {
        int idx;
        while(true) {
            idx = rng.nextInt(0, tm.getArrayLen());
            int tile = tm.getTile(idx);
            if (tile == TileValue.SNAKE.getVal()) {
                continue;
            } else {
                tm.setTile(idx, TileValue.FOOD.getVal());
                applePos=idx;
                break;
            }
        }
    }




    // RENDERING CONTROL


    // function for creating and establishing 
    // all the elements needed to render 
    // an int buffer to a javaFX Canvas
    private void createInitialBuffer() {

    gc = gameView.getGraphicsContext2D();
    pixelArray = new int[(int) (gameView.getHeight()*gameView.getWidth())] ;
    buffer = IntBuffer.wrap(pixelArray);
    format = PixelFormat.getIntArgbPreInstance();
    pb = new PixelBuffer<IntBuffer>((int) gameView.getWidth(), (int) gameView.getHeight(), buffer, format);
    image = new WritableImage(pb);

    }

    // just tells javaFX to display our 
    // frame buffer
    private void drawToCanvas() {
        pb.updateBuffer(e -> {return  null;});
        gc.drawImage(image, 0, 0, gameView.getWidth(), gameView.getHeight());
    }


    // TILEMAP CONTROL

    // clears tm and adds active snake positions
    private void refreshTileMap(TileMap tm) {
        tm.setAllTile(TileValue.EMPTY.getVal());
        int[] snakeSegments = gs.getSnakeSegments();
        for (int i : snakeSegments) {
            tm.setTile(i, TileValue.SNAKE.getVal());
        }        
        tm.setTile(applePos, TileValue.FOOD.getVal());
    }



    // INPUT CONTROL


    // processing incoming input
    private void handleInput(KeyEvent userInput) {

        switch (userInput.getCode()) {
            case D -> newDir = Direction.RIGHT;
            case S -> newDir = Direction.DOWN;
            case A -> newDir = Direction.LEFT;
            case W -> newDir = Direction.UP;
            default -> newDir = dir ;
        }

        // add dir to queue 
        // clear queue if queue grows to big
    }






}
