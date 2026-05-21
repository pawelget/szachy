package Main_Game;

import java.io.File;
import logic.*;
import network.*;
import save_load.*;
import logic.Pieces.*;

import java.io.IOException;
import java.util.List;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * Klasa reprezentująca główną logikę gry.
 * Zarządza planszą, trybami gry, graczami oraz przebiegiem rozgrywki.
 */
public class Game {
    private Board board;
    private ChessTimer timer;
    private GameMode gameMode;
    private GameType gameType;

    private Player whitePlayer;
    private Player blackPlayer;
    private ChessColor currentPlayerColor;

    private volatile boolean gameOver = false;
    private volatile boolean returnToMenu = false;
    private final Scanner scanner;

    /**
     * Konstruktor domyślny tworzący nową grę z pustą planszą i skanerem wejścia.
     */
    public Game(){
        this.board = new Board();
        this.scanner = new Scanner(System.in);
    }

    /**
     * Inicjalizuje nową grę.
     * Resetuje stan gry, obsługuje wybór trybu oraz przygotowuje graczy.
     * W przypadku trybu sieciowego uruchamia serwer, który przejmuje działanie.
     */
    public void initializeGame() {
        this.returnToMenu = false;
        this.gameOver = false;

        handleActionChoice();
        setupPlayers();

        if (gameType == GameType.NETWORK) {
            return; // bez startGame
        }

        startGame();
    }

    private void handleActionChoice() {
        while (true) {
            System.out.println("\nSelect by entering number");
            System.out.println("1. New two player game on one computer");
            System.out.println("2. Join a starting network game");
            System.out.println("3. Load saved game from file");
            System.out.println("4. Exit");

            int choice = getIntInput(1, 4);
            if (choice == 1) {
                // rozpoczęcie nowej gry
                this.gameType = GameType.LOCAL_TWO_PLAYERS;

                selectGameMode();

                this.board.initBoard();
                this.currentPlayerColor = ChessColor.WHITE;
                this.timer = new ChessTimer(this.gameMode);

                break;
            } else if (choice == 2) {
                this.gameType = GameType.JOIN_GAME;
                setupPlayers();
                return;
            } else if (choice == 3) {
                if (handleLoadGameState()) {
                    break;  // wyjście z pętli, gdy wczytywanie gry przebiegnie poprawnie
                }
            } else {
                scanner.close();
                System.exit(0); // end game
            }
        }
    }


    private void setupPlayers() {
        switch (gameType) {
            case LOCAL_TWO_PLAYERS:
                System.out.println("Enter White player name:");
                String whiteName = scanner.nextLine();
                System.out.println("Enter Black player name:");
                String blackName = scanner.nextLine();

                whitePlayer = new Player(whiteName, ChessColor.WHITE, Player.PlayerType.LOCAL_HUMAN);
                blackPlayer = new Player(blackName, ChessColor.BLACK, Player.PlayerType.LOCAL_HUMAN);
                break;

            case JOIN_GAME:
                System.out.println("Joining a starting network game ");
                NetworkManager client = new NetworkManager();
                client.joinGame();

            case NETWORK:
                System.out.println("Network game selected. Choose a port to start a server on (in range 5000-65535): ");
                int port = getIntInput(5000, 65535);

                try {
                    Server server = new Server();
                    server.startServer(port, gameMode);
                } catch (IOException e) {
                    System.out.println("❌ Failed to start server: " + e.getMessage());
                }
        }
    }


    private void selectGameMode() {
        System.out.println("\nSelect game mode by entering number:");
        GameMode[] modes = GameMode.values();
        for (int i = 0; i < modes.length; i++) {
            System.out.println((i + 1) + ". " + modes[i].getDisplayName());
        }

        int modeInput = getIntInput(1, modes.length);
        gameMode = modes[modeInput - 1];
        System.out.println("Selected mode: " + gameMode.getDisplayName());
    }


    private void startGame(){
        timer.startTimer();
        runGameLoop();
    }


