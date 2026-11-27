
package com.gridduel;

public class Game {

    private char[] board = new char[9];
    private char currentPlayer = 'X';
    private boolean gameOver = false;

    public Game() {
        resetGame();
    }

    public boolean makeMove(int position) {

        if (position < 0 || position >= 9) {
            return false;
        }

        if (gameOver || board[position] != '\0') {
            return false;
        }

        board[position] = currentPlayer;

        if (checkWinner() || isDraw()) {
            gameOver = true;
        } else {
            switchPlayer();
        }

        return true;
    }

    private void switchPlayer() {
        currentPlayer = (currentPlayer == 'X') ? 'O' : 'X';
    }

    public boolean checkWinner() {

        int[][] winningPositions = {
            {0, 1, 2},
            {3, 4, 5},
            {6, 7, 8},
            {0, 3, 6},
            {1, 4, 7},
            {2, 5, 8},
            {0, 4, 8},
            {2, 4, 6}
        };

        for (int[] p : winningPositions) {

            if (board[p[0]] != '\0'
                    && board[p[0]] == board[p[1]]
                    && board[p[1]] == board[p[2]]) {

                return true;
            }
        }

        return false;
    }

    public boolean isDraw() {

        for (char cell : board) {

            if (cell == '\0') {
                return false;
            }
        }

        return !checkWinner();
    }

    public char getCurrentPlayer() {
        return currentPlayer;
    }

    public char[] getBoard() {
        return board.clone();
    }

    public boolean isGameOver() {
        return gameOver;
    }

    // Reset game with X as the default starting player
    public void resetGame() {
        resetGame('X');
    }

    // Reset game with the specified starting player
    public void resetGame(char startingPlayer) {

        if (startingPlayer != 'X' && startingPlayer != 'O') {
            startingPlayer = 'X';
        }

        for (int i = 0; i < 9; i++) {
            board[i] = '\0';
        }

        currentPlayer = startingPlayer;
        gameOver = false;
    }
}
