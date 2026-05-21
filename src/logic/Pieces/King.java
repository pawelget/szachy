package logic.Pieces;

import logic.*;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class King extends Piece implements Serializable {

    public King() {
        super();
    }

    public King(int PositionX, int PositionY, ChessColor color) {
        super(PositionX, PositionY, color);
        this.signature = (color == ChessColor.WHITE) ? 'K' : 'k';
    }

    @Override
    public List<Move> getPossibleMoves(Board board) {
        List<Move> moves = new ArrayList<Move>();
        int[] dx = {-1, -1, -1, 0, 0, 1, 1, 1};
        int[] dy = {-1, 0, 1, -1, 1, -1, 0, 1};
        moves = getSingleStepMoves(dx,dy,board);
        //dodanie krótkiej roszady
        if(canCastle(color,true,board)){
            moves.add(new Move(this.PositionX, this.PositionY, this.PositionX, this.PositionY + 2, this, null, MoveType.CASTLING));
        }
        //dodanie długiej roszady
        if(canCastle(color,false,board)){
            moves.add(new Move(this.PositionX, this.PositionY, this.PositionX, this.PositionY - 2, this, null,MoveType.CASTLING));
        }

        return moves;
    }

    // Metoda canCastle sprawdzająca możliwość wykonania roszady
    public boolean canCastle(ChessColor color, boolean isShortCastle, Board board) {
        int kingX = board.findKing(color).getPositionX();
        int kingY = board.findKing(color).getPositionY();
        int rookX, rookY;

        // Ustalamy pozycję wieży w zależności od typu roszady
        if (isShortCastle) {
            rookX = kingX; // Wieża w rogu planszy po prawej stronie
            rookY = 7;
        } else {
            rookX = kingX; // Wieża w rogu planszy po lewej stronie
            rookY = 0;
        }

        if (kingX < 0 || kingX >= 8 || kingY < 0 || kingY >= 8 ||
                rookX < 0 || rookX >= 8 || rookY < 0 || rookY >= 8) {
            return false;
        }

        // Sprawdzenie czy król i wieża się nie ruszały
        if (hasMoved || board.getPiece(rookX, rookY) == null || board.getPiece(rookX, rookY).hasMoved) {
            return false;
        }

        // Sprawdzenie czy pola pomiędzy królem a wieżą są puste
        int step = (isShortCastle) ? 1 : -1;
        for (int i = kingY + step; i != rookY; i += step) {
            if (board.getPiece(kingX, i) != null) {
                return false;
            }
        }

        // Sprawdzenie czy król nie jest aktualnie w szachu
        if (board.isKingInCheck(board,color)) {
            return false;
        }

        // Sprawdzenie czy król nie przechodzi przez pole atakowane
        for (int i = kingY + step; i != rookY; i += step) {
            if (board.isMoveLeavingKingInCheck(new Move(kingX, kingY, kingX, i, this, null), color)) {
                return false;
            }
        }

        // Sprawdzenie czy król nie będzie w szachu po roszadzie
        if (board.isMoveLeavingKingInCheck(new Move(kingX, kingY, kingX, kingY + 2*step, this, null), color)) {
            return false;
        }

        return true;
    }
}

