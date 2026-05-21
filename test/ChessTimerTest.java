import logic.ChessTimer;
import logic.GameMode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ChessTimerTest {

    private ChessTimer timer;

    @BeforeEach
    void setUp() {
        timer = new ChessTimer(GameMode.BLITZ); //testy dla trybu blitz, dla innych będą dokładnie takie same
    }

    @Test
    void testInitialTimeFromGameMode() {
        assertEquals(300, timer.getWhiteTime());
        assertEquals(300, timer.getBlackTime());
    }

    @Test
    void testSwitchTimerChangesActivePlayer() {
        assertTrue(timer.isWhiteTimerActive());
        timer.switchTimer();
        assertFalse(timer.isWhiteTimerActive());
    }

    @Test
    void testStartTimerDecrementsTime() throws InterruptedException {
        timer.startTimer();
        Thread.sleep(1000);
        timer.stopTimer();

        if (timer.isWhiteTimerActive()) {
            assertEquals(299, timer.getWhiteTime());
        } else {
            assertEquals(299, timer.getBlackTime());
        }
    }

    @Test
    void testStopTimerPreventsFurtherDecrement() throws InterruptedException {
        timer.startTimer();
        Thread.sleep(1000);
        timer.stopTimer();

        int timeAfterStop = timer.getWhiteTime();

        Thread.sleep(1000);
        assertEquals(timeAfterStop, timer.getWhiteTime());
    }

    @Test
    void testToStringFormat() {
        String output = timer.toString();
        assertTrue(output.contains("White time:"));
        assertTrue(output.contains("Black time:"));
    }
}
