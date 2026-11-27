
package com.gridduel;

import java.io.Serializable;
import java.time.LocalDateTime;

public class GameRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    private String playerX;
    private String playerO;
    private String result;
    private LocalDateTime playedAt;

    public GameRecord(String playerX, String playerO, String result) {

        this.playerX = playerX;
        this.playerO = playerO;
        this.result = result;
        this.playedAt = LocalDateTime.now();
    }

    public String getPlayerX() {
        return playerX;
    }

    public String getPlayerO() {
        return playerO;
    }

    public String getResult() {
        return result;
    }

    public LocalDateTime getPlayedAt() {
        return playedAt;
    }

    @Override
    public String toString() {
        return "Player X: " + playerX
                + ", Player O: " + playerO
                + ", Result: " + result
                + ", Played At: " + playedAt;
    }
}
