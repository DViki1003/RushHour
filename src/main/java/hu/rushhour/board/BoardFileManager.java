package hu.rushhour.board;

import hu.rushhour.model.Orientation;
import hu.rushhour.model.Position;
import hu.rushhour.model.Vehicle;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class BoardFileManager {

    public record SavedGameState(Board board, String playerName) {
    }

    public Board loadFromTxt(Path path) throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String sizeLine = reader.readLine();
            String exitsLine = reader.readLine();
            if (sizeLine == null || exitsLine == null) {
                throw new IllegalArgumentException("Hiányos pályafájl fejléc.");
            }
            String[] dims = sizeLine.trim().split("\\s+");
            int rows = Integer.parseInt(dims[0]);
            int cols = Integer.parseInt(dims[1]);

            String[] exits = exitsLine.trim().split("\\s+");
            Position exitA = Position.fromNotation(exits[0]);
            Position exitB = Position.fromNotation(exits[1]);

            List<Vehicle> vehicles = new ArrayList<>();
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank() || line.startsWith("#")) {
                    continue;
                }
                String[] parts = line.trim().split("\\s+");
                String id = parts[0];
                Position topLeft = Position.fromNotation(parts[1]);
                int length = Integer.parseInt(parts[2]);
                Orientation orientation = Orientation.valueOf(parts[3].toUpperCase());
                vehicles.add(new Vehicle(id, topLeft, length, orientation));
            }
            return new Board(rows, cols, vehicles, exitA, exitB);
        }
    }

    public void saveToTxt(Board board, Path path) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(path)) {
            writer.write(board.getRows() + " " + board.getCols());
            writer.newLine();
            writer.write(board.getExitA().toNotation() + " " + board.getExitB().toNotation());
            writer.newLine();
            for (Vehicle v : board.getVehicles()) {
                writer.write(String.format("%s %s %d %s",
                        v.getId(),
                        v.getTopLeft().toNotation(),
                        v.getLength(),
                        v.getOrientation().name()));
                writer.newLine();
            }
        }
    }

    public void saveToXml(Board board, String playerName, Path path) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document doc = builder.newDocument();

        Element root = doc.createElement("rushHourGame");
        root.setAttribute("playerName", playerName);
        root.setAttribute("rows", String.valueOf(board.getRows()));
        root.setAttribute("cols", String.valueOf(board.getCols()));
        root.setAttribute("exitA", board.getExitA().toNotation());
        root.setAttribute("exitB", board.getExitB().toNotation());
        doc.appendChild(root);

        for (Vehicle v : board.getVehicles()) {
            Element vElem = doc.createElement("vehicle");
            vElem.setAttribute("id", v.getId());
            vElem.setAttribute("pos", v.getTopLeft().toNotation());
            vElem.setAttribute("length", String.valueOf(v.getLength()));
            vElem.setAttribute("orientation", v.getOrientation().name());
            root.appendChild(vElem);
        }

        Transformer transformer = TransformerFactory.newInstance().newTransformer();
        transformer.setOutputProperty(OutputKeys.INDENT, "yes");
        transformer.transform(new DOMSource(doc), new StreamResult(path.toFile()));
    }

    public SavedGameState loadFromXml(Path path) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document doc = builder.parse(path.toFile());
        Element root = doc.getDocumentElement();

        String playerName = root.getAttribute("playerName");
        int rows = Integer.parseInt(root.getAttribute("rows"));
        int cols = Integer.parseInt(root.getAttribute("cols"));
        Position exitA = Position.fromNotation(root.getAttribute("exitA"));
        Position exitB = Position.fromNotation(root.getAttribute("exitB"));

        List<Vehicle> vehicles = new ArrayList<>();
        NodeList nodes = root.getElementsByTagName("vehicle");
        for (int i = 0; i < nodes.getLength(); i++) {
            Element el = (Element) nodes.item(i);
            vehicles.add(new Vehicle(
                    el.getAttribute("id"),
                    Position.fromNotation(el.getAttribute("pos")),
                    Integer.parseInt(el.getAttribute("length")),
                    Orientation.valueOf(el.getAttribute("orientation"))
            ));
        }
        Board board = new Board(rows, cols, vehicles, exitA, exitB);
        return new SavedGameState(board, playerName);
    }
}