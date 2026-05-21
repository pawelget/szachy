import logic.*;
import logic.Pieces.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import save_load.FileHandler;
import save_load.GameState;

import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

public class FileHandlerTest {
    private File testFile;

    @BeforeEach
    void setUp() throws IOException {
        testFile = Files.createTempFile("game_state_test", ".json").toFile();
    }

    @Test
    void testSaveAndLoadGameState() throws IOException {
        Board board = new Board();
        board.setPieces(new Piece[8][8]);
        board.setFiftyMoveCounter(0);

        ChessTimer timer = new ChessTimer(300, 300, true);
        List<Move> moveHistory = new ArrayList<>();
        moveHistory.add(new Move(6, 0, 4, 0, new Pawn(4,0, ChessColor.WHITE), null) {
        });

        GameState original = new GameState(
                board,
                timer,
                moveHistory,
                ChessColor.WHITE,
                GameMode.BLITZ,
                GameType.LOCAL_TWO_PLAYERS,
                false,
                0
        );

        FileHandler.saveGameState(original, testFile);
        GameState loaded = FileHandler.loadGameState(testFile);

        assertEquals(original.currentPlayerColor(), loaded.currentPlayerColor());
        assertEquals(original.timer().getWhiteTime(), loaded.timer().getWhiteTime());
        assertEquals(original.timer().getBlackTime(), loaded.timer().getBlackTime());
        assertEquals(original.timer().isWhiteTimerActive(), loaded.timer().isWhiteTimerActive());
        assertEquals(original.board().getFiftyMoveCounter(), loaded.board().getFiftyMoveCounter());
        assertEquals(original.moveHistory().size(), loaded.moveHistory().size());
    }

    @Test
    void testLoadFromNonexistentFile() {
        File fakeFile = new File("non_existent_file.json");
        assertThrows(IOException.class, () -> FileHandler.loadGameState(fakeFile));
    }

    @Test
    void testDifferentExtensionFile() {
        File diffrentExtFile = new File("diffrent_ext_file.txt");
        assertThrows(IOException.class, () -> FileHandler.loadGameState(diffrentExtFile));
    }

    @Test
    void testLoadInvalidJson() throws IOException {
        try (FileWriter writer = new FileWriter(testFile)) {
            writer.write("this is not valid JSON");
        }
        assertThrows(IOException.class, () -> FileHandler.loadGameState(testFile));
    }

    @Test
    void testLoadEmptyFile() throws IOException {
        try (FileWriter writer = new FileWriter(testFile)) {
            writer.write(""); // Pusty plik
        }
        assertThrows(IOException.class, () -> FileHandler.loadGameState(testFile));
    }

    @Test
    void testLoadMissingFieldsInJson() throws IOException {
        try (FileWriter writer = new FileWriter(testFile)) {
            writer.write("{ \"timer\": { \"whiteTime\": 60 } }"); // brak innych kluczowych danych
        }
        assertThrows(IOException.class, () -> FileHandler.loadGameState(testFile));
    }

}