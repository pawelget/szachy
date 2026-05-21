package logic;

import logic.Pieces.*;
import java.io.Serializable;
import java.util.Objects;

/**
 * Klasa reprezentująca ruch wykonany na szachownicy.
 * Zawiera informacje o współrzędnych początkowych i końcowych,
 * figurze wykonującej ruch, bicie, typie ruchu (np. promocja, roszada).
 */
public class Move implements Serializable {
    public int startX, startY, endX, endY;
    public Piece movedPiece;
    public Piece capturedPiece;
    public MoveType type;

    /**
     * Tworzy pełen ruch z podaniem typu (np. promocja, roszada).
     *
     * @param startX współrzędna początkowa X
     * @param startY współrzędna początkowa Y
     * @param endX współrzędna końcowa X
     * @param endY współrzędna końcowa Y
     * @param movedPiece figura wykonująca ruch
     * @param capturedPiece figura zbita (lub null)
     * @param type typ ruchu
     */
    public Move(int startX, int startY, int endX, int endY, Piece movedPiece, Piece capturedPiece, MoveType type) {
        this.startX = startX;
        this.startY = startY;
        this.endX = endX;
        this.endY = endY;
        this.movedPiece = movedPiece;
        this.capturedPiece = capturedPiece;
        this.type = type;
    }

    // dla zwykłych ruchów (NORMAL)
    /**
     * Tworzy zwykły ruch (bez specjalnego typu).
     *
     * @param startX współrzędna początkowa X
     * @param startY współrzędna początkowa Y
     * @param endX współrzędna końcowa X
     * @param endY współrzędna końcowa Y
     * @param movedPiece figura wykonująca ruch
     * @param capturedPiece figura zbita (lub null)
     */
    public Move(int startX, int startY, int endX, int endY, Piece movedPiece, Piece capturedPiece) {
        this(startX, startY, endX, endY, movedPiece, capturedPiece, MoveType.NORMAL);
    }

    private boolean isCapture(){return capturedPiece != null;}
    private boolean isCastling(){return type == MoveType.CASTLING;}
    private boolean isEnPassant(){return type == MoveType.EN_PASSANT;}
    private boolean isPawnPromoted(){return type == MoveType.PROMOTION;}

    /**
     * Zwraca opis ruchu w notacji tekstowej (do logów).
     *
     * @return opisowy string zawierający informacje o ruchu
     */
    @Override
    public String toString() {
        String notation = Board.toChessNotation(endX, endY);
        if (isPawnPromoted() && movedPiece instanceof Pawn pawn) {
            return movedPiece + " promotes" +
                    (pawn.promotionSignature != null ? " to " + pawn.promotionSignature : "") +
                    " at " + notation +
                    (isCapture() ? " and captures " + capturedPiece : "");

        } else if(isEnPassant()){
            return movedPiece + " enpassants " + capturedPiece + " at " + notation;

        } else if (isCapture()) {
            return movedPiece + " captures " + capturedPiece;

        } else if(isCastling()) {
            if (endY == startY + 2) {//na prawo krótka
                return movedPiece + " short castles";
            }
            if (endY == startY - 2) {//na lewo długa
                return movedPiece + " long castles";
            }
        }

        return movedPiece + " moves to " + notation;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Move move)) return false;
        return startX == move.startX && startY == move.startY && endX == move.endX && endY == move.endY && Objects.equals(movedPiece, move.movedPiece) && Objects.equals(capturedPiece, move.capturedPiece);
    }

    @Override
    public int hashCode() {
        return Objects.hash(startX, startY, endX, endY, movedPiece, capturedPiece);
    }
}
