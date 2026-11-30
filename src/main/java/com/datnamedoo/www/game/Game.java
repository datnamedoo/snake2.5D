package com.datnamedoo.www.game;

import java.awt.Color;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import com.datnamedoo.www.TileMap;
import com.datnamedoo.www.game.GameConsts.Direction;
import com.datnamedoo.www.game.GameConsts.GameState;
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
    private float updateINterval = 20.1f;
    private SnakeContainer gs;
    private int applePos;
    private Direction dir;
    private Direction newDir;
    private GameState gameState = GameState.ALIVE2D;
    


    public Map<Direction, Double> AngleFromDir = Map.of(Direction.UP, 270.0, Direction.DOWN, 90.0,
                                                       Direction.LEFT, 180.0, Direction.RIGHT, 0.0
    );


    

    // true == raycast; false == flat renderer;
    private AnimationTimer loop;
    private boolean switchRender = false;
    private Renderer3D r3D;
    private Renderer2D r2D;
    private Canvas gameView;
    private Canvas secondaryView;
    private TileMap tm;
    private final int[] ColorAtlas = {
        Color.decode("#1f1b1b").getRGB(), 
        Color.decode("#239923").getRGB(), 
        Color.decode("#a70808").getRGB(), 
        Color.decode("#81561e").getRGB()};
    private final int BGColor = Color.black.getRGB();


    private GraphicsContext secondaryGC;
    private int[] secondaryPixelArray;
    private IntBuffer secondaryBuffer;
    private PixelFormat<IntBuffer> secondaryFormat;
    private PixelBuffer<IntBuffer> secondarypb;
    private WritableImage secondaryImage;

    private GraphicsContext gameGC;
    private int[] gamePixelArray;
    private IntBuffer gameBuffer;
    private PixelFormat<IntBuffer> gameFormat;
    private PixelBuffer<IntBuffer> gamepb;
    private WritableImage gameImage;


    // used for preventing player from moving
    // in opposing directions
    private final Map<Direction, Direction> OpposingDirection = new HashMap<Direction, Direction>() {{
        put(Direction.DOWN, Direction.UP);
        put(Direction.UP, Direction.DOWN);
        put(Direction.LEFT, Direction.RIGHT);
        put(Direction.RIGHT, Direction.LEFT);
    }};



    public Game(Canvas gameView, Canvas secondaryView, int tmWidth, int tmHeight) {
        
        this.gameView = gameView;
        this.secondaryView=secondaryView;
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

        dir=Direction.RIGHT;
        newDir=dir;

        // setup init buffer, create tileMap layout, and 
        // draw the background for the buffer
        createInitialBuffer();  

        tm.setAllTile(TileValue.EMPTY.getVal());
        r2D.fillBackground(gamePixelArray, BGColor);
        spawnApple(rng);


    }



    // main loop for game
    public void mainLoop() {
        // deltaTime variable for frame times
        // updateCounter is compared to updateInterval to 
        // determine when to update game state
        // rendering pipeline is ran every frame
        float deltaTime = 0.0f;
        loop = new AnimationTimer() {
            float updateCounter = 0.0f;

            @Override
            public void handle(long now) {
                if (updateCounter>=updateINterval) {
                    updateGameState(newDir, rng);
                    newDir=dir;
                    refreshTileMap(tm);
                    updateCounter=0;
                    }   
                else { updateCounter+=now*0.0000000000001;    }



                    // just chooses what renders to the primary
                    // and secondary view 
                    if (switchRender) {
                        raycastRenderCycle(gamePixelArray);
                        regularRenderCycle(secondaryPixelArray);
                        }
                    else {regularRenderCycle(gamePixelArray);
                          raycastRenderCycle(secondaryPixelArray);
                            }
                    drawToCanvas();
        
                
            }
            
        };

        loop.start();

    }

    private void raycastRenderCycle(int[] pixelArray) {
        r3D.fillBackground(Color.gray.getRGB(), BGColor, pixelArray);
        tm.setTile(gs.getHeadX(), gs.getHeadY(), TileValue.EMPTY.getVal());
        int headX=(gs.getHeadX()*64)+32;
        int headY=(gs.getHeadY()*64)+32;
        r3D.generateFrame(new RaycasterConfig(headX, headY, AngleFromDir.get(dir) , tm), pixelArray);
        tm.setTile(gs.getHeadX(), gs.getHeadY(), TileValue.SNAKE.getVal());
        return;
    }

    private void regularRenderCycle(int[] pixelArray) {
        r2D.fillBackground(pixelArray, BGColor);
        r2D.renderTileMap(tm, pixelArray);
        return;
    }
   // updates the snakes head pos
    // based on input and growth status
    private void updateGameState(Direction direction, Random rng) {
        int headX = gs.getHeadX();
        int headY = gs.getHeadY(); 


        if (direction==OpposingDirection.get(dir)) {
            direction=dir;
        }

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
            dir=direction;
        }
        else {
            dir=direction;
            gs.setNewHead(headX, headY, false);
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
    
    secondaryGC = secondaryView.getGraphicsContext2D();
    gameGC = gameView.getGraphicsContext2D();
    gamePixelArray = new int[(int) (gameView.getHeight()*gameView.getWidth())] ;
    gameBuffer = IntBuffer.wrap(gamePixelArray);
    gameFormat = PixelFormat.getIntArgbPreInstance();
    gamepb = new PixelBuffer<IntBuffer>((int) gameView.getWidth(), (int) gameView.getHeight(), gameBuffer, gameFormat);
    gameImage = new WritableImage(gamepb);

    secondaryPixelArray = new int[(int) (gameView.getHeight()*gameView.getWidth())];
    secondaryBuffer = IntBuffer.wrap(secondaryPixelArray);
    secondaryFormat = PixelFormat.getIntArgbPreInstance();
    secondarypb = new PixelBuffer<IntBuffer>((int) gameView.getWidth(), (int) gameView.getHeight(), secondaryBuffer, secondaryFormat);
    secondaryImage = new WritableImage(secondarypb);

    }

    private void restartGame() {
        loop.stop();
        init(tm.getWidth(), tm.getHeight());
        mainLoop();
    }

    // just tells javaFX to display our 
    // frame buffer
    private void drawToCanvas() {
        gamepb.updateBuffer(e -> {return  null;});
        secondarypb.updateBuffer(e -> {return  null;});

        gameGC.drawImage(gameImage, 0, 0, gameView.getWidth(), gameView.getHeight());
        secondaryGC.drawImage(secondaryImage, 0, 0, secondaryView.getWidth(), secondaryView.getHeight());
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
            case R -> restartGame();
            default -> newDir = dir ;
        }

        // add dir to queue 
        // clear queue if queue grows to big
    }






}