    private void runGameLoop(){
        Thread timeCheckerThread = createTimeCheckerThread();
        timeCheckerThread.start();

        try {
            board.show();
            long moveStart = System.currentTimeMillis();

            while(!gameOver && !returnToMenu) {
                if (gameOver) {
                    break;
                }

                System.out.println("\n" + currentPlayerColor + " is moving");
                System.out.println(timer);

                System.out.println("Choose a piece with chess notation (or 'S' to save the board or 'B' to get back to main menu and start new game): ");

                // Non-blocking input check
                String chosenNotation = readLineWithTimeout(100); // Sprawdzaj co 100ms

                if (chosenNotation == null) {
                    continue; // Brak inputu - sprawdź ponownie stan gry
                }

                if (handleSpecialCommands(chosenNotation)) {
                    continue;
                } else if (chosenNotation.equals("b")) {
                    returnToMenu = true;
                    System.out.println("\nReturning to main menu...");
                    break;
                }

                try {
                    int[] cords = Board.fromChessNotation(chosenNotation);
                    Piece piece = board.getPiece(cords[0], cords[1]);

                    if (piece == null) {
                        System.out.println("No piece at selected position.");
                        continue;
                    }
                    if (piece.getColor() != currentPlayerColor) {
                        System.out.println("It's not " + piece.getColor() + "'s turn!");
                        continue;
                    }

                    List<Move> legalMoves = getLegalMovesForPiece(piece);
                    if (legalMoves.isEmpty()) {
                        handleIllegalMoves();
                        continue;
                    }

                    Move chosenMove = getPlayerMoveChoice(legalMoves);
                    if (chosenMove == null) continue;

                    handlePromotionIfNeeded(chosenMove);
                    executeMove(chosenMove, moveStart);

                    // switch players
                    timer.switchTimer();
                    switchPlayer();

                    moveStart = System.currentTimeMillis();

                    board.show();
                    checkGameEndConditions();

                } catch (IllegalArgumentException e) {
                    System.out.println("Invalid chess notation. Try again.");
                }
            }

        } finally {
            timeCheckerThread.interrupt();
            cleanUpResources();

            if (returnToMenu) {
                initializeGame();
            }
        }
    }


    private void cleanUpResources() {
        if (timer != null) {
            timer.stopTimer();
        }
    }


    private String readLineWithTimeout(int checkIntervalMs) {
        try {
            while (!gameOver && !returnToMenu) {
                if (System.in.available() > 0) {
                    return scanner.nextLine();
                }
                Thread.sleep(checkIntervalMs);
            }
            return null;
        } catch (IOException | InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        }
    }


