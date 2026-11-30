package hu.rushhour.persistence;

import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HighScoreRepositoryTest {

    @Test
    void testRecordAndQueryWins() {
        String url = "jdbc:h2:mem:test_" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1";
        HighScoreRepository repo = new HighScoreRepository(url);

        repo.recordWin("Anna");
        repo.recordWin("Bela");
        repo.recordWin("Anna");

        Map<String, Integer> scores = repo.getTopScores();
        assertEquals(2, scores.get("Anna"));
        assertEquals(1, scores.get("Bela"));
    }
}