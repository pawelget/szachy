package GUI;

import logic.*;
import logic.Pieces.*;
import save_load.*;
import network.*;
import Main_Game.*;

import javax.swing.*;

public class GUIGameHandler extends JFrame {

    private GUIBoard board;
    private Game game;
    private NetworkManager connection;
    private Player currentPlayer;
    private int selRow, selCol, destRow, destCol;
    private Piece draggedPiece;
    private boolean isOnlineGame;
    GameMode mode;
    private FileHandler fileHandler;



    GUIGameHandler(boolean OnlineGame, boolean isComputerPlayer, GameMode mode) {}

    private void initGame(){};
    private void addBoardsListener(){};
    private void handleDragStarted(int row, int col){};
    private void handleDragFinished(int row, int col){};
    private void makeMove(Move move){};
    private void switchPlayer(){}
    private void finishGame(){}
    private boolean isGameFinished(){return false;}
    private void offerDraw(){}
    private void resignGame(){}
    private void startGame(){}
    private void exitGame(){}
    private void sendMove(Move move){}
    private void recieveMove(Move move){}











}
