package logic;

import logic.Pieces.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Klasa reprezentująca szachownicę oraz pomocniczo dla klasy Main_Game.Game logikę ruchów.
 * Przechowuje aktualny stan gry, historię ruchów, liczniki i implementuje metody sprawdzające stan szachownicy oraz pozwalające wykonywać ruchy.
 */
public class Board {
    private Piece[][] pieces; // pieces nie moga byc static zeby mozna bylo zapisac do json
    private final List<Move> movesHistory = new ArrayList<>();
    private int fiftyMoveCounter = 0;

    /**
     * Zwraca ostatni wykonany ruch na szachownicy.
     *
     * @return ostatni ruch lub null, jeśli brak ruchów.
     */
    public Move getLastMove() {
        if (movesHistory.isEmpty()) {
            return null;
        }
        return movesHistory.getLast();
    }

    public List<Move> getMovesHistory() {
        return movesHistory;
    }

    public int getFiftyMoveCounter() {
        return fiftyMoveCounter;
    }

    public void setFiftyMoveCounter(int counter){
        this.fiftyMoveCounter = counter;
    }

    public Piece[][] getPieces() {
        return pieces;
    }

    public void setPieces(Piece[][] pieces) {
        this.pieces = pieces;
    }

    /**
     * Inicjalizuje pustą planszę (bez figur).
     * Czyści historię ruchów i licznik 50 ruchów na każdego gracza.
     */
    public void initEmptyBoard() {
        this.pieces = new Piece[8][8];
        this.movesHistory.clear();
        this.fiftyMoveCounter = 0;
    }

    /**
     * Inicjalizuje planszę z domyślnym układem figur do rozpoczęcia gry.
     * Tworzy wszystkie figury i umieszcza je na właściwych pozycjach.
     */
    public void initBoard() {
        fiftyMoveCounter = 0;
        pieces = new Piece[8][8];
        // piony
        for(int i = 0; i<8; i++){
            Pawn blackPawn = new Pawn(1, i, ChessColor.BLACK);
            Pawn whitePawn = new Pawn(6, i, ChessColor.WHITE);
            pieces[1][i] = blackPawn;
            pieces[6][i] = whitePawn;
        }

        // pozostałe czarne figury
        pieces[0][0] = new Rook(0,0, ChessColor.BLACK);
        pieces[0][7] = new Rook(0,7, ChessColor.BLACK);
        pieces[0][2] = new Bishop(0,2, ChessColor.BLACK);
        pieces[0][5] = new Bishop(0,5, ChessColor.BLACK);
        pieces[0][1] = new Knight(0,1, ChessColor.BLACK);
        pieces[0][6] = new Knight(0,6, ChessColor.BLACK);
        pieces[0][3] = new Queen(0,3, ChessColor.BLACK);
        pieces[0][4] = new King(0,4, ChessColor.BLACK);

        // pozostałe białe figury
        pieces[7][0] = new Rook(7,0, ChessColor.WHITE);
        pieces[7][7] = new Rook(7,7, ChessColor.WHITE);
        pieces[7][2] = new Bishop(7,2, ChessColor.WHITE);
        pieces[7][5] = new Bishop(7,5, ChessColor.WHITE);
        pieces[7][1] = new Knight(7,1, ChessColor.WHITE);
        pieces[7][6] = new Knight(7,6, ChessColor.WHITE);
        pieces[7][3] = new Queen(7,3, ChessColor.WHITE);
        pieces[7][4] = new King(7,4, ChessColor.WHITE);
    }

    /**
     * Dodaje wykonany ruch do historii ruchów.
     * @param move Obiekt reprezentujący wykonany ruch.
     */
    public void addMove(Move move) {
        movesHistory.add(move);
    }

