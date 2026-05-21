package network;

import logic.ChessColor;
import logic.Pieces.Piece;

import java.util.ArrayList;
import java.util.List;

/**
 * Klasa reprezentująca gracza w grze (człowiek lokalny, sieciowy lub komputer).
 */
public class Player {
    private final String playerName;
    private ChessColor color;
    private PlayerType playerType;

    private List<Piece> capturedPieces = new ArrayList<>();

    public enum PlayerType {
        LOCAL_HUMAN,    // Gracz lokalny
        COMPUTER,       // Komputer
        NETWORK_HUMAN   // Gracz sieciowy
    }

    public Player(String playerName, ChessColor color, PlayerType type) {
        this.playerName = playerName;
        this.color = color;
        this.playerType = type;
    }

    public String getPlayerName() {
        return playerName;
    }

    /**
     * Dodaje figurę do listy zbitych figur przez gracza.
     *
     * @param piece figura do dodania
     */
    public void capturePiece(Piece piece){
        capturedPieces.add(piece);
    }
}
