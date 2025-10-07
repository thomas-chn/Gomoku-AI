package TP_GOMOKU_COHEN.gamecore;

import java.util.Arrays;
import java.io.File;

import TP_GOMOKU_COHEN.gamecore.enums.TileState;

public class GomokuBoardStorage {

    // Coordonnées de la 1ère case de chacun des 9 chunks
    private static final Coords[] chunckPositions = {
        new Coords(5, 5),
        new Coords(0, 5),
        new Coords(10, 5),
        new Coords(5, 0),
        new Coords(5, 10),
        new Coords(0, 0),
        new Coords(10, 0),
        new Coords(0, 10),
        new Coords(10, 10)
    };

    private static final String dataFolderName = "data";

    private static final java.io.RandomAccessFile[] files = new java.io.RandomAccessFile[225];

    /** Convertir une liste de 8 bits en byte
     * @param bits Liste de 8 bits sous forme de booléens
     * @return Byte correspondant aux bits fournis
     */
    private static byte getByteFromBits(boolean[] bits) {
        if (bits.length != 8){
            return 0;
        }

        byte result = 0;
        for (int bit = 0; bit < 8; bit++){
            if (bits[bit]){
                result |= (1 << (7 - bit));
            }
        }

        return result;
    }
    
    /** Convertir un byte en liste de 8 bits
     * @param b Byte à convertir
     * @return Liste de 8 bits correspondant au byte fourni
     */
    private static boolean[] getBitsFromByte(byte b) {
        boolean[] bits = new boolean[8];
        for (int i = 0; i < 8; i++){
            bits[i] = (b & (1 << (7 - i))) != 0;
        }

        return bits;
    }

    /** Convertir un entier en tableau de bytes
     * @param value Entier à convertir
     * @return Tableau de 4 bytes correspondant à l'entier fourni
     */
    private static byte[] getBytesFromInt(int value){
        return new byte[] {
            (byte) (value >> 24),
            (byte) (value >> 16),
            (byte) (value >> 8),
            (byte) value
        };
    }

    private static int getIntFromBytes(byte[] bytes){
        return ((bytes[0] & 0xFF) << 24) | 
        ((bytes[1] & 0xFF) << 16) | 
        ((bytes[2] & 0xFF) << 8) | 
         (bytes[3] & 0xFF);
    }

    /** Convertir un plateau de jeu en tableau de bytes
     * @param board Plateau de jeu à convertir
     * @return Tableau de 57 bytes correspondant au plateau de jeu
     */
    public static byte[] getBytesFromBoard(GomokuBoard board) {
        byte[] bytes = new byte[57];
        int byteIndex = 0;

        boolean[] currentByteBits = new boolean[8];
        int currentByteBitIndex = 0;

        // Parcours des 9 chunks
        for (int i = 0; i < 9; i++){
            Coords chunkPosition = chunckPositions[i];
            
            // Parcours des 5x5 cases de chaque chunk
            for (int y = 0; y < 5; y++){
                for (int x = 0; x < 5; x++){
                    TileState tileState = board.get(chunkPosition.column + x, chunkPosition.row + y);

                    currentByteBits[currentByteBitIndex] = tileState != TileState.Empty;
                    currentByteBits[currentByteBitIndex + 1] = tileState == TileState.White;

                    if (currentByteBitIndex == 6){ // Si le byte est complet
                        bytes[byteIndex] = getByteFromBits(currentByteBits);
                        byteIndex++;
                        currentByteBitIndex = 0;
                    } else {
                        currentByteBitIndex += 2;
                    }

                }
            }
        }
        
        // Remplir les derniers bits du dernier byte avec des 0
        for (int i = currentByteBitIndex; i < 8; i++){
            currentByteBits[i] = false;
        }

        bytes[byteIndex] = getByteFromBits(currentByteBits);

        return bytes;

    }
    
