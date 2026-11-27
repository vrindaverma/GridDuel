
package com.gridduel;

public class Game {

    // Board positions
    private char[] board = new char[9];

    // Current player
    private char currentPlayer = 'X';

    // Game status
    private boolean gameOver = false;

    // Constructor
    public Game() {
        resetGame();
    }

    // Make a move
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

    // Switch player
    private void switchPlayer() {

        currentPlayer =
            (currentPlayer == 'X') ? 'O' : 'X';
    }

    // Check winner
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

            if (board[p[0]] != '\0' &&
                board[p[0]] == board[p[1]] &&
                board[p[1]] == board[p[2]]) {

                return true;
            }
        }

        return false;
    }

    // Check draw
    public boolean isDraw() {

        for (char cell : board) {

            if (cell == '\0') {
                return false;
            }
        }

        return !checkWinner();
    }

    // Get current player
    public char getCurrentPlayer() {
        return currentPlayer;
    }

    // Get board
    public char[] getBoard() {
        return board.clone();
    }

    // Check game status
    public boolean isGameOver() {
        return gameOver;
    }

    // Reset game
    public void resetGame() {

        for (int i = 0; i < 9; i++) {
            board[i] = '\0';
        }

        currentPlayer = 'X';
        gameOver = false;
    }
}
