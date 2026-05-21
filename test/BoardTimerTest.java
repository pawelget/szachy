import logic.ChessTimer;
import logic.GameMode;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class BoardTimerTest {

    private ChessTimer timer;

    @BeforeEach
    public void setUp() {
        timer = new ChessTimer(GameMode.BLITZ);
    }

    @AfterEach
    public void tearDown() {
        timer.stopTimer();
    }

    @Test
    public void testInitialTime() {
        assertEquals(300, timer.getWhiteTime());
        assertEquals(300, timer.getBlackTime());
    }

    @Test
    public void testWhiteTimerDecreases() throws InterruptedException {
        timer.startTimer();
        Thread.sleep(2000);
        timer.stopTimer();

        int whiteTime = timer.getWhiteTime();
        assertTrue(whiteTime <= 298 && whiteTime >= 297, "White time should decrease by ~2 seconds");
        assertEquals(300, timer.getBlackTime(), "Black time should stay the same");
    }


    @Test
    public void testNoNegativeTime() throws InterruptedException {
        ChessTimer shortTimer = new ChessTimer(2, 2, true);
        shortTimer.startTimer();
        Thread.sleep(5000); // czekamy więcej niż dostępny czas
        shortTimer.stopTimer();

        assertEquals(0, shortTimer.getWhiteTime());
        assertEquals(2, shortTimer.getBlackTime()); // czarny się nie ruszał
    }
}