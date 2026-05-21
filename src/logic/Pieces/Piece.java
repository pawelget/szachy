package logic.Pieces;

import logic.*;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Klasa abstrakcyjna reprezentująca ogólną figurę szachową.
 * Zapewnia wspólne metody dla ruchów liniowych i jednopolowych.
 */
public abstract class Piece implements Comparable<Piece>, Cloneable, Serializable {

    protected int PositionX, PositionY;
    protected ChessColor color;
    protected int value;
    public char signature;
    public String type = this.getClass().getSimpleName(); // np. Pawn, Knight - do deserializacji
    public boolean hasMoved = false;

    public Piece(){} // do JSON

    /**
     * Konstruktor obiektu klasy Piece
     * @param PositionX początkowa pozycja X
     * @param PositionY początkowa pozycja Y
     * @param color kolor figury
     */
    public Piece(int PositionX, int PositionY, ChessColor color) {
            this.PositionX = PositionX;
            this.PositionY = PositionY;
            this.color = color;
    }

    /**
     * Ustawia nową pozycję figury w obiekcie.
     *
     * @param PositionX pozycja X
     * @param PositionY pozycja Y
     */
    public void setPosition(int PositionX, int PositionY) {
        this.PositionX = PositionX;
        this.PositionY = PositionY;
    }

    public int getPositionX() {
        return PositionX;
    }

    public int getPositionY() {
        return PositionY;
    }

    public ChessColor getColor() {
        return color;
    }

    /**
     * Sprawdza, czy dany ruch jest legalny dla tej figury.
     *
     * @param move  ruch do sprawdzenia
     * @param board aktualna plansza
     * @return true jeśli ruch jest dozwolony
     */
    public boolean isValidMove(Move move, Board board) {
        return getPossibleMoves(board).contains(move);
    }

    // Wspólna metoda dla figur poruszających się po prostych liniach (Rook, Bishop, Queen)
    protected List<Move> getLinearMoves(int[] dx, int[] dy, Board board) {
        List<Move> moves = new ArrayList<>();
        int x = this.getPositionX();
        int y = this.getPositionY();

        for (int direction = 0; direction < dx.length; direction++) {
            int i = 1;
            while (Board.inBounds(x + i * dx[direction], y + i * dy[direction])) {
                int nx = x + i * dx[direction];
                int ny = y + i * dy[direction];

                Piece captured = board.getPiece(nx, ny);

                if (board.isEmpty(nx, ny)) {
                    moves.add(new Move(x, y, nx, ny, this, null));
                } else {
                    if (board.isEnemy(nx, ny, color)) {
                        moves.add(new Move(x, y, nx, ny, this, captured));
                    }
                    break;
                }
                i++;
            }
        }
        return moves;
    }

    // Wspólna metoda dla figur poruszających się po pojedynczych polach (Knight, King)
    protected List<Move> getSingleStepMoves(int[] dx, int[] dy, Board board) {
        List<Move> moves = new ArrayList<>();
        int x = this.getPositionX();
        int y = this.getPositionY();

        for (int i = 0; i < dx.length; i++) {
            int newX = x + dx[i];
            int newY = y + dy[i];

            if (Board.inBounds(newX, newY)) {
                Piece captured = board.getPiece(newX, newY);
                if (board.isEmpty(newX, newY)) {
                    moves.add(new Move(x, y, newX, newY, this, null));
                } else if (board.isEnemy(newX, newY, color)) {
                    moves.add(new Move(x, y, newX, newY, this, captured));
                }
            }
        }
        return moves;
    }

    public abstract List<Move> getPossibleMoves(Board board);

    /**
     * Zwraca wartość punktową figury do obliczeń.
     *
     * @return wartość figury
     */
    public int getValue() {return value;}
    public int compareTo(Piece other) {return this.value - other.value;}

    @Override
    public String toString() {
        String type = this.getClass().getSimpleName(); // np. "Pawn", "Rook"
        String colorStr = (color == ChessColor.WHITE) ? "White" : "Black";
        return colorStr + " " + type + " at " + Board.toChessNotation(PositionX, PositionY);
    }

    /**
     * Tworzy głęboką kopię figury.
     *
     * @return sklonowana figura
     * @throws CloneNotSupportedException jeśli klonowanie się nie powiedzie
     */
    @Override
    public Object clone() throws CloneNotSupportedException {
        return super.clone();
    }

    /**
     * Zwraca nazwę typu figury (np. "Pawn", "Knight").
     *
     * @return typ figury
     */
    public String getType() {
        return this.getClass().getSimpleName();
    }

}