    /**
     * Ustawia figurę na określonym polu planszy i aktualizuje jej współrzędne.
     * Może być używana również do usuwania figury (jeśli piece == null).
     * @param x Wiersz (0–7)
     * @param y Kolumna (0–7)
     * @param piece Figura do ustawienia lub null, aby usunąć figurę.
     */
    public void setPiece(int x, int y, Piece piece) {
        if (piece != null)
            piece.setPosition(x, y);    // aktualizacja figury
        pieces[x][y] = piece;   // aktualizacja na planszy
    }

    /**
     * Zwraca figurę znajdującą się na danym polu.
     * @param x Wiersz (0–7)
     * @param y Kolumna (0–7)
     * @return Figura znajdująca się na polu lub null, jeśli pole jest puste.
     */
    public Piece getPiece(int x, int y){
        if (pieces[x][y] == null) return null;
        else{
            return pieces[x][y];
        }
    }

    /**
     * Wykonuje podany ruch na planszy – aktualizuje pozycje figur.
     * Obsługuje roszadę, promocję pionka oraz bicie „en passant”.
     *
     * @param move Obiekt reprezentujący wykonany ruch.
     */
    public void makeMove(Move move) {
        int fromX = move.startX;
        int fromY = move.startY;
        int toX = move.endX;
        int toY = move.endY;
        Piece piece = move.movedPiece;
        boolean hasPawnPromoted = false;

        // usuń zbitą figurę z planszy (en passant)
        if (move.capturedPiece != null) {
            setPiece(move.capturedPiece.getPositionX(), move.capturedPiece.getPositionY(), null);
        }
        // jeżeli ruszyliśmy pionkiem lub coś zbiliśmy to resetujemy licznik
        if(move.movedPiece instanceof Pawn || move.capturedPiece != null) {
            fiftyMoveCounter = 0;
        }
        else {
            fiftyMoveCounter++;
        }
        //przestawienie wieży przy roszadzie
        if(move.type == MoveType.CASTLING){
            if(toY == 6){
                Piece rook = pieces[toX][7];
                pieces[toX][7] = null;
                pieces[toX][5] = rook;
                rook.setPosition(toX, 5);
                rook.hasMoved = true;
            }
            else if (toY == 2) { // długa roszada
                Piece rook = pieces[toX][0];
                pieces[toX][0] = null;
                pieces[toX][3] = rook;
                rook.setPosition(toX, 3);
                rook.hasMoved = true;
            }
        //promocja pionka
        } else if (move.type == MoveType.PROMOTION && piece instanceof Pawn pawn) {
            promotePawn(toX,toY, piece.getColor(), pawn.promotionSignature);
            hasPawnPromoted = true;
            setPiece(fromX,fromY,null);
            addMove(move);
        }

        if(!hasPawnPromoted) {
            // zaktualizuj współrzędne figury
            addMove(move);

            // usuń figurę z aktualnej pozycji
            setPiece(fromX, fromY, null);

            // umieść figurę na nowej pozycji
            setPiece(toX, toY, piece);

            //ustawnienie, że figura się ruszyła (do roszady)
            getPiece(toX, toY).hasMoved = true;
        }
    }

    /**
     * Sprawdza, czy dane pole jest puste.
     * @param x Wiersz (0–7)
     * @param y Kolumna (0–7)
     * @return true jeśli pole mieści się w granicach planszy i jest puste.
     */
    public boolean isEmpty(int x, int y) {
        return inBounds(x, y) && pieces[x][y] == null;
    }

    /**
     * Sprawdza, czy na danym polu znajduje się figura przeciwnika.
     * @param x Wiersz (0–7)
     * @param y Kolumna (0–7)
     * @param myColor Kolor gracza wykonującego sprawdzenie.
     * @return true jeśli na polu jest figura o przeciwnym kolorze.
     */
    public boolean isEnemy(int x, int y, ChessColor myColor) {
        return inBounds(x, y) && pieces[x][y] != null && pieces[x][y].getColor() != myColor;
    }

