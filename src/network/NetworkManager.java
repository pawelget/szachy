package network;

import logic.*;
import logic.Pieces.*;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.List;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * Klasa zarządzająca połączeniem sieciowym klienta z serwerem gry szachowej.
 * Obsługuje komunikację, przesyłanie ruchów, obsługę zakończenia gry i czas.
 */
public class NetworkManager {
    private Socket socket;
    private ObjectInputStream inStream;
    private ObjectOutputStream outStream;
    private static final Scanner scanner = new Scanner(System.in);
    private Board board;
    private ChessTimer timer;
    private GameMode gameMode;
    private ChessColor myColor = ChessColor.WHITE;  // grę zaczyna biały
    private volatile boolean gameOver = false;
    private volatile boolean returnToMenu = false;
    private volatile ChessColor currentTurn = ChessColor.WHITE;

    /**
     * Nawiązuje połączenie z serwerem szachowym.
     * @param ip adres IP serwera
     * @param port port TCP serwera
     * @throws IOException jeśli wystąpi błąd połączenia
     */
    public void connect(String ip, int port) throws IOException {
        socket = new Socket(ip, port);
        outStream = new ObjectOutputStream(socket.getOutputStream());
        inStream = new ObjectInputStream(socket.getInputStream());
        System.out.println("✅ Connected to server at " + ip + ":" + port);

        board = new Board();
        board.initBoard();
    }

    /**
     * Wysyła do serwera informację o zamatowaniu przeciwnika.
     * @throws IOException jeśli wystąpi błąd podczas wysyłania
     */
    public void sendCheckmate() throws IOException {
        outStream.writeObject("CHECKMATE");
        outStream.flush();
        System.out.println("✅ Checkmate notification sent to server");
    }

    /**
     * Wysyła wykonany ruch do serwera.
     * @param move obiekt reprezentujący ruch
     * @throws IOException jeśli wystąpi błąd transmisji
     */
    public void sendMove(Move move) throws IOException {
        outStream.writeObject(move);
        outStream.flush();
        System.out.println("✅ logic.Move sent: " + move);
    }

    /**
     * Odbiera ruch przeciwnika z serwera.
     * @return obiekt ruchu przeciwnika lub null jeśli obiekt nieznany
     * @throws IOException w razie problemu z odbiorem
     * @throws ClassNotFoundException jeśli typ obiektu jest nieznany
     */
    public Move receiveMove() throws IOException, ClassNotFoundException {
        Object obj = inStream.readObject();
        if (obj instanceof Move move) {
            System.out.println("⬅️ Received move: " + move);
            return move;
        }
        System.out.println("⚠️ Received unknown object: " + obj);
        return null;
    }

    /**
     * Wysyła do serwera informację o poddaniu się.
     * @throws IOException jeśli wystąpi błąd transmisji
     */
    public void sendResignation() throws IOException {
        outStream.writeObject("RESIGN");
        outStream.flush();
        System.out.println("✅ Resignation sent to opponent");
    }

    /**
     * Zamyka połączenie z serwerem oraz strumienie.
     * @throws IOException jeśli wystąpi problem podczas zamykania
     */
    public void closeConnection() throws IOException {
        if (socket != null && !socket.isClosed()) socket.close();
        if (inStream != null) inStream.close();
        if (outStream != null) outStream.close();
        System.out.println("❌ Connection closed.");
    }

