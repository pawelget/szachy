package logic.Pieces;

import java.util.List;
import logic.*;

public class Bishop extends Piece {

    public Bishop(int PositionX, int PositionY, ChessColor color) {
        super(PositionX, PositionY, color);
        this.value =3;
        this.signature = (color == ChessColor.WHITE) ? 'B' : 'b';
    }

    @Override
    public List<Move> getPossibleMoves(Board board) {
        // przekątne
        int[] dx = {1, 1, -1, -1};
        int[] dy = {1, -1, 1, -1};
        return getLinearMoves(dx, dy, board);
    }

}
