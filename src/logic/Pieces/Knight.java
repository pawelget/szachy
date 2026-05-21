package logic.Pieces;

import logic.Board;
import logic.ChessColor;
import logic.Move;

import java.io.Serializable;
import java.util.List;

public class Knight extends Piece implements Serializable {

    // konstruktor do JSON'a
    public Knight() {
        super();
        this.value = 3;
    }

    public Knight(int PositionX, int PositionY, ChessColor color) {
        super(PositionX, PositionY, color);
        this.value = 3;
        this.signature = (color == ChessColor.WHITE) ? 'N' : 'n';
    }

    @Override
    public List<Move> getPossibleMoves(Board board) {
        int[] dx = {-2, -2, -1, -1, 1, 1, 2, 2};
        int[] dy = {-1, 1, -2, 2, -2, 2, -1, 1};
        return getSingleStepMoves(dx, dy, board);
    }
}
