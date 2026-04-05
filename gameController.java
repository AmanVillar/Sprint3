package solitaire;

import javax.swing.Timer;

public class gameController {
    private AbstractGame   game;
    private gameListener   listener;
    private int            boardSize  = 7;
    private BoardType      boardType  = BoardType.ENGLISH;
    private gameMode       gameMode   = solitaire.gameMode.MANUAL;
    //autoplay timer
    private static final int AUTOPLAY_DELAY = 400;
    private Timer autoplayTimer;

    public gameController() {
        game = new ManualGame(boardSize, boardType);
        game.newGame();
    }

    public void setListener(gameListener listener) {
        this.listener = listener;
        game.setListener(listener);
    }

    public void setBoardSize(int size) { 
    	this.boardSize = size; 
    	}
    public void setBoardType(BoardType t) { 
    	this.boardType = t; 
    	}
    public void setGameMode(gameMode m) { 
    	this.gameMode  = m;
    	}
    //new game with current settings and records
    public void newGame() {
        stopAutoplay();
        if (gameMode == gameMode.AUTOPLAY) {
            game = new AutoplayGame(boardSize, boardType);
        } else {
            game = new ManualGame(boardSize, boardType);
        }
        game.setListener(listener);
        game.newGame();
    }

    public void handleCellClick(int row, int col) {
        if (gameMode == gameMode.MANUAL) {
            game.makeMove(row, col);
        }
    }
    //randomizes the board state
    public void randomise() {
        if (!game.isGameOver()) game.randomise();
    }
    //starts autoplay
    public void startAutoplay() {
        if (autoplayTimer != null && autoplayTimer.isRunning()) return;
        autoplayTimer = new Timer(AUTOPLAY_DELAY, e -> {
            if (game.isGameOver()) {
                stopAutoplay();
                return;
            }
            game.makeMove(0, 0);   
        });
        autoplayTimer.start();
    }
    //stops autoplay 
    public void stopAutoplay() {
        if (autoplayTimer != null) autoplayTimer.stop();
    }

    public Board getBoard() {
    	return game.getBoard(); 
    	}
    public int getBoardSize() { 
    	return boardSize; 
    	}
    public BoardType getBoardType() { 
    	return boardType; 
    	}
    public gameMode getGameMode() { 
    	return gameMode; 
    	}
    public boolean hasSelection() { 
    	return game.hasSelection(); 
    	}
    public int getSelectedRow() { 
    	return game.getSelectedRow(); 
    	}
    public int getSelectedCol() { 
    	return game.getSelectedCol(); 
    	}
    public boolean isGameOver() { 
    	return game.isGameOver(); 
    	}
}
