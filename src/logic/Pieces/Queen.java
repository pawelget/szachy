package logic.Pieces;

import logic.Board;
import logic.ChessColor;
import logic.Move;

import java.io.Serializable;
import java.util.List;

public class Queen extends Piece implements Serializable {

    public Queen() {
        super();
        this.value = 9;
    }

    public Queen(int PositionX, int PositionY, ChessColor color) {
        super(PositionX, PositionY, color);
        this.value = 9;
        this.signature = (color == ChessColor.WHITE) ? 'Q' : 'q';
    }

    @Override
    public List<Move> getPossibleMoves(Board board) {
//        List<logic.Move> moves = new ArrayList<>();
        // po liniach i po przekątnych
        int[] dx = {1, -1, 0, 0, 1, 1, -1, -1};
        int[] dy = {0, 0, 1, -1, 1, -1, 1, -1};
        return getLinearMoves(dx, dy, board);
    }
}
