package logic.Pieces;

import logic.Board;
import logic.ChessColor;
import logic.Move;
import logic.MoveType;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Pawn extends Piece implements Serializable {
    public Character promotionSignature = null;    // 'q', 'r', 'b', 'n'

    public Pawn(){
        super();
        this.value = 1;
    }

    public Pawn(int PositionX, int PositionY, ChessColor color) {
        super(PositionX, PositionY, color);
        this.signature = (color == ChessColor.WHITE) ? 'P' : 'p';
        this.value = 1;
    }

    public void setPromotionSignature(Character promotionSignature) {
        switch (Character.toLowerCase(promotionSignature)) {
            case 'r':
            case 'b':
            case 'n':
                this.promotionSignature = Character.toLowerCase(promotionSignature);
                break;
            default:
                this.promotionSignature = 'q';
        }
    }

    @Override
    public List<Move> getPossibleMoves(Board board) {
        List<Move> moves = new ArrayList<>();
        int dir = (color == ChessColor.WHITE) ? -1 : 1; //określa czy ma iść w góre czy w dół
        int x = this.getPositionX();
        int y = this.getPositionY();

        int promotionRow = (color.equals(ChessColor.WHITE) ? 0 : 7);

        // Ruch o jedno pole do przodu
        if (board.isEmpty(x + dir, y)) {
            if (x+dir == promotionRow){
                moves.add(new Move(x, y, x + dir, y, this, null, MoveType.PROMOTION));
            } else {
                moves.add(new Move(x, y, x + dir, y, this, null));
            }

            // Ruch o dwa pola z pozycji startowej
            int startRow = (color == ChessColor.WHITE) ? 6 : 1;
            if (x == startRow && board.isEmpty(x + 2 * dir, y)) {
                moves.add(new Move(x, y, x + 2 * dir, y, this, null, MoveType.DOUBLE_PAWN_PUSH));
            }
        }

        // Bicie w lewo i w prawo - zwykłe i en passant
        for (int i: new int[]{-1, 1}) {
            int targetX = x + dir;
            int targetY = y + i;

            if (Board.inBounds(targetX, targetY)) {
                Piece captured = board.getPiece(targetX, targetY);
                if (captured != null && board.isEnemy(targetX, targetY, color)) {
                    if (targetX == promotionRow) {
                        moves.add(new Move(x, y, targetX, targetY, this, captured, MoveType.PROMOTION));
                    } else {
                        moves.add(new Move(x, y, targetX, targetY, this, captured));
                    }
                } else if (captured == null) {  // pole puste
                    Move lastMove = board.getLastMove();
                    if (lastMove != null && lastMove.type == MoveType.DOUBLE_PAWN_PUSH && lastMove.endX == x && lastMove.endY == targetY) {
                        captured = lastMove.movedPiece;
                        moves.add(new Move(x, y, targetX, targetY, this, captured, MoveType.EN_PASSANT));
                    }
                }
            }
        }

        return moves;
    }

}