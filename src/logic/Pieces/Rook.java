package logic.Pieces;

import logic.Board;
import logic.ChessColor;
import logic.Move;

import java.io.Serializable;
import java.util.List;

public class Rook extends Piece implements Serializable {

    public Rook(){
        super();
        this.value = 5;
    }

    public Rook(int PositionX, int PositionY, ChessColor color) {
        super(PositionX, PositionY, color);
        this.value = 5;
        this.signature = (color == ChessColor.WHITE) ? 'R' : 'r';
    }

    @Override
    public List<Move> getPossibleMoves(Board board) {
        // poziome i pionowe ruchy
        int[] dx = {1, -1, 0, 0};
        int[] dy = {0, 0, 1, -1};
        return getLinearMoves(dx, dy, board);
    }
}
