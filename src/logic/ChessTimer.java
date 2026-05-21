package logic;

import java.util.Timer;
import java.util.TimerTask;

/**
 * Klasa odpowiadająca za obsługę zegara szachowego dla dwóch graczy.
 * Umożliwia start, zatrzymanie i przełączanie aktywnego gracza.
 */
public class ChessTimer {
    public int whiteTime, blackTime;
    public boolean isWhiteActive;
    private final transient Timer timer;
    private transient TimerTask currentTask;

    /**
     * Konstruktor inicjujący zegar na podstawie trybu gry.
     *
     * @param mode tryb gry (np. BULLET, BLITZ itd.), zawiera czas startowy.
     */
    public ChessTimer(GameMode mode) {
        this(mode.getTime(), mode.getTime(), true);
    }

    // gdy stan gry wczytywany z pliku
    /**
     * Konstruktor używany przy wczytywaniu stanu gry z pliku.
     *
     * @param whiteTime     czas białego gracza (w sekundach)
     * @param blackTime     czas czarnego gracza (w sekundach)
     * @param isWhiteActive czy biały gracz jest aktualnie aktywny
     */
    public ChessTimer(int whiteTime, int blackTime, boolean isWhiteActive) {
        this.whiteTime = whiteTime;
        this.blackTime = blackTime;
        this.timer = new Timer(true);
        this.isWhiteActive = isWhiteActive;
    }

    /**
     * Uruchamia zegar i rozpoczyna odliczanie czasu dla aktywnego gracza.
     */
    public void startTimer() {
        stopTimer(); // zatrzymaj poprzedni timer jeśli istnieje

        currentTask = new TimerTask() {
            @Override
            public void run() {
                if (isWhiteActive) {
                    if (whiteTime > 0) whiteTime--;
                } else {
                    if (blackTime > 0) blackTime--;
                }
            }
        };

        timer.scheduleAtFixedRate(currentTask, 1000, 1000); // Co 1 sekundę
    }

    /**
     * Zatrzymuje działający zegar.
     */
    public void stopTimer(){
        if (currentTask != null) {
            currentTask.cancel();
        }
    }

    /**
     * Przełącza aktywnego gracza i restartuje zegar.
     */
    public void switchTimer(){
        isWhiteActive = !isWhiteActive;
        startTimer(); // restart timera dla kolejnego gracza
    }

    /**
     * Sprawdza, czy aktualnie aktywny jest zegar białego gracza.
     *
     * @return true jeśli aktywny jest biały, false w przeciwnym wypadku.
     */
    public boolean isWhiteTimerActive(){
        return isWhiteActive;
    }

    public int getWhiteTime() {return whiteTime;}
    public int getBlackTime() {return blackTime;}

    @Override
    public String toString() {
        return "White time: " + whiteTime + "s" +
                System.lineSeparator() +
                "Black time: " + blackTime + "s";
    }

    public static void main(String[] args) throws InterruptedException {
        ChessTimer timer = new ChessTimer(GameMode.BULLET);
        timer.startTimer();
        Thread.sleep(3000); // 3s
        System.out.println("White time after 3s: " + timer.getWhiteTime() + "s");
        System.out.println("Black time after 3s: " + timer.getBlackTime() + "s");
        System.out.println("Switching timer");
        timer.switchTimer();
        Thread.sleep(3000);
        System.out.println("White time after next 3s: " + timer.getWhiteTime() + "s");
        System.out.println("Black time after next 3s: " + timer.getBlackTime() + "s");
        System.out.println("Switching timer");
        timer.switchTimer();
        Thread.sleep(3000);
        System.out.println("White time after 3s: " + timer.getWhiteTime() + "s");
        System.out.println("Black time after 3s: " + timer.getBlackTime() + "s");
        timer.stopTimer();
        System.out.println("Stopped timer");
        System.out.println(timer);

        Thread.sleep(2000);
        System.out.println("After 2s:");
        System.out.println(timer);

        timer.startTimer();
        System.out.println("Started timer");
        Thread.sleep(3000);
        System.out.println("White time after 3s: " + timer.getWhiteTime() + "s");
        System.out.println("Black time after 3s: " + timer.getBlackTime() + "s");
        timer.stopTimer();
    }


}
