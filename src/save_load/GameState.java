package save_load;

import java.util.List;

import logic.*;


public record GameState(
        Board board,
        ChessTimer timer,
        List<Move> moveHistory,
        ChessColor currentPlayerColor,
        GameMode gameMode,
        GameType gameType,
        boolean gameOver,
        int fiftyMoveCounter
) {

    @Override
    public String toString() {
        return "save_load.GameState{" +
                "board=" + board +
                ", timer=" + timer +
                ", gameMode=" + gameMode +
                ", gameType=" + gameType +
                ", moveHistory=" + moveHistory +
                ", currentPlayerColor=" + currentPlayerColor +
                ", gameOver=" + gameOver +
                ", fiftyMoveCounter=" + fiftyMoveCounter +
                '}';
    }
}