    /**
     * Sprawdza, czy podane współrzędne znajdują się w obrębie planszy.
     * @param x Wiersz
     * @param y Kolumna
     * @return true jeśli współrzędne są w zakresie 0–7.
     */
    public static boolean inBounds(int x, int y) {
        return x >= 0 && x < 8 && y >= 0 && y < 8;
    }

    /**
     * Zamienia współrzędne planszy (x, y) na notację szachową (np. e4).
     * @param x Wiersz (0–7)
     * @param y Kolumna (0–7)
     * @return Notacja szachowa odpowiadająca danemu polu.
     */
    public static String toChessNotation(int x, int y) {
        return (char)('a' + y) + String.valueOf(8 - x);
    }

    /**
     * Zamienia notację szachową (np. e4) na współrzędne planszy.
     * @param notation Notacja w stylu "e4"
     * @return Tablica intów [x, y] odpowiadająca polu na planszy.
     * @throws IllegalArgumentException jeśli notacja jest niepoprawna lub poza zakresem.
     */
    public static int[] fromChessNotation(String notation) {
        if (notation == null || notation.length() != 2) {
            throw new IllegalArgumentException("Invalid chess notation: " + notation);
        }

        char file = notation.charAt(0); // litera kolumny np. 'e'
        char rank = notation.charAt(1); // cyfra wiersza np. '2'

        int y = file - 'a';              // kolumna: 'a' → 0, 'b' → 1, ..., 'h' → 7
        int x = 8 - Character.getNumericValue(rank);  // wiersz: '8' → 0, '1' → 7

        if (!inBounds(x, y)) {
            throw new IllegalArgumentException("Coordinates out of bounds: " + notation);
        }

        return new int[]{x, y};
    }

    /**
     * Wyświetla tekstową reprezentację planszy w konsoli.
     * Pomocne w debugowaniu i testowaniu.
     */
    public void show() {
        System.out.println(this);
    }

    /**
     * Promuje pionka na inną figurę (hetman, wieża, goniec, skoczek).
     *
     * @param x współrzędna X docelowa
     * @param y współrzędna Y docelowa
     * @param color kolor pionka
     * @param promotionSignature litera określająca wybór figury ('q', 'r', 'b', 'n')
     */
    public void promotePawn(int x, int y, ChessColor color, char promotionSignature) {
        switch (promotionSignature) {
            case 'r':
                setPiece(x, y, new Rook(x,y,color));
                break;
            case 'b':
                setPiece(x, y, new Bishop(x,y,color));
                break;
            case 'n':
                setPiece(x, y, new Knight(x,y,color));
                break;
            default:
                setPiece(x, y, new Queen(x,y,color));
        }
    }

