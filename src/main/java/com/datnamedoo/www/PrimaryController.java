package com.datnamedoo.www;

import com.datnamedoo.www.game.Game;
import com.datnamedoo.www.signaling.GameSignals;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;

public class PrimaryController {


    @FXML
    private Canvas gameView;

    @FXML 
    private Canvas secondaryView;

    @FXML 
    private StackPane gameContainer;

    private Game game;



    @FXML
    private void initialize() {

        gameView.setFocusTraversable(true);

        Platform.runLater(() -> {
        gameView.requestFocus();
        });

        // once gameView is loaded, initlaize game and call mainloop()
        if (gameView.getWidth() > 0) {
            game = new Game(gameView, 32, 32);
            game.mainLoop();
        }

        if (secondaryView.getWidth() > 0) {
            System.out.println("aasdasd");
            GraphicsContext gc = secondaryView.getGraphicsContext2D();
            gc.setFill(Paint.valueOf("#660a0a"));;
            gc.fill();
        }


        gameView.setOnKeyPressed((KeyEvent e) -> {
            GameSignals.UserInput.emit(e);
        });
            

    }
}
