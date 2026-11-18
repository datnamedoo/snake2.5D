package com.datnamedoo.www;

import com.datnamedoo.www.game.Game;
import com.datnamedoo.www.signaling.GameSignals;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.input.KeyEvent;

public class PrimaryController {
    private Game game;


    @FXML
    private Canvas gameView;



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


        gameView.setOnKeyPressed((KeyEvent e) -> {
            GameSignals.UserInput.emit(e);
        });
            

    }
}
