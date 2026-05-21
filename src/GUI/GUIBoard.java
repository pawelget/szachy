package GUI;

import logic.*;
import logic.Pieces.*;
import save_load.GameState;

import javax.swing.*;
import java.io.File;
import java.util.Map;

public class GUIBoard extends JFrame {

    private static int WINDOW_WIDTH;
    private static int WINDOW_HEIGHT;
    private static String GAME_TITLE;
    private static int X, Y;
    private File picture, backgroundImage, savedGames;
    private JPanel mainPanel, timersPanel, boardPanel, buttonsPanel, movesHistoryPanel;
    private JLabel whiteTimeLabel, blackTimeLabel;
    private JButton exitButton, saveButton, offerDrawButton, resignButton;
    private JTextArea moveHistoryArea;
    private JScrollPane moveHistoryScrollPane;
    private Map<String, Piece> piecesIcons;
    JButton[][] piecesButtons;
    private JLabel[][] piecesLabels;
    private boolean maximized;

    GUIBoard(){}
    GUIBoard(GameState gameState){}



    private void frameConfig(){}
    private void placePieces(){};
    private void placePieces(Board board){}
    private void flipBoard(){};
    private void highlightMove(Move move){}
    private void removePiece(int row, int col){};
    private void initComponents(){}
    private void createLayout(){}
    private void generateTimersPanel(){}
    private void generateBoardPanel(){}
    private void generateButtonsPanel(){}
    private void generateStyledButtons(){}
    private void generateMovesHistoryPanel(){}
    private void showPossibleMoves(){}
    private void updateBoard(){}
    private void updateMoveHistory(){}
    public boolean isMaximized(){return maximized;}


}
