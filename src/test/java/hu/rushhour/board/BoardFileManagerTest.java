package hu.rushhour.board;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BoardFileManagerTest {

    @TempDir
    Path tempDir;

    @Test
    void testSaveAndLoadTxt() throws Exception {
        BoardFileManager manager = new BoardFileManager();
        Board original = Board.createDefault();
        Path txtFile = tempDir.resolve("test_board.txt");

        manager.saveToTxt(original, txtFile);
        Board loaded = manager.loadFromTxt(txtFile);

        assertEquals(original.getRows(), loaded.getRows());
        assertEquals(original.getCols(), loaded.getCols());
        assertEquals(original.getVehicles().size(), loaded.getVehicles().size());
    }

    @Test
    void testLoadInvalidTxtThrowsException() throws Exception {
        BoardFileManager manager = new BoardFileManager();
        Path emptyFile = tempDir.resolve("empty.txt");
        Files.writeString(emptyFile, "");

        assertThrows(IllegalArgumentException.class, () -> manager.loadFromTxt(emptyFile));
    }

    @Test
    void testSaveAndLoadXml() throws Exception {
        BoardFileManager manager = new BoardFileManager();
        Board original = Board.createDefault();
        Path xmlFile = tempDir.resolve("savegame.xml");

        manager.saveToXml(original, "TesztElek", xmlFile);
        BoardFileManager.SavedGameState state = manager.loadFromXml(xmlFile);

        assertEquals("TesztElek", state.playerName());
        assertEquals(original.getVehicles().size(), state.board().getVehicles().size());
    }
}