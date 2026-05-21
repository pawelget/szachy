package network;

import logic.*;
import logic.Pieces.*;
import save_load.*;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

import static network.NetworkManager.getIntInput;

/**
 * Klasa network.Server zarządza serwerem gry szachowej dla dwóch graczy.
 * Obsługuje połączenia klientów, inicjalizuje grę, przesyła ruchy,
 * zarządza stanem gry oraz nadzoruje działanie zegara.
 *
 * Umożliwia:
 * - nawiązywanie połączeń z klientami,
 * - przypisywanie kolorów graczom,
 * - odbieranie i przekazywanie ruchów,
 * - obsługę zakończenia gry (mat, rezygnacja, czas),
 * - zamykanie serwera oraz rozłączanie klientów.
 */
public class Server {
    private ServerSocket serverSocket;
    private final List<ClientHandler> clients = new ArrayList<>();
    private GameState currentGameState;
    private final List<Move> moveHistory = new ArrayList<>();
    private ChessTimer timer;
    private volatile ChessColor currentTurn = ChessColor.WHITE;
    private static GameMode gameMode;

    /**
     * Rozpoczyna działanie serwera na określonym porcie i w zadanym trybie gry.
     * Oczekuje na połączenie dwóch graczy, przypisuje im kolory,
     * uruchamia zegar oraz wysyła komunikat "READY".
     *
     * @param port     numer portu, na którym nasłuchuje serwer
     * @param gameMode wybrany tryb gry (np. klasyczny, szybki)
     * @throws IOException jeśli wystąpi błąd podczas pracy z gniazdem
     */
    public void startServer(int port, GameMode gameMode) throws IOException {
        serverSocket = new ServerSocket(port);
        System.out.println("network.Server started on port " + port);
        System.out.println("Waiting for players to connect...");

        while (clients.size() < 2) {
            Socket clientSocket = serverSocket.accept();
            ClientHandler clientHandler = new ClientHandler(clientSocket, this);
            clients.add(clientHandler);
            new Thread(clientHandler).start();
            System.out.println("network.Player connected (" + clients.size() + "/2)");
        }

        System.out.println("Both players connected! Sending READY...");

        clients.get(0).sendColor("WHITE");
        clients.get(1).sendColor("BLACK");

        clients.get(0).sendGameMode(gameMode);
        clients.get(1).sendGameMode(gameMode);

        for (ClientHandler client : clients) {
            client.sendReady();
        }

        timer = new ChessTimer(gameMode); // lub inny tryb
        timer.startTimer();

        Thread timeCheckerThread = new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(500);

                    int currentTime = timer.isWhiteTimerActive() ? timer.getWhiteTime() : timer.getBlackTime();
                    if (currentTime <= 0) {
                        String loser = timer.isWhiteTimerActive() ? "WHITE" : "BLACK";

                        for (ClientHandler c : clients) {
                            try {
                                c.sendTimeout(loser);
                            } catch (IOException e) {
                                System.out.println("❌ Failed to send TIMEOUT to " + c.getPlayerID() + ": " + e.getMessage());
                            }
                        }

                        try {
                            Thread.sleep(500);
                        } catch (InterruptedException ignored) {}
                        closeServer();
                        break;
                    }
                } catch (InterruptedException | IOException e) {
                    System.out.println("❌ Error: " + e.getMessage());
                    break;
                }
            }
        });
        timeCheckerThread.start();
    }

    public void acceptConnection() throws IOException {}

    /**
     * Dodaje wykonany ruch do historii, aktualizuje stan gry oraz
     * przekazuje ruch drugiemu graczowi. Przełącza również aktywny zegar.
     *
     * @param move         obiekt reprezentujący wykonany ruch
     * @param sourceClient klient, który wykonał ruch
     */
    public void addMove(Move move, ClientHandler sourceClient) {
        moveHistory.add(move);
        updateGameState(move);
        broadcastMove(move, sourceClient);

        timer.switchTimer();
        currentTurn = (currentTurn == ChessColor.WHITE) ? ChessColor.BLACK : ChessColor.WHITE;
    }

    /**
     * Obsługuje sytuację, gdy klient zgłasza zakończenie gry przez mata.
     * Informuje przeciwnika o przegranej.
     *
     * @param winningClient klient, który wykonał mata
     */
    public void handleCheckmate(ClientHandler winningClient) {
        System.out.println("network.Player " + winningClient.getPlayerID() + " delivered checkmate");

        for (ClientHandler client : clients) {
            if (client != winningClient) {
                try {
                    client.sendCheckmate();
                } catch (IOException e) {
                    System.out.println("Failed to send checkmate notice to " + client.getPlayerID() + ": " + e.getMessage());
                }
            }
        }
    }

    /**
     * Obsługuje sytuację, gdy klient rezygnuje z gry.
     * Informuje przeciwnika o wygranej przez rezygnację.
     *
     * @param resigningClient klient, który zrezygnował z gry
     */
    public void handleResignation(ClientHandler resigningClient) {
        System.out.println("network.Player " + resigningClient.getPlayerID() + " resigned");

        for (ClientHandler client : clients) {
            if (client != resigningClient) {
                try {
                    client.sendResignation();
                } catch (IOException e) {
                    System.out.println("Failed to send resignation notice to " + client.getPlayerID() + ": " + e.getMessage());
                }
            }
        }
    }

    /**
     * Inicjalizuje stan gry, np. przesłany przez klienta.
     *
     * @param initialState początkowy stan gry
     */
    public void initializeGame(GameState initialState) {
        this.currentGameState = initialState;
    }

    /**
     * Zwraca listę wszystkich wykonanych ruchów.
     *
     * @return lista obiektów typu logic.Move reprezentujących historię gry
     */
    public List<Move> getMoveHistory() {
        return moveHistory;
    }

    /**
     * Zwraca aktualny stan gry.
     *
     * @return obiekt save_load.GameState reprezentujący aktualną pozycję
     */
    public GameState getCurrentGameState() {
        return currentGameState;
    }

    /**
     * Zamyka połączenia z klientami i gniazdo serwera.
     *
     * @throws IOException jeśli wystąpi błąd podczas zamykania
     */
    public void closeServer() throws IOException {
        for (ClientHandler client : clients) {
            client.close();
        }
        if (serverSocket != null && !serverSocket.isClosed()) {
            serverSocket.close();
        }
        System.out.println("network.Server closed.");
    }

    /**
     * Usuwa klienta z listy połączonych klientów
     * oraz wypisuje informację o liczbie pozostałych.
     *
     * @param clientHandler klient do usunięcia
     */
    public void removeClient(ClientHandler clientHandler) {
        clients.remove(clientHandler);
        System.out.println("Client disconnected. Remaining: " + clients.size());
    }

    /**
     * Sprawdza, czy obaj gracze są połączeni i gotowi do gry.
     *
     * @return true jeśli liczba graczy wynosi 2
     */
    public boolean arePlayersReady() {
        return clients.size() == 2;
    }

    /**
     * Zwraca listę aktualnie połączonych klientów.
     *
     * @return lista obiektów ClientHandler
     */
    public List<ClientHandler> getClients() {
        return clients;
    }

    private void updateGameState(Move move) {}

    private void broadcastMove(Move move, ClientHandler sourceClient) {
        for (ClientHandler client : clients) {
            if (client != sourceClient) { // nie wysyłaj do nadawcy
                try {
                    client.sendMove(move);
                } catch (IOException e) {
                    System.out.println("Failed to send move to " + client.getPlayerID() + ": " + e.getMessage());
                }
            }
        }
    }


    private class ClientHandler implements Runnable {
        private Socket clientSocket;
        private ObjectInputStream inputStream;
        private ObjectOutputStream outputStream;
        private Server server;
        private String playerID;
        private String selectedGameMode;

        public ClientHandler(Socket socket, Server server) throws IOException {
            this.clientSocket = socket;
            this.server = server;
            this.outputStream = new ObjectOutputStream(clientSocket.getOutputStream());
            this.inputStream = new ObjectInputStream(clientSocket.getInputStream());
            this.playerID = clientSocket.getInetAddress().toString();
        }


        public String getPlayerID() {
            return playerID;
        }

        public String getSelectedGameMode() {
            return selectedGameMode;
        }

        public void sendMove(Move move) throws IOException {
            outputStream.writeObject(move);
            outputStream.flush();
        }

        public void sendGameState(GameState state) throws IOException {
            outputStream.writeObject(state);
            outputStream.flush();
        }

        public void sendGameMode(GameMode mode) throws IOException {
            outputStream.writeObject(mode);
            outputStream.flush();
        }

        public void sendCheckmate() throws IOException {
            outputStream.writeObject("CHECKMATE");
            outputStream.flush();
        }

        public void close() throws IOException {
            if (clientSocket != null && !clientSocket.isClosed()) {
                clientSocket.close();
            }
            if (inputStream != null) {
                inputStream.close();
            }
            if (outputStream != null) {
                outputStream.close();
            }
        }

        public void sendReady() throws IOException {
            outputStream.writeObject("READY");
            outputStream.flush();
        }

        public void sendDisconnectionNotice() throws IOException {
            outputStream.writeObject("DISCONNECTED");
            outputStream.flush();
        }

        public void sendColor(String color) throws IOException {
            outputStream.writeObject(color);
            outputStream.flush();
        }

        public void sendTimeout(String loserColor) throws IOException {
            outputStream.writeObject("TIMEOUT:" + loserColor);
            outputStream.flush();
        }

        public void sendResignation() throws IOException {
            outputStream.writeObject("RESIGN");
            outputStream.flush();
        }

        @Override
        public void run() {
            try {
                System.out.println("Client handler started for: " + playerID);

                if (currentGameState != null) {
                    sendGameState(currentGameState);
                }

                while (true) {
                    Object obj = inputStream.readObject();
                    switch (obj) {
                        case Move move -> {
                            System.out.println("Received move from " + playerID + ": " + move);
                            server.addMove(move, this);
                        }
                        case String s when obj.equals("RESIGN") -> {
                            System.out.println("Received resignation from " + playerID);
                            server.handleResignation(this);
                        }
                        case String s when obj.equals("CHECKMATE") -> {
                            System.out.println("Received checkmate notification from " + playerID);
                            server.handleCheckmate(this);
                        }
                        case null, default ->
                                System.out.println("Received unknown object from " + playerID + ": " + obj);
                    }
                }

            } catch (IOException | ClassNotFoundException e) {
                System.out.println("Client disconnected: " + playerID);
            } finally {
                server.removeClient(this);

                for (ClientHandler client : server.getClients()) {
                    try {
                        client.sendDisconnectionNotice();
                    } catch (IOException e) {
                        System.out.println("Failed to notify client about disconnection: " + e.getMessage());
                    }
                }

                try {
                    close();
                } catch (IOException e) {
                    System.out.println("Error: "+e.getMessage());
                }
            }
        }
    }

    public static void main(String args[]){
        System.out.println("Network game selected. Choose a port to start a server on (in range 5000-65535): ");
        int port = getIntInput(5000, 65535);
        System.out.println("\nSelect game mode by entering number:");
        GameMode[] modes = GameMode.values();
        for (int i = 0; i < modes.length; i++) {
            System.out.println((i + 1) + ". " + modes[i].getDisplayName());
        }

        int modeInput = getIntInput(1, modes.length);
        gameMode = modes[modeInput - 1];
        System.out.println("Selected mode: " + gameMode.getDisplayName());

        try {
            Server server = new Server();
            server.startServer(port, gameMode);
        } catch (IOException e) {
            System.out.println("❌ Failed to start server: " + e.getMessage());
        }
    }
}