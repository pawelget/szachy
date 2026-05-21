package GUI;

import javax.swing.*;
import java.io.File;
import logic.*;
import save_load.*;
import network.*;

public class GUIMenu extends JFrame {

    private static int WINDOW_WIDTH;
    private static int WINDOW_HEIGHT;
    private static String GAME_TITLE;
    private static int X, Y;
    private File picture, backgroundImage, savedGames;
    private JPanel mainPanel, titlePanel, optionsPanel, exitPanel;
    private JLabel titleLabel;
    private JButton startGameButton, playWithComputerButton, exitButton, ConnectButton, loadButton;
    private JComboBox modesComboBox;
    private GameMode mode;
    private FileHandler handler;
    private NetworkManager connector;
    private boolean maximized;
    private GUIBoard board;
    private boolean isComputerPlayer;

    public GUIMenu(boolean maximized){}

    private void frameConfig(){}
    private void initComponents(){}
    private void createLayout(){}
    private void generateTitlePanel(){}
    private void generateOptionsPanel(){}
    private void generateExitPanel(){}
    private void generateLevelComboBox(){}
    private void generateStyledButtons(){}
    private void StartGame(){}
    private void ExitGame(){}
    private void playWithComputer(){}
    private void ConnectGame(){}
    private void LoadGame(){}
    private boolean isMaximized(){return maximized;}
}