    public static int getIntInput(int min, int max) {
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

    /**
     * Sprawdza czy klient jest aktualnie połączony z serwerem.
     * @return true jeśli połączenie jest aktywne
     */
    public boolean isConnected() {
        return socket != null && socket.isConnected() && !socket.isClosed();
    }

    private boolean handleSpecialCommands(String input) {
        if (input.equalsIgnoreCase("r")) {
            try {
                sendResignation();
                System.out.println("You resigned. Returning to menu...");
                returnToMenu = true;
                gameOver = true;
                return true;
            } catch (IOException e) {
                System.out.println("⚠️ Error sending resignation: " + e.getMessage());
            }
            return true;
        }
        return false;
    }

    /**
     * Rozpoczyna klienta gry sieciowej, pozwalając użytkownikowi dołączyć do rozgrywki.
     * Obejmuje obsługę GUI tekstowego, połączenia, tury, odbierania i wykonywania ruchów.
     */
    public void joinGame() {
        NetworkManager client;

        while (true) {
            try {
                client = new NetworkManager();
                System.out.println("\nSelect by entering number");
                System.out.println("1. Connect to game server");
                System.out.println("2. Exit");

                int choice = getIntInput(1, 2);
                if (choice == 2) {
                    System.exit(0);
                }

                System.out.println("Enter server IP (default: localhost): ");
                String ip = scanner.nextLine().trim();
                if (ip.isEmpty()) {
                    ip = "localhost";
                }

                System.out.println("Enter port number: ");
                int port = Integer.parseInt(scanner.nextLine());

                client.connect(ip, port);
                System.out.println("⏳ Waiting for second player to connect...");

                try {
                    Object obj = client.inStream.readObject();
                    if (obj instanceof String) {
                        if (obj.equals("WHITE")) {
                            client.myColor = ChessColor.WHITE;
                        } else if (obj.equals("BLACK")) {
                            client.myColor = ChessColor.BLACK;
                        }
                        System.out.println("✅ You are " + client.myColor);
                    }

                    obj = client.inStream.readObject();
                    if (obj instanceof GameMode) {
                        client.gameMode = (GameMode) obj;
                        System.out.println("✅ You are playing " + client.gameMode.getDisplayName());
                    }

                    obj = client.inStream.readObject();
                    if (obj instanceof String && obj.equals("READY")) {
                        System.out.println("✅ Both players connected! Main_Game.Game can start.");
                        client.timer = new ChessTimer(client.gameMode);
                        client.timer.startTimer();
                    } else {
                        System.out.println("⚠️ Unexpected message from server: " + obj);
                        continue;
                    }
                } catch (IOException | ClassNotFoundException e) {
                    System.out.println("❌ Error receiving READY: " + e.getMessage());
                    continue;
                }

                NetworkManager finalClient = client;
                Thread receiverThread = new Thread(() -> {
                    try {
                        while (!finalClient.gameOver && !finalClient.returnToMenu) {
                            Object obj;
                            obj = finalClient.inStream.readObject();

                            if (obj instanceof Move opponentMove) {
                                finalClient.board.makeMove(opponentMove);
                                finalClient.timer.switchTimer();
                                System.out.println("\n👉 Opponent moved:");
                                finalClient.board.show();
                                finalClient.currentTurn = finalClient.myColor; // Twoja tura

                            } else if (obj instanceof String str && str.startsWith("TIMEOUT:")) {
                                String loserColor = str.substring(8);
                                if (loserColor.equals(finalClient.myColor.toString())) {
                                    System.out.println("❌ You lost on time. Main_Game.Game over.");
                                } else {
                                    System.out.println("✅ Opponent lost on time. You won!");
                                }
                                finalClient.gameOver = true;
                            } else if (obj instanceof String && obj.equals("CHECKMATE")) {
                                System.out.println("\n❌ You have been checkmated. You lost!");
                                finalClient.gameOver = true;
                                finalClient.returnToMenu = true;
                            } else if (obj instanceof String && obj.equals("DISCONNECTED")) {
                                System.out.println("\n⚠️ Opponent disconnected. Main_Game.Game interrupted.");
                                finalClient.gameOver = true;
                                finalClient.returnToMenu = true;

                            } else if (obj instanceof String && obj.equals("RESIGN")) {
                                System.out.println("\n✅ Opponent resigned. You won!");
                                finalClient.gameOver = true;
                                finalClient.returnToMenu = true;

                            } else {
                                System.out.println("⚠️ Received unknown object: " + obj);
                            }
                        }
                    } catch (IOException | ClassNotFoundException e) {
                        System.out.println("❌ Lost connection to server.");
                        finalClient.gameOver = true;
                        finalClient.returnToMenu = true;
                    }
                });
                receiverThread.start();

                // Time checker thread, similar to the one in Main_Game.Game.java
                NetworkManager finalClient1 = client;
                Thread timeCheckerThread = new Thread(() -> {
                    while (!finalClient1.gameOver && !finalClient1.returnToMenu) {
                        try {
                            Thread.sleep(500);  // check every 500ms

                            int currentTime = finalClient1.timer.isWhiteTimerActive()
                                    ? finalClient1.timer.getWhiteTime()
                                    : finalClient1.timer.getBlackTime();

                            if (currentTime <= 0) {
                                ChessColor player = finalClient1.timer.isWhiteTimerActive() ? ChessColor.WHITE : ChessColor.BLACK;
                                System.out.println("\n" + player + " lost on time. Main_Game.Game over.");
                                System.out.println(finalClient1.timer);
                                finalClient1.gameOver = true;
                                finalClient1.returnToMenu = true;
                            }
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            return;
                        }
                    }
                });
                timeCheckerThread.start();

                client.gameOver = false;
                client.returnToMenu = false;

                while (!client.gameOver && !client.returnToMenu) {
                    if (client.currentTurn == client.myColor) {
                        client.board.show();
                        System.out.println("\n" + client.myColor + " is moving");
                        System.out.println(client.timer);
                        System.out.println("Choose a piece with chess notation (or 'R' to resign): ");

                        String input = client.readLineWithTimeout(100);

                        if (input == null) {
                            continue;
                        }

                        if (client.handleSpecialCommands(input)) {
                            continue;
                        }

                        try {
                            int[] coords = Board.fromChessNotation(input);
                            Piece piece = client.board.getPiece(coords[0], coords[1]);

                            if (piece == null) {
                                System.out.println("❌ No piece at this position.");
                                continue;
                            }
                            if (piece.getColor() != client.myColor) {
                                System.out.println("❌ It's not " + piece.getColor() + "'s turn!");
                                continue;
                            }

                            List<Move> allMoves = piece.getPossibleMoves(client.board);
                            List<Move> legalMoves = new ArrayList<>();
                            for (Move move : allMoves) {
                                if (!client.board.isMoveLeavingKingInCheck(move, client.myColor)) {
                                    legalMoves.add(move);
                                }
                            }

                            if (legalMoves.isEmpty()) {
                                if (client.board.isKingInCheck(client.board, client.myColor)) {
                                    System.out.println("You're in check! Defend your king!");
                                } else {
                                    System.out.println("❌ The selected piece has no legal moves. Choose another piece.");
                                }
                                continue;
                            }

                            System.out.println("Choose move from: " + legalMoves + "\nby entering a number (1-" + legalMoves.size() + ") or 0 to choose another piece");
                            choice = getIntInput(0, legalMoves.size()) - 1;
                            if (choice == -1) {
                                continue;    // 0 - wybór innej figury
                            }

                            Move chosenMove = legalMoves.get(choice);

                            // Handle promotion if needed
                            if (chosenMove.type == MoveType.PROMOTION && chosenMove.movedPiece instanceof Pawn pawn) {
                                System.out.println("Select a piece to promote a pawn ('q' for Queen, 'r' for Rook, 'b' for Bishop, 'n' for Knight):");
                                char piecePromotionInput = scanner.nextLine().charAt(0);
                                pawn.setPromotionSignature(piecePromotionInput);
                            }

                            client.board.makeMove(chosenMove); // wykonujemy lokalnie
                            client.sendMove(chosenMove); // wysyłamy na serwer
                            client.timer.switchTimer();
                            client.currentTurn = (client.myColor == ChessColor.WHITE) ? ChessColor.BLACK : ChessColor.WHITE;

                            client.board.show();

                            // Check game conditions
                            ChessColor opponentColor = (client.myColor == ChessColor.WHITE) ? ChessColor.BLACK : ChessColor.WHITE;
                            if (client.board.isCheckmate(opponentColor)) {
                                System.out.println("CHECKMATE! " + opponentColor + " loses!");
                                client.sendCheckmate();
                                client.gameOver = true;
                            } else if (!client.board.canMove(opponentColor) && !client.board.isKingInCheck(client.board, opponentColor)) {
                                System.out.println("STALEMATE! It's a draw!");
                                client.gameOver = true;
                            } else if (client.board.isKingInCheck(client.board, opponentColor)) {
                                System.out.println("CHECK against " + opponentColor + "!");
                            }

                            System.out.println("Waiting for opponent...");
                        } catch (IllegalArgumentException e) {
                            System.out.println("❌ Invalid notation. Try again.");
                        }
                    } else {
                        // opponent's turn - wait a bit
                        try {
                            Thread.sleep(100);
                        } catch (InterruptedException ignored) {
                        }
                    }
                }

                try {
                    receiverThread.interrupt();
                    timeCheckerThread.interrupt();
                    client.closeConnection();
                } catch (IOException e) {
                    System.out.println("❌ Error closing connection: " + e.getMessage());
                }

            } catch (IOException e) {
                System.out.println("❌ Connection failed: " + e.getMessage());
            }
        }
    }
}