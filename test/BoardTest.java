import logic.Board;
import logic.ChessColor;
import logic.Move;
import logic.MoveType;
import logic.Pieces.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BoardTest {

    @Test
    public void testFindKingWhiteExists() {
        Board board = new Board();
        board.initBoard();

        King whiteKing = board.findKing(ChessColor.WHITE);

        assertNotNull(whiteKing);
        assertEquals(ChessColor.WHITE, whiteKing.getColor());
        assertEquals(7, whiteKing.getPositionX());
        assertEquals(4, whiteKing.getPositionY());
    }

    @Test
    public void testFindKingBlackExists() {
        Board board = new Board();
        board.initBoard();

        King blackKing = board.findKing(ChessColor.BLACK);

        assertNotNull(blackKing);
        assertEquals(ChessColor.BLACK, blackKing.getColor());
        assertEquals(0, blackKing.getPositionX());
        assertEquals(4, blackKing.getPositionY());
    }

    @Test
    public void testInitBoard(){
        Board board = new Board();
        board.initBoard();
        // Test pionów
        for (int i = 0; i < 8; i++) {
            assertTrue(board.getPiece(1, i) instanceof Pawn);
            assertEquals(ChessColor.BLACK, board.getPiece(1, i).getColor());

            assertTrue(board.getPiece(6, i) instanceof Pawn);
            assertEquals(ChessColor.WHITE, board.getPiece(6, i).getColor());
        }

        // Test czarnych figur
        assertTrue(board.getPiece(0, 0) instanceof Rook);
        assertTrue(board.getPiece(0, 7) instanceof Rook);
        assertTrue(board.getPiece(0, 1) instanceof Knight);
        assertTrue(board.getPiece(0, 6) instanceof Knight);
        assertTrue(board.getPiece(0, 2) instanceof Bishop);
        assertTrue(board.getPiece(0, 5) instanceof Bishop);
        assertTrue(board.getPiece(0, 3) instanceof Queen);
        assertTrue(board.getPiece(0, 4) instanceof King);

        // Test kolorów czarnych figur
        for (int i = 0; i < 8; i++) {
            assertEquals(ChessColor.BLACK, board.getPiece(0, i).getColor());
        }

        // Test białych figur
        assertTrue(board.getPiece(7, 0) instanceof Rook);
        assertTrue(board.getPiece(7, 7) instanceof Rook);
        assertTrue(board.getPiece(7, 1) instanceof Knight);
        assertTrue(board.getPiece(7, 6) instanceof Knight);
        assertTrue(board.getPiece(7, 2) instanceof Bishop);
        assertTrue(board.getPiece(7, 5) instanceof Bishop);
        assertTrue(board.getPiece(7, 3) instanceof Queen);
        assertTrue(board.getPiece(7, 4) instanceof King);

        // Test kolorów białych figur
        for (int i = 0; i < 8; i++) {
            assertEquals(ChessColor.WHITE, board.getPiece(7, i).getColor());
        }

        // Test pustych pól
        for (int i = 2; i <= 5; i++) {
            for (int j = 0; j < 8; j++) {
                assertNull(board.getPiece(i, j), "Expected empty square at " + i + "," + j);
            }
        }
    }

    @Test
    public void testMakeMoveUpdatesPositionCorrectly() {
        Board board = new Board();
        board.initBoard();

        // Ruch białego pionka z e2 na e4
        Piece pawn = board.getPiece(6, 4);
        Move move = new Move(6, 4, 4, 4, pawn, null);
        board.makeMove(move);

        assertNull(board.getPiece(6, 4), "Stare pole nie powinno zawierać figury po ruchu.");
        assertEquals(pawn, board.getPiece(4, 4), "Figura powinna być na nowej pozycji.");
        assertEquals(4, pawn.getPositionX());
        assertEquals(4, pawn.getPositionY());
    }

    @Test
    public void testCaptureRemovesCapturedPiece() {
        Board board = new Board();
        board.initEmptyBoard(); // użyj pustej planszy

        // Czarna wieża bije białego gońca
        Rook rook = new Rook(3, 3, ChessColor.BLACK);
        Bishop bishop = new Bishop(4, 3, ChessColor.WHITE);
        board.setPiece(3, 3, rook);
        board.setPiece(4, 3, bishop);

        Move captureMove = new Move(3, 3, 4, 3, rook, bishop);
        board.makeMove(captureMove);

        assertEquals(rook, board.getPiece(4, 3), "Wieża powinna być na miejscu zbicia.");
        assertNull(board.getPiece(3, 3), "Stare pole powinno być puste.");
    }

    @Test
    public void testKingsideCastlingWhite() {
        Board board = new Board();
        board.initEmptyBoard();

        King king = new King(7, 4, ChessColor.WHITE); // e1
        Rook rook = new Rook(7, 7, ChessColor.WHITE); // h1
        board.setPiece(7, 4, king);
        board.setPiece(7, 7, rook);

        Move castlingMove = new Move(7, 4, 7, 6, king, null); // e1 → g1
        castlingMove.type = MoveType.CASTLING;
        board.makeMove(castlingMove);

        assertTrue(king.hasMoved);
        assertTrue(rook.hasMoved);
        assertEquals(king, board.getPiece(7, 6));  // g1
        assertEquals(rook, board.getPiece(7, 5));  // f1
        assertNull(board.getPiece(7, 4)); // e1
        assertNull(board.getPiece(7, 7)); // h1
    }

    @Test
    public void testQueensideCastlingWhite() {
        Board board = new Board();
        board.initEmptyBoard();

        King king = new King(7, 4, ChessColor.WHITE); // e1
        Rook rook = new Rook(7, 0, ChessColor.WHITE); // a1
        board.setPiece(7, 4, king);
        board.setPiece(7, 0, rook);

        Move castlingMove = new Move(7, 4, 7, 2, king, null); // e1 → c1
        castlingMove.type = MoveType.CASTLING;
        board.makeMove(castlingMove);

        assertTrue(king.hasMoved);
        assertTrue(rook.hasMoved);
        assertEquals(king, board.getPiece(7, 2));  // c1
        assertEquals(rook, board.getPiece(7, 3));  // d1
        assertNull(board.getPiece(7, 4)); // e1
        assertNull(board.getPiece(7, 0)); // a1
    }

    @Test
    public void testCheck(){
        Board board = new Board();
        board.initEmptyBoard();

        King king = new King(7, 4, ChessColor.WHITE);
        Bishop bishop = new Bishop(6, 3, ChessColor.BLACK);

        board.setPiece(7, 4, king);//e1
        board.setPiece(6, 3, bishop);//d2
        assertTrue(board.isKingInCheck(board, ChessColor.WHITE));
        board.setPiece(7, 4, null);
        assertFalse(board.isKingInCheck(board, ChessColor.WHITE));
    }

    @Test
    public void testMate(){
        Board board = new Board();
        board.initEmptyBoard();

        King king = new King(7, 4, ChessColor.WHITE);
        Queen queen1= new Queen(5, 4, ChessColor.BLACK);
        Queen queen2 = new Queen(6, 4, ChessColor.BLACK);

        board.setPiece(7, 4, king);
        board.setPiece(5, 4, queen1);
        board.setPiece(6, 4, queen2);
        assertTrue(board.isCheckmate(ChessColor.WHITE));
    }

    @Test
    public void testMateWithKingDefendingTheAttackingPiece(){
        Board board = new Board();
        board.initEmptyBoard();

        King king1 = new King(7, 4, ChessColor.WHITE);
        Queen queen1= new Queen(6, 4, ChessColor.BLACK);
        King king2 = new King(5, 4, ChessColor.BLACK);

        board.setPiece(7, 4, king1);
        board.setPiece(6, 4, queen1);
        board.setPiece(5, 4, king2);
        assertTrue(board.isCheckmate(ChessColor.WHITE));
    }

    @Test
    public void testOnlyKings() {
        Board board = new Board();
        board.initEmptyBoard();
        board.setPiece(0, 0, new King(0, 0, ChessColor.BLACK));
        board.setPiece(7, 7, new King(7, 7, ChessColor.WHITE));

        assertTrue(board.isInsufficientMaterial(), "Only kings should be a draw.");
    }

    @Test
    public void testKingAndKnightVsKing() {
        Board board = new Board();
        board.initEmptyBoard();
        board.setPiece(0, 0, new King(0, 0, ChessColor.BLACK));
        board.setPiece(7, 7, new King(7, 7, ChessColor.WHITE));
        board.setPiece(1, 0, new Knight(1, 0, ChessColor.BLACK));

        assertTrue(board.isInsufficientMaterial(), "King and knight vs king should be a draw.");
    }

    @Test
    public void testKingAndBishopVsKing() {
        Board board = new Board();
        board.initEmptyBoard();
        board.setPiece(0, 0, new King(0, 0, ChessColor.BLACK));
        board.setPiece(7, 7, new King(7, 7, ChessColor.WHITE));
        board.setPiece(1, 1, new Bishop(1, 1, ChessColor.BLACK)); // white-square

        assertTrue(board.isInsufficientMaterial(), "King and bishop vs king should be a draw.");
    }

    @Test
    public void testKingAndBishopVsKingAndBishopSameColor() {
        Board board = new Board();
        board.initEmptyBoard();
        board.setPiece(0, 0, new King(0, 0, ChessColor.BLACK));
        board.setPiece(7, 7, new King(7, 7, ChessColor.WHITE));
        board.setPiece(1, 1, new Bishop(1, 1, ChessColor.BLACK)); // white-square
        board.setPiece(6, 6, new Bishop(6, 6, ChessColor.WHITE)); // also white-square

        assertTrue(board.isInsufficientMaterial(), "Both bishops on same color should be a draw.");
    }

    @Test
    public void testKingAndBishopVsKingAndBishopDifferentColor() {
        Board board = new Board();
        board.initEmptyBoard();
        board.setPiece(0, 0, new King(0, 0, ChessColor.BLACK));
        board.setPiece(7, 7, new King(7, 7, ChessColor.WHITE));
        board.setPiece(1, 1, new Bishop(1, 1, ChessColor.BLACK)); // white-square
        board.setPiece(6, 5, new Bishop(6, 5, ChessColor.WHITE)); // black-square

        assertFalse(board.isInsufficientMaterial(), "Bishops on different colors shouldn't be a draw.");
    }

    @Test
    public void testExtraPieceOnBoard() {
        Board board = new Board();
        board.initEmptyBoard();
        board.setPiece(0, 0, new King(0, 0, ChessColor.BLACK));
        board.setPiece(7, 7, new King(7, 7, ChessColor.WHITE));
        board.setPiece(1, 1, new Bishop(1, 1, ChessColor.BLACK));
        board.setPiece(3, 3, new Knight(3, 3, ChessColor.WHITE));

        assertFalse(board.isInsufficientMaterial(), "Extra non-king minor piece means no draw.");
    }




}