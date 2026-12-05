package com.datnamedoo.www.game;

import java.awt.Color;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import com.datnamedoo.www.game.GameConsts.Direction;
import com.datnamedoo.www.game.GameConsts.GameState;
import com.datnamedoo.www.game.GameConsts.TileValue;

import com.datnamedoo.www.rendering.RayData.RaycasterConfig;
import com.datnamedoo.www.rendering.Renderer2D;
import com.datnamedoo.www.rendering.Renderer3D;
import com.datnamedoo.www.rendering.Texture;
import com.datnamedoo.www.rendering.TileMap;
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

    // how often we wait to update the game
    private float updateInterval = 0.01f;
    private final double TIMECORRECTION = 0.000000000000001;
    // just a counter for when to update snake position
    // it is reset every time it reaches or exceeds the updateInterval
    private float tickTimer = 0.0f;


    // a simple POJ object for containing game data
    private Session gs;
    private Simulation sim;
    


    public Map<Direction, Double> AngleFromDir = Map.of(Direction.UP, 270.0, Direction.DOWN, 90.0,
                                                       Direction.LEFT, 180.0, Direction.RIGHT, 0.0
    );


    // loop the frame updates via an AnimationTimer
    // could also be down with any other type of loop
    private AnimationTimer loop = new AnimationTimer() {
        @Override
        public void handle(long now) {
            newFrameUpdate(now);
        }
    };
    private Renderer3D r3D;
    private Renderer2D r2D;
    private Canvas gameView;
    private Canvas secondaryView;
    private final int[] ColorAtlas = {
        Color.decode("#1f1b1b").getRGB(), 
        Color.decode("#239923").getRGB(), 
        Color.decode("#a70808").getRGB(), 
        Color.decode("#81561e").getRGB()};
    private final int BGColor = Color.black.getRGB();
    
    private PixelFormat<IntBuffer> pixelFormat = PixelFormat.getIntArgbPreInstance();

    private GraphicsContext secondaryGC;
    private int[] secondaryPixelArray;
    private IntBuffer secondaryBuffer;
    private PixelBuffer<IntBuffer> secondarypb;
    private WritableImage secondaryImage;

    private GraphicsContext gameGC;
    private int[] gamePixelArray;
    private IntBuffer gameBuffer;
    private PixelBuffer<IntBuffer> gamepb;
    private WritableImage gameImage;




    public Game(Canvas gameView, Canvas secondaryView, int tmWidth, int tmHeight) {
        
        this.gameView = gameView;
        this.secondaryView=secondaryView;
        GameSignals.UserInput.connect((KeyEvent e) -> {
            handleInput(e);
        });
        init(tmWidth, tmHeight);

    }

    private void init(int tmWidth,int tmHeight) {

        // instances a new game Sesssion
        this.gs= new Session(
            Direction.RIGHT, 
            new TileMap(tmHeight, tmWidth), 
            new SnakeContainer(tmWidth, tmHeight, tmWidth/3, tmHeight/3, 3), 
            0, 
            GameState.ALIVE2D, 
            new ArrayList<>());

        // instances a new Simulation object for game logic
        this.sim=new Simulation();


        // loads textures and intializes 
        // both renderers
        ArrayList<Texture> textures = Textures.loadFromFilePath("src/main/resources/com/datnamedoo/www/textures");
        this.r2D = new Renderer2D(
                                        (int)gameView.getWidth(), 
                                        (int)gameView.getHeight(), 
                                        tmWidth, 
                                        tmHeight,
                                        ColorAtlas
                                        );
        this.r3D = new Renderer3D(gs.tm, textures);

        // setup init buffer, create tileMap layout, and 
        // draw the background for the buffer
        createInitialBuffer();  

        //  
        gs.tm.setAllTile(TileValue.EMPTY.getVal());
        r2D.fillBackground(gamePixelArray, BGColor);
    }

    // literally just tells the game loop to begin
    public void start() {
        sim.newApple(rng, gs);
        loop.start();
    }

    // stops game loop
    // re-initializes all variables, then calls mainloop()
    public void restartGame() {
        loop.stop();
        init(gs.tm.getWidth(), gs.tm.getHeight());
        start();
    }

    // TODO Implement Pause
    public void pauseGame() {

    }



        // updateCounter is compared to updateInterval to 
        // determine when to update game state
        // rendering pipeline is ran every frame
    private void newFrameUpdate(double now) {
                if (tickTimer>=updateInterval) {
                    sim.updateGameState(rng, gs);
                    refreshTileMap(gs.tm);
                    tickTimer=0;
                    }   
                else {tickTimer+=now*TIMECORRECTION;    }
                    // just chooses what renders to the primary
                    // and secondary view 
                    switch (gs.gameState) {
                        case ALIVE2D -> {regularRenderCycle(gamePixelArray); raycastRenderCycle(secondaryPixelArray);}
                        case ALIVE3D -> {raycastRenderCycle(gamePixelArray); regularRenderCycle(secondaryPixelArray);}
                        case DEAD -> System.out.println("Add Death Screen");
                        case PAUSED -> System.out.println("Add Pause");
                        default -> throw new IllegalArgumentException("Unexpected value: " + gs.gameState);         
                    }
                    drawToCanvas();   
    }


    // sequence for rayasted rendering
    private void raycastRenderCycle(int[] pixelArray) {
        r3D.fillBackground(Color.gray.getRGB(), BGColor, pixelArray);
        gs.tm.setTile(gs.snake .getHeadX(), gs.snake.getHeadY(), TileValue.EMPTY.getVal());
        int headX=(gs.snake.getHeadX()*64)+32;
        int headY=(gs.snake.getHeadY()*64)+32;
        r3D.generateFrame(new RaycasterConfig(headX, headY, AngleFromDir.get(gs.dir) , gs.tm), pixelArray);
        gs.tm.setTile(gs.snake.getHeadX(), gs.snake.getHeadY(), TileValue.SNAKE.getVal());
        return;
    }


    // sequence for 2D rendering
    private void regularRenderCycle(int[] pixelArray) {
        r2D.fillBackground(pixelArray, BGColor);
        r2D.renderTileMap(gs.tm, pixelArray);
        return;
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
    gamepb = new PixelBuffer<IntBuffer>((int) gameView.getWidth(), (int) gameView.getHeight(), gameBuffer, pixelFormat);
    gameImage = new WritableImage(gamepb);

    secondaryPixelArray = new int[(int) (gameView.getHeight()*gameView.getWidth())];
    secondaryBuffer = IntBuffer.wrap(secondaryPixelArray);
    secondarypb = new PixelBuffer<IntBuffer>((int) gameView.getWidth(), (int) gameView.getHeight(), secondaryBuffer, pixelFormat);
    secondaryImage = new WritableImage(secondarypb);

    }


    // function for flipping rendering state
    private GameState flipRenderer(GameState state) {
    if (state == GameState.ALIVE2D) {return GameState.ALIVE3D;}
    else {return GameState.ALIVE2D;}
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
        int[] snakeSegments = gs.snake.getSnakeSegments();
        for (int i : snakeSegments) {
            tm.setTile(i, TileValue.SNAKE.getVal());
        }        
        tm.setTile(gs.applePos, TileValue.FOOD.getVal());
        tm.setBorder(TileValue.WALL.getVal());
    }



    // INPUT CONTROL

    private void bufferInsert(Direction direction) {
        if (gs.inputBuffer.size() > 3) {
            gs.inputBuffer.set(2, direction);
        }
        else {gs.inputBuffer.add(direction);}
    }


    // processing incoming input
    private void handleInput(KeyEvent userInput) {

        switch (userInput.getCode()) {
            case D -> {bufferInsert(Direction.RIGHT);}
            case S -> {bufferInsert(Direction.DOWN);}
            case A -> {bufferInsert(Direction.LEFT);}
            case W -> {bufferInsert(Direction.UP);}
            case G -> gs.gameState = flipRenderer(gs.gameState);
            case R -> restartGame();
            default -> System.out.printf("Key: %s", userInput.getCharacter());
        }

        // add dir to queue 
        // clear queue if queue grows to big
    }






}
