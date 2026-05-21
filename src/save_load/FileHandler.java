package save_load;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import logic.*;
import logic.Pieces.*;

import java.io.*;
import java.lang.reflect.Type;
import java.util.List;

/**
 * Klasa do zapisywania i odczytywania stanu gry do/z pliku JSON.
 */
public class FileHandler {
    private static final Gson gson = new GsonBuilder().setPrettyPrinting()
            .registerTypeAdapter(Piece.class, new PieceAdapter())
            .create();

    /**
     * Zapisuje stan gry do wskazanego pliku.
     *
     * @param state obiekt reprezentujący bieżący stan gry
     * @param file  plik, do którego zapisany zostanie stan gry
     * @throws IOException w przypadku błędów IO lub błędów serializacji
     */
    public static void saveGameState(GameState state, File file) throws IOException {
        try (FileWriter writer = new FileWriter(file)) {
            // Ręczna serializacja dla zachowania spójności serializowania i deserializowania
            JsonObject obj = new JsonObject();

            // Serializacja timera
            JsonObject timerObj = new JsonObject();
            timerObj.addProperty("whiteTime", state.timer().getWhiteTime());
            timerObj.addProperty("blackTime", state.timer().getBlackTime());
            timerObj.addProperty("isWhiteActive", state.timer().isWhiteTimerActive());
            obj.add("timer", timerObj);

            // Serializacja planszy
            JsonObject boardObj = new JsonObject();
            boardObj.add("pieces", serializePieces(state.board().getPieces()));
            boardObj.addProperty("fiftyMoveCounter", state.board().getFiftyMoveCounter());
            obj.add("board", boardObj);

            // Serializacja stanu gry
            obj.add("moveHistory", gson.toJsonTree(state.moveHistory()));
            obj.addProperty("currentPlayerColor", state.currentPlayerColor().name());
            obj.addProperty("gameMode", state.gameMode().name());
            obj.addProperty("gameType", state.gameType().name());
            obj.addProperty("gameOver", state.gameOver());

            gson.toJson(obj, writer);

        } catch (JsonParseException | IllegalArgumentException e) {
            throw new IOException("invalid data while saving state file", e);
        } catch (IOException e) {
            throw new IOException("error writing state file",  e);
        } catch (Exception e) {
            throw new IOException("unexpected error while saving state  file" + e.getMessage(), e);
        }
    }

    /**
     * Wczytuje stan gry z pliku.
     *
     * @param file plik zawierający zapisany stan gry
     * @return obiekt save_load.GameState odtworzony z pliku
     * @throws IOException w przypadku błędów IO lub błędów deserializacji
     */
    public static GameState loadGameState(File file) throws IOException {
        try (FileReader reader = new FileReader("rsc/game_state.json")) {
            JsonObject obj = gson.fromJson(reader, JsonObject.class);

            // Deserializacja timera
            JsonObject timerObj = obj.getAsJsonObject("timer");
            ChessTimer timer = new ChessTimer(
                    timerObj.get("whiteTime").getAsInt(),
                    timerObj.get("blackTime").getAsInt(),
                    timerObj.get("isWhiteActive").getAsBoolean()
            );

            // Deserializacja planszy
            Board board = new Board();
            Piece[][] pieces = deserializePieces(obj.getAsJsonObject("board").getAsJsonArray("pieces"));
            board.setFiftyMoveCounter(obj.getAsJsonObject("board").get("fiftyMoveCounter").getAsInt());
            board.setPieces(pieces);    // ustawienie figur na planszy

            // Deserializacja stanu gry
            List<Move> moveHistory = gson.fromJson(obj.get("moveHistory"),
                    new TypeToken<List<Move>>(){}.getType());
            ChessColor currentPlayerColor = ChessColor.valueOf(obj.get("currentPlayerColor").getAsString());
            GameMode gameMode = GameMode.valueOf(obj.get("gameMode").getAsString());
            GameType gameType = GameType.valueOf(obj.get("gameType").getAsString());
            boolean gameOver = obj.get("gameOver").getAsBoolean();

            return new GameState(
                    board,
                    timer,
                    moveHistory,
                    currentPlayerColor,
                    gameMode,
                    gameType,
                    gameOver,
                    board.getFiftyMoveCounter()
            );
        // Opakowanie wszystkich błędów w IOException
        } catch(FileNotFoundException e) {
            throw new IOException("file " + file + " not found", e);
        } catch (JsonParseException | IllegalArgumentException e) {
            throw new IOException("invalid file " + file, e);
        } catch (IOException e) {
            throw new IOException("error reading file " + file, e);
        } catch(Exception e) {
            throw new IOException(e.getMessage(), e);
        }
    }

    private static JsonArray serializePieces(Piece[][] pieces) {
        JsonArray array = new JsonArray();
        for (Piece[] row : pieces) {
            JsonArray rowArray = new JsonArray();
            for (Piece piece : row) {
                rowArray.add(piece != null ? gson.toJsonTree(piece) : JsonNull.INSTANCE);
            }
            array.add(rowArray);
        }
        return array;
    }

    private static Piece[][] deserializePieces(JsonArray piecesArray) {
        Piece[][] pieces = new Piece[8][8];
        for (int i = 0; i < 8; i++) {
            JsonArray row = piecesArray.get(i).getAsJsonArray();
            for (int j = 0; j < 8; j++) {
                if (!row.get(j).isJsonNull()) {
                    pieces[i][j] = gson.fromJson(row.get(j), Piece.class);
                }
            }
        }
        return pieces;
    }

    private static class PieceAdapter implements JsonDeserializer<Piece> {
        @Override
        public Piece deserialize(JsonElement json, Type type, JsonDeserializationContext context) {
            JsonObject obj = json.getAsJsonObject();
            String typeStr = obj.get("type").getAsString();
            int x = obj.get("PositionX").getAsInt();
            int y = obj.get("PositionY").getAsInt();
            ChessColor color = ChessColor.valueOf(obj.get("color").getAsString());

            Piece piece = createPiece(typeStr, x, y, color);
            piece.hasMoved = obj.has("hasMoved") && obj.get("hasMoved").getAsBoolean();
            return piece;
        }

        private Piece createPiece(String type, int x, int y, ChessColor color) {
            return switch (type) {
                case "Pawn" -> new Pawn(x, y, color);
                case "Rook" -> new Rook(x, y, color);
                case "Bishop" -> new Bishop(x, y, color);
                case "Knight" -> new Knight(x, y, color);
                case "Queen" -> new Queen(x, y, color);
                case "King" -> new King(x, y, color);
                default -> throw new IllegalArgumentException("Unknown piece type: " + type);
            };
        }
    }
}