    //Metoda pomocnicza do wykrywania szachowania
    public King findKing(ChessColor color) {
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                Piece foundKing = getPiece(i, j);
                if (foundKing instanceof King && foundKing.getColor() == color) {
                    return (King) foundKing;
                }
            }
        }
        return null;
    }

    /**
     * Sprawdza, czy król danego koloru znajduje się w szachu.
     *
     * @param board stan planszy
     * @param kingColor kolor króla
     * @return true, jeśli król jest w szachu
     */
    public boolean isKingInCheck(Board board, ChessColor kingColor) {
        King king = board.findKing(kingColor);
        if (king == null) return false; //Nie ma króla coś poszło nie tak

        int kingX = king.getPositionX();
        int kingY = king.getPositionY();

        //Sprawdzanie wszytkich figur przeciwnika
        for(int x = 0; x < 8; x++) {
            for(int y = 0; y < 8; y++) {
                Piece enemyPiece = board.getPiece(x, y);
                if(enemyPiece != null && enemyPiece.getColor() != kingColor) {
                    List<Move> enemyMoves = enemyPiece.getPossibleMoves(board);
                    for(Move move : enemyMoves){
                        if(move.endX == kingX && move.endY == kingY){
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    /**
     * Sprawdza, czy po wykonaniu ruchu król będzie nadal w szachu.
     *
     * @param move ruch do sprawdzenia
     * @param color kolor gracza
     * @return true, jeśli król nadal byłby w szachu
     */
    public boolean isMoveLeavingKingInCheck(Move move, ChessColor color) {
        // Zapisz stan planszy
        Piece fromPiece = getPiece(move.startX, move.startY);
        Piece toPiece = getPiece(move.endX, move.endY);

        // Wykonaj ruch "na próbę"
        setPiece(move.endX, move.endY, fromPiece);
        setPiece(move.startX, move.startY, null);

        boolean kingInCheck = isKingInCheck(this, color);

        // Cofnij ruch
        setPiece(move.startX, move.startY, fromPiece);
        setPiece(move.endX, move.endY, toPiece);

        return kingInCheck;
    }
    //Sprawdzanie ruchów w szachu
    public boolean canMove(ChessColor playerColor) {
        for (int x = 0; x < 8; x++) {
            for (int y = 0; y < 8; y++) {
                Piece piece = getPiece(x, y);
                if (piece != null && piece.getColor() == playerColor) {
                    List<Move> moves = piece.getPossibleMoves(this); // wszystkie możliwe ruchy tej figury
                    for (Move move : moves) {
                        if (!isMoveLeavingKingInCheck(move, playerColor)) {
                            // Znaleziono ruch, który nie zostawia króla w szachu
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    /**
     * Sprawdza, czy dana strona znajduje się w sytuacji mata.
     *
     * @param playerColor kolor gracza
     * @return true, jeśli występuje mat
     */
    public boolean isCheckmate(ChessColor playerColor) {
        if (isKingInCheck(this, playerColor)) {
            return !canMove(playerColor); // Król jest w szachu i nie ma ruchów
        }
        return false;
    }

    /**
     * Sprawdza, czy na planszy występuje zbyt mała liczba figur do wykonania mata.
     * Uwzględnia m.in. tylko dwóch królów, król + goniec/skoczek oraz dwa gońce na tym samym kolorze.
     *
     * @return true, jeśli nie ma możliwości mata (remis)
     */
    public boolean isInsufficientMaterial(){
        List<Piece> remainingPieces = new ArrayList<>();

        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                Piece piece = getPiece(i, j);
                if (piece != null) {
                    remainingPieces.add(piece);
                    if(remainingPieces.size() > 4) {
                        break;
                    }
                }
            }
        }

        if(remainingPieces.size() == 2){//tylko dwa króle
            return true;
        }

        if(remainingPieces.size() == 3){//król i skoczek lub król i goniec
            for(Piece p : remainingPieces){
                if(p instanceof Knight || p instanceof Bishop){
                    return true;
                }
            }
        }

        // Król i goniec vs król i goniec tego samego koloru pól
        if (remainingPieces.size() == 4) {
            List<Bishop> bishops = new ArrayList<>();
            for (Piece p : remainingPieces) {
                if (p instanceof Bishop) {
                    bishops.add((Bishop) p);
                }
            }

            if (bishops.size() == 2) {
                boolean sameColor = true;
                int color = (bishops.get(0).getPositionX() + bishops.get(0).getPositionY()) % 2;
                for (Bishop b : bishops) {
                    if ((b.getPositionX() + b.getPositionY()) % 2 != color) {
                        sameColor = false;
                        break;
                    }
                }
                return sameColor;
            }
        }

        return false;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("  a b c d e f g h\n");
        for (int i = 0; i < 8; i++) {
            sb.append(8 - i).append(" ");
            for (int j = 0; j < 8; j++) {
                Piece p = pieces[i][j];
                sb.append(p != null ? p.signature : ".").append(" ");
            }
            sb.append(8 - i).append("\n");
        }
        sb.append("  a b c d e f g h");
        return sb.toString();
    }
}