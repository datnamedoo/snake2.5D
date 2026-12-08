package com.datnamedoo.www;

import com.datnamedoo.www.game.Game;
import com.datnamedoo.www.signaling.GameSignals;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.text.Text;


public class PrimaryController {
    @FXML
    private Text scoreText;

    @FXML
    private HBox rootContainer;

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
        if (gameView.getWidth() > 0 && secondaryView.getWidth() > 0) {
            game = new Game(gameView, secondaryView, 32, 32);
            game.start();
        }


        gameView.setOnKeyPressed((KeyEvent e) -> {
            GameSignals.UserInput.emit(e);
        });
            

    }
}