    private Thread createTimeCheckerThread() {
        return new Thread(() -> {
            while (!gameOver && !returnToMenu && !Thread.currentThread().isInterrupted()) {
                try {
                    Thread.sleep(500);  // sprawdzane co 500ms

                    int currentTime = timer.isWhiteTimerActive()
                            ? timer.getWhiteTime()
                            : timer.getBlackTime();

                    if (currentTime <= 0) {
                        ChessColor player = timer.isWhiteTimerActive() ? ChessColor.WHITE : ChessColor.BLACK;
                        synchronized (this) {
                            System.out.println("\n" + player + " lost on time. Main_Game.Game over.");
                            System.out.println(timer);
                            gameOver = true;
                            returnToMenu = true;
                        }
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        });
    }


    private Player getPlayerByColor(ChessColor color){
        if (color == ChessColor.WHITE){
            return whitePlayer;
        }
        return blackPlayer;
    }


    private void executeMove(Move move, long moveStart) {
        if (move.capturedPiece != null) {
            getPlayerByColor(currentPlayerColor).capturePiece(move.capturedPiece);
        }

        board.makeMove(move);

        long moveEnd = System.currentTimeMillis();
        long moveDuration = (moveEnd - moveStart) / 1000;
        System.out.println(getPlayerByColor(currentPlayerColor).getPlayerName() + "'s move took: " + moveDuration + " seconds");
    }


    private void switchPlayer() {
        currentPlayerColor = (currentPlayerColor == ChessColor.WHITE) ? ChessColor.BLACK : ChessColor.WHITE;
    }


    private List<Move> getLegalMovesForPiece(Piece piece) {
        List<Move> allMoves = piece.getPossibleMoves(board);
        List<Move> legalMoves = new ArrayList<>();
        for (Move move : allMoves) {
            if (!board.isMoveLeavingKingInCheck(move, currentPlayerColor)) {
                legalMoves.add(move);
            }
        }
        return legalMoves;
    }


    private void handleIllegalMoves() {
        if (board.isKingInCheck(board, currentPlayerColor)) {
            System.out.println("You're in check defend your king!");
        } else {
            System.out.println("The selected piece has no legal moves. Choose another piece.");
        }
    }


    private Move getPlayerMoveChoice(List<Move> legalMoves) {
        System.out.println("Choose move from: " + legalMoves + "\nby entering a number (1-" + legalMoves.size() + ") or 0 to choose another piece");

        if (gameOver) {
            return null;
        }

        int chosenMove = getIntInput(0, legalMoves.size()) - 1;
        if (chosenMove == -1) {
            return null;    // 0 - wybór innej figury
        }

        return legalMoves.get(chosenMove);
    }


    private void handlePromotionIfNeeded(Move move) {
        if (move.type == MoveType.PROMOTION && move.movedPiece instanceof Pawn pawn) {
            System.out.println("Select a piece to promote a pawn ('q' for Pieces.Queen, 'r' for Pieces.Rook, 'b' for Pieces.Bishop, 'n' for Pieces.Knight):");
            char piecePromotionInput = scanner.nextLine().charAt(0);
            pawn.setPromotionSignature(piecePromotionInput);
        }
    }


    private void checkGameEndConditions() {
        ChessColor opponentColor = currentPlayerColor == ChessColor.WHITE ? ChessColor.WHITE : ChessColor.BLACK;//jest ustawione odwrotnie bo funkcja sprawdzająca szacha zmienia aktualny kolor

        if (board.isCheckmate(opponentColor)) {
            System.out.println("CHECKMATE! " + opponentColor + " loses!");
            gameOver = true;
        } else if (!board.canMove(opponentColor) && !board.isKingInCheck(board, opponentColor)) {
            System.out.println("STALEMATE! It's a draw!");
            gameOver = true;
        } else if (board.getFiftyMoveCounter() >= 100) {
            System.out.println("DRAW! 50-move rule applies.");
            gameOver = true;
        } else if (board.isKingInCheck(board, opponentColor)) {
            System.out.println("CHECK against " + opponentColor + "!");
        }
        else if (board.isInsufficientMaterial()){
            System.out.println("DRAW! insufficient material!");
            gameOver = true;
        }
    }


    private boolean handleLoadGameState(){
        try {
            String filename = "rsc/game_state.json";    // plik aktualnie hardcode'owany, ponieważ wybór będzie dodany w GUI
            GameState loadedState = FileHandler.loadGameState(new File(filename));
            board = loadedState.board();
            timer = loadedState.timer();
            gameMode = loadedState.gameMode();
            gameType = loadedState.gameType();
            currentPlayerColor = loadedState.currentPlayerColor();
            gameOver = loadedState.gameOver();

            System.out.println("✅ Loaded board and timer from file: " + filename);
        } catch (IOException e) {
            System.out.println("⚠️ Error loading game: " + e.getMessage());
            return false;
        }
        return true;
    }


    private boolean handleSpecialCommands(String input) {   // umożliwia rozbudowę o nowe komendy w trakcie rozgrywki
        if (input.equalsIgnoreCase("s")) {
            try {
                String filename = "rsc/game_state.json";    // plik aktualnie hardcode'owany, ponieważ wybór będzie dodany w GUI
                GameState currentState = new GameState(
                        board,
                        timer,
                        board.getMovesHistory(),
                        currentPlayerColor,
                        gameMode,
                        gameType,
                        gameOver,
                        board.getFiftyMoveCounter()
                );
                FileHandler.saveGameState(currentState, new File(filename));
                System.out.println("✅ Main_Game.Game state saved to: " + filename);
            } catch (IOException e) {
                System.out.println("⚠️ Error loading game: " + e.getMessage());
            }
            return true;
        }
        return false;   // oznacza, że system nie obsługuje danej komendy i nie następuje wyjście z pętli gry
    }


    private int getIntInput(int min, int max) {
        while (true) {
            try {
                int input = Integer.parseInt(scanner.nextLine());
                if (input >= min && input <= max) {
                    return input;
                }
                System.out.println("Please enter a number between " + min + " and " + max);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
            }
        }
    }

    /**
     * Metoda główna programu – punkt wejścia do aplikacji.
     * Tworzy nową instancję gry i inicjalizuje rozgrywkę.
     *
     * @param args argumenty linii poleceń (niewykorzystywane)
     */
    public static void main(String[] args) {
        Game game = new Game();
        game.initializeGame();
    }
}