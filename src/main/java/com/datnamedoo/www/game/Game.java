package com.datnamedoo.www.game;

import java.awt.Color;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import com.datnamedoo.www.TileMap;
import com.datnamedoo.www.game.GameConsts.Direction;
import com.datnamedoo.www.game.GameConsts.TileValue;

import com.datnamedoo.www.rendering.RayData.RaycasterConfig;
import com.datnamedoo.www.rendering.Renderer2D;
import com.datnamedoo.www.rendering.Renderer3D;
import com.datnamedoo.www.rendering.Texture;
import com.datnamedoo.www.signaling.GameSignals;

import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.PixelBuffer;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.WritableImage;
import javafx.scene.input.KeyEvent;

public class Game {
    // Random rng used for apple placement
    private Random rng = new Random();
    private float updateINterval = 5.1f;
    private SnakeContainer gs;
    private int applePos;
    private Direction dir = Direction.RIGHT;
    private Direction newDir = dir;


    public Map<Direction, Double> AngleFromDir = Map.of(Direction.UP, 270.0, Direction.DOWN, 90.0,
                                                       Direction.LEFT, 180.0, Direction.RIGHT, 0.0
    );


    

    // true == raycast; false == flat renderer;
    private double angle = 0.0;
    private boolean switchRender = false;
    private Renderer3D r3D;
    private Renderer2D r2D;
    private Canvas gameView;
    private TileMap tm;
    private final int[] ColorAtlas = {Color.gray.getRGB(), Color.green.getRGB(), Color.red.getRGB(), Color.decode("#81561e").getRGB()};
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
        ArrayList<Texture> textures = Textures.loadFromFilePath("src/main/resources/com/datnamedoo/www/textures");
        this.tm = new TileMap(tmHeight, tmWidth);
        this.gs = new SnakeContainer(tmHeight, tmWidth, 9, 2, 3);
        // initialize snake segments with a capacity
        // equal to the area of the tileMap
        this.r2D = new Renderer2D(
                                        (int)gameView.getWidth(), 
                                        (int)gameView.getHeight(), 
                                        tmWidth, 
                                        tmHeight,
                                        ColorAtlas
                                        );
        this.r3D = new Renderer3D(tm, textures);

        // setup init buffer, create tileMap layout, and 
        // draw the background for the buffer
        createInitialBuffer();  

        tm.setAllTile(TileValue.EMPTY.getVal());
        r2D.fillBackground(pixelArray, BGColor);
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
                    if (switchRender) raycastRenderCycle();
                    else regularRenderCycle();
                    drawToCanvas();

                    updateCounter=0;
        
                }
                else { updateCounter+=now*0.0000000000001;    }
            }
            
        };

        loop.start();

    }

    private void raycastRenderCycle() {
        r3D.fillBackground(Color.gray.getRGB(), BGColor, pixelArray);
        tm.setTile(gs.getHeadX(), gs.getHeadY(), TileValue.EMPTY.getVal());
        r3D.generateFrame(new RaycasterConfig((gs.getHeadX()*64), (gs.getHeadY()*64),AngleFromDir.get(dir) , tm), pixelArray);
        tm.setTile(gs.getHeadX(), gs.getHeadY(), TileValue.SNAKE.getVal());

        return;
    }

    private void regularRenderCycle() {
        r2D.fillBackground(pixelArray, BGColor);
        r2D.renderTileMap(tm, pixelArray);
        return;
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
            if (tile == TileValue.EMPTY.getVal()) {
                tm.setTile(idx, TileValue.FOOD.getVal());
                applePos=idx;
                break;
            } else {
                continue;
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
        tm.setBorder(TileValue.WALL.getVal());
    }



    // INPUT CONTROL


    // processing incoming input
    private void handleInput(KeyEvent userInput) {

        switch (userInput.getCode()) {
            case D -> newDir = Direction.RIGHT;
            case S -> newDir = Direction.DOWN;
            case A -> newDir = Direction.LEFT;
            case W -> newDir = Direction.UP;
            case G -> switchRender =! switchRender;
            case Q -> angle+=1.0;
            case E -> angle-=1.0;
            default -> newDir = dir ;
        }

        // add dir to queue 
        // clear queue if queue grows to big
    }






}
