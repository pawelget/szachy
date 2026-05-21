import logic.Pieces.Bishop;
import logic.Pieces.Piece;
import logic.Pieces.Rook;
import logic.Board;
import logic.ChessColor;
import logic.Move;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class FiftyMoveRuleTest {

    private Board board;

    @BeforeEach
    public void setUp() {
        board = new Board();
        board.initBoard();
    }

    @Test
    public void testHalfMoveClockResetsAfterPawnMove() {
        board.makeMove(new Move(6,0,5,0,board.getPiece(6,0),null)); // pionek biały z a2 na a3
        assertEquals(0, board.getFiftyMoveCounter());
    }

    @Test
    public void testHalfMoveClockResetsAfterCapture() {
        // czarna figura wybija białą
        board.setPiece(3, 3, new Rook(3, 3, ChessColor.BLACK)); // wieża jako bijący
        board.setPiece(4, 3, new Bishop(4, 3, ChessColor.WHITE)); // figura do zbicia
        Piece rook = board.getPiece(3, 3);

        Move captureMove = new Move(3, 3, 4, 3, rook, board.getPiece(4, 3));
        board.makeMove(captureMove);

        assertEquals(0, board.getFiftyMoveCounter());
    }

    @Test
    public void testHalfMoveClockIncrementsWhenNoPawnMoveOrCapture() {
        // Czarna wieża się przesuwa bez bicia i bez pionka
        board.setPiece(0, 0, new Rook(0, 0, ChessColor.BLACK));
        Move rookMove = new Move(0, 0, 0, 1, board.getPiece(0, 0),null);
        board.makeMove(rookMove);

        assertEquals(1, board.getFiftyMoveCounter());

        // Kolejny ruch wieżą
        Move rookMove2 = new Move(0, 1, 0, 2, board.getPiece(0, 1),null);
        board.makeMove(rookMove2);

        assertEquals(2, board.getFiftyMoveCounter());
    }

    @Test
    public void testFiftyMoveRuleTriggersDraw() {
        Board board = new Board(); // nowa plansza, bez initBoard
        board.initEmptyBoard();
        Rook rook = new Rook(0, 0, ChessColor.WHITE);
        board.setPiece(0, 0, rook);

        for (int i = 0; i < 100; i++) {
            int from = (i % 2 == 0) ? 0 : 1;
            int to = (i % 2 == 0) ? 1 : 0;

            board.setPiece(from, 0, rook); // ustaw wieżę na pozycji startowej
            board.setPiece(to, 0, null);   // upewnij się, że pole docelowe jest puste

            Move move = new Move(from, 0, to, 0, rook, null);
            board.makeMove(move);
        }

        assertEquals(100, board.getFiftyMoveCounter());
    }

}