    /** Convertir un tableau de bytes en plateau de jeu
     * @param bytes Tableau de 57 bytes à convertir
     * @return Plateau de jeu correspondant aux bytes fournis
     */
    public static GomokuBoard getBoardFromBytes(byte[] bytes) {
        GomokuBoard board = new GomokuBoard();

        int byteIndex = 0;
        int currentByteBitIndex = 0;
        boolean[] currentByteBits = new boolean[8];

        // Parcours des 9 chunks
        for (int i = 0; i < 9; i++){
            Coords chunkPosition = chunckPositions[i];
            
            // Parcours des 5x5 cases de chaque chunk
            for (int y = 0; y < 5; y++){
                for (int x = 0; x < 5; x++){
                    if (currentByteBitIndex == 0){
                        currentByteBits = new boolean[8];
                        currentByteBits = getBitsFromByte(bytes[byteIndex]);
                        byteIndex++;
                    }

                    TileState tileState = currentByteBits[currentByteBitIndex] ? (currentByteBits[currentByteBitIndex+1] ? TileState.White : TileState.Black) : TileState.Empty;

                    board.set(chunkPosition.column + x, chunkPosition.row + y, tileState);

                    if (currentByteBitIndex == 6){
                        currentByteBitIndex = 0;
                    } else {
                        currentByteBitIndex += 2;
                    }
                }
            }
        }

        return board;
    }

    /** Obtenir le nombre de pièces sur le plateau
     * @param board Plateau de jeu
     * @return Nombre de pièces sur le plateau
     */
    public static int getPieceCount(GomokuBoard board){
        int count = 0;
        for (int row = 0; row < GomokuBoard.size; row++){
            for (int column = 0; column < GomokuBoard.size; column++){
                if (board.get(column, row) != TileState.Empty){
                    count++;
                }
            }
        }
        return count;
    }
    
    /**
     * Réinitialiser le stockage
     */
    public static void resetStorage(){
        // Supprimer le dossier data si il existe
        File dataFolder = new File(dataFolderName);
        if (dataFolder.exists()){
            File[] files = dataFolder.listFiles();
            if (files != null){
                for (File file : files){
                    file.delete();
                }
            }
        }
    }

    /**
     * Initialiser le stockage
    */
    public static void initStorage(){
        File dataFolder = new File(dataFolderName);
        if (!dataFolder.exists()){
            dataFolder.mkdir();
        }

        for (int i = 1; i <= 225; i++){
            String fileName = dataFolderName + "/" + i + ".dat";

            try {
                files[i-1] = new java.io.RandomAccessFile(fileName, "rw");
            } catch (Exception e){
                e.printStackTrace();
            }
        }
    }

    /**
     * Sauvegarder un plateau de jeu
     * @param board Plateau de jeu à sauvegarder
     * @param score Score du plateau
     */
    public static void saveBoard(GomokuBoard board, int score){
        byte[] bytes = getBytesFromBoard(board);
        int pieceCount = getPieceCount(board);

        try {
            java.io.RandomAccessFile file = files[pieceCount-1];
            file.seek(file.length()); // Se placer à la fin du fichier
            file.write(bytes); // Écrire les données du plateau
            file.write(getBytesFromInt(score)); // Écrire le score
        } catch (Exception e){
            e.printStackTrace();
        }        
    }

    /**
     * Obtenir l'indice d'un plateau de jeu dans le fichier de stockage correspondant
     * @param board Plateau de jeu
     * @return Indice du plateau dans le stockage, -1 si le plateau n'est pas trouvé
     */
    public static int getBoardDataIndex(GomokuBoard board){
        int pieceCount = getPieceCount(board);
        if (pieceCount == 0){
            return -1;
        }

        byte[] currentBytes = getBytesFromBoard(board);

        try {
            java.io.RandomAccessFile file = files[pieceCount-1];
            file.seek(0);

            byte[] bytes = new byte[57];
            byte[] scoreBytes = new byte[4];

            int index = 0;
            boolean found = false;
            while (file.read(bytes) != -1){
                file.read(scoreBytes);
                
                if (Arrays.equals(bytes, currentBytes)){
                    found = true;
                    break;
                }

                index++;
            }

            if (found){
                return index;
            } else {
                return -1;
            }
        } catch (Exception e){
            e.printStackTrace();
            return -1;
        }
    }

    /**
     * Obtenir le score d'un plateau de jeu
     * @param board Plateau de jeu
     * @param index Indice du plateau dans le fichier de stockage correspondant
     * @return Score du plateau
     */
    public static int getScore(GomokuBoard board, int index){
        int pieceCount = getPieceCount(board);
        
        try {
            java.io.RandomAccessFile file = files[pieceCount-1];

            byte[] bytes = new byte[57];
            byte[] scoreBytes = new byte[4];

            int firstByteIndex = index * 61;
            file.seek(firstByteIndex);

            file.read(bytes);
            file.read(scoreBytes);

            return getIntFromBytes(scoreBytes);

        } catch (Exception e){
            e.printStackTrace();
            throw new RuntimeException("Error while reading file");
        }
    }
}
