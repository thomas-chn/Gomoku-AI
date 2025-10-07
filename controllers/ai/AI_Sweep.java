package TP_GOMOKU_COHEN.controllers.ai;

import java.util.ArrayDeque;
import java.util.Arrays;

import TP_GOMOKU_COHEN.gamecore.Array2D;
import TP_GOMOKU_COHEN.gamecore.Coords;
import TP_GOMOKU_COHEN.gamecore.GomokuBoard;
import TP_GOMOKU_COHEN.gamecore.TileScore;
import TP_GOMOKU_COHEN.gamecore.Utils;
import TP_GOMOKU_COHEN.gamecore.enums.Player;
import TP_GOMOKU_COHEN.gamecore.enums.TileState;


public class AI_Sweep extends MinimaxAI {

    /**Ratio d'agressivité de l'IA*/
    public double aiScoreRatio = 0.8;

    /**Indique si le score doit être ajusté avec une reconnaissance de patterns*/
    public boolean enablePatternMatching = false;

    /**Crée une IA Sweep avec une profondeur de recherche minimax donnée
     * @param minimaxDepth Profondeur de recherche minimax
     */
    public AI_Sweep(int minimaxDepth){
        super(minimaxDepth);
    }

    /**Calcule le score de chaque case du plateau pour un joueur donné
     * @param board Plateau de jeu
     * @param player Joueur pour lequel calculer le score
     * @return Tableau des scores de chaque case
    */
    public Array2D<Integer> getScoreBoard(GomokuBoard board, Player player){
        Array2D<Integer> scoreBoard = new Array2D<Integer>(GomokuBoard.size, GomokuBoard.size, 0); // Initialise les scores à 0
        ArrayDeque<TileState> tileStatesBuffer = new ArrayDeque<>(); // Buffer contenant jusqu'à 5 cases consécutives

        TileState playerState = player == Player.White ? TileState.White : TileState.Black;

        // Oriente le buffer horizontalement et le déplace sur tout le plateau
        for (int y = 0; y < GomokuBoard.size; y++){
            for (int x = 0; x < GomokuBoard.size; x++){
                forwardBuffer(board, playerState, scoreBoard, tileStatesBuffer, x, y, 1, 0);
            }
            tileStatesBuffer.clear(); // Réinitialise le buffer entre chaque ligne
        }

        // Oriente le buffer verticalement et le déplace sur tout le plateau
        for (int x = 0; x < GomokuBoard.size; x++){
            for (int y = 0; y < GomokuBoard.size; y++){
                forwardBuffer(board, playerState, scoreBoard, tileStatesBuffer, x, y, 0, 1);
            }

            tileStatesBuffer.clear(); // Réinitialise le buffer entre chaque colonne
        }
 
        // Oriente le buffer en diagonale haut-gauche/bas-droite et le déplace sur tout le plateau en partant de la ligne 0
        for (int i = 0; i < GomokuBoard.size - 4; i++){ // Pour chaque colonne de départ sauf les 4 dernières (car pas de diagonales de plus de 5 cases)
            for (int j = 0; j < GomokuBoard.size - i; j++){ // Pour chaque indice dans la diagonale

                // Calcule les coordonnées de la case à rajouter au buffer
                int x = i + j;
                int y = j;

                forwardBuffer(board, playerState, scoreBoard, tileStatesBuffer, x, y, 1, 1);
            }
            tileStatesBuffer.clear(); // Réinitialise le buffer entre chaque diagonale
        }

        // Oriente le buffer en diagonale haut-gauche/bas-droite et le déplace sur tout le plateau en partant de la colonne 0
        for (int i = 1; i < GomokuBoard.size - 4; i++){ // Pour chaque ligne de départ sauf les 4 dernières (car pas de diagonales de plus de 5 cases)
            for (int j = 0; j < GomokuBoard.size - i; j++){ // Pour chaque indice dans la diagonale

                // Calcule les coordonnées de la case à rajouter au buffer
                int x = j;
                int y = i + j;

                forwardBuffer(board, playerState, scoreBoard, tileStatesBuffer, x, y, 1, 1);
            }
            tileStatesBuffer.clear(); // Réinitialise le buffer entre chaque diagonale
        }

        // Oriente le buffer en diagonale haut-droite/bas-gauche et le déplace sur tout le plateau en partant de ligne 0
        for (int i = 4; i < GomokuBoard.size; i++){ // Pour chaque colonne de départ sauf les 4 premières (car pas de diagonales de plus de 5 cases)
            for (int j = 0; j <= i; j++){ // Pour chaque indice dans la diagonale

                // Calcule les coordonnées de la case à rajouter au buffer
                int x = i - j;
                int y = j;

                forwardBuffer(board, playerState, scoreBoard, tileStatesBuffer, x, y, -1, 1);
            }
            tileStatesBuffer.clear(); // Réinitialise le buffer entre chaque diagonale
        }
        
        // Oriente le buffer en diagonale haut-droite/bas-gauche et le déplace sur tout le plateau en partant de la colonne 14
        for (int i = 1; i < GomokuBoard.size - 4; i++){ // Pour chaque ligne de départ sauf les 4 dernières (car pas de diagonales de plus de 5 cases)
            for (int j = 0; j < GomokuBoard.size - i; j++){ // Pour chaque indice dans la diagonale

                // Calcule les coordonnées de la case à rajouter au buffer
                int x = GomokuBoard.size - 1 - j;
                int y = i + j;

                forwardBuffer(board, playerState, scoreBoard, tileStatesBuffer, x, y, -1, 1);
            }
            tileStatesBuffer.clear(); // Réinitialise le buffer
        }
        
        return scoreBoard;
    }

    /** Ajoute une case au buffer en simulant un déplacement dans une direction donnée, et calcule le nouveau score de chaque case du buffer
     * @param board Plateau de jeu
     * @param playerState Joueur pour lequel calculer le score
     * @param scoreBoard Tableau des scores de chaque case du plateau
     * @param buffer Deque de 4 éléments maximum contenant uniquement des cases vides ou occupées par le joueur
     * @param x Coordonnée x de la case à ajouter au buffer
     * @param y Coordonnée y de la case à ajouter au buffer
     * @param dx Déplacement horizontal du buffer
     * @param dy Déplacement vertical du buffer
     */
    private void forwardBuffer(GomokuBoard board, TileState playerState, Array2D<Integer> scoreBoard, ArrayDeque<TileState> buffer, int x, int y, int dx, int dy){
        TileState currentTileState = board.get(x, y); // Récupére l'état de la case à ajouter
        
        if (currentTileState != playerState && currentTileState != TileState.Empty){ // Si la case est occupée par l'adversaire
            buffer.clear(); // Vide le buffer
        }
        else {
            buffer.add(currentTileState); // Ajoute la case au buffer

            if (buffer.size() == 5){ // Si le buffer contient 5 éléments (sinon, le buffer n'est pas encore plein et on ne calcule rien)

                int bufferScore = 1; // Score du buffer
                int ownedTileCount = 0; // Nombre de cases du buffer occupées par le joueur

                for (TileState tileState : buffer){ // Pour chaque case du buffer occupée par le joueur
                    if (tileState == playerState){
                        ownedTileCount++;
                        bufferScore += getBufferScore(ownedTileCount); // Augmente le score du buffer en fonction du nombre de cases occupées par le joueur
                    }
                }

                if (ownedTileCount == 5) bufferScore = Integer.MAX_VALUE; // Si le joueur a gagné, lui donner le score maximal


                if (enablePatternMatching){ // Si la reconnaissance de patterns est activée

                    // Si le joueur a 3 pièces entourées de cases vides
                    if (ownedTileCount == 3 && (buffer.peekFirst() == TileState.Empty && buffer.peekLast() == TileState.Empty)){
                        bufferScore *= 4;
                    }

                    // Si le joueur a 3 pièces entourées d'une case vide
                    else if (ownedTileCount == 3 && (buffer.peekFirst() == TileState.Empty || buffer.peekLast() == TileState.Empty)){ 
                        bufferScore *= 3;
                    }
                }


                int counter = 0;
                for (TileState tileState : buffer){ // Pour chaque case du buffer
                    if (tileState == TileState.Empty || tileState == playerState){ // Si la case est vide ou occupée par le joueur
                        int previousTileScore = scoreBoard.get(x+(counter-4)*dx, y+(counter-4)*dy); // Récupère le score précédent de la case
                        scoreBoard.set(x+(counter-4)*dx, y+(counter-4)*dy, Utils.safeAdd(previousTileScore, bufferScore)); // Ajoute le score du buffer à la case
                    }
                    counter++;
                }

                buffer.poll(); // Retire la première case du buffer
            }
        }
    }

    /**Retourne le score à ajouter au buffer en fonction du nombre de cases occupées par le joueur dans le buffer
     * @param ownedTileCount Nombre de cases occupées par le joueur
     * @return Score à ajouter au buffer
     */
    public int getBufferScore(int ownedTileCount){
        return (int)Math.pow(8, ownedTileCount); // Par défaut : 8^ownedTileCount
    }

    @Override
    public Coords[] getAvailableMoves(GomokuBoard board, Player ia){
        Array2D<Integer> aiScoreBoard = getScoreBoard(board, ia); // Calcule le ScoreBoard de l'IA
        Array2D<Integer> opponentScoreBoard = getScoreBoard(board, ia == Player.White ? Player.Black : Player.White); // Calcule le ScoreBoard de l'adversaire

        TileScore[] sortedMoves = new TileScore[GomokuBoard.size * GomokuBoard.size];
        boolean isBoardEmpty = true;

        int index = 0;
        for (int y = 0; y < GomokuBoard.size; y++){
            for (int x = 0; x < GomokuBoard.size; x++){
                if (board.get(x, y) != TileState.Empty){ // Si la case est occupée, passer à la suivante
                    isBoardEmpty = false;
                    continue; 
                }

                int aiScore = (int)(aiScoreRatio*aiScoreBoard.get(x, y)); // Récupère le score de l'IA pour la case
                int opponentScore = opponentScoreBoard.get(x, y); // Récupère le score de l'adversaire pour la case
                int score = Utils.safeAdd(aiScore, opponentScore); // Additionne les scores de l'IA et de l'adversaire

                sortedMoves[index] = new TileScore(new Coords(x, y), score); // Enregistre les coordonnées et le score de la case
                index++;
            }
        }

        // Si le plateau est vide, jouer au centre
        if (isBoardEmpty){
            return new Coords[]{new Coords(GomokuBoard.size/2, GomokuBoard.size/2)};
        }

        sortedMoves = Arrays.copyOf(sortedMoves, index); // Redimensionne le tableau pour enlever les éléments superflus
        Arrays.sort(sortedMoves, (a, b) -> b.score - a.score); // Trie les coups par score décroissant

        // Garde les 50 meilleurs coups
        if (sortedMoves.length > 50){
            sortedMoves = Arrays.copyOf(sortedMoves, 50);
        }

        return Arrays.stream(sortedMoves).map(cellScore -> cellScore.coords).toArray(Coords[]::new); // Retourne les coordonnées des coups
    }

    @Override
    public int evaluateBoard(GomokuBoard board, Player ia){
        int aiScore = 0;
        int opponentScore = 0;

        Array2D<Integer> aiScoreBoard = getScoreBoard(board, ia); // Récupère le ScoreBoard de l'IA
        Array2D<Integer> opponentScoreBoard = getScoreBoard(board, ia == Player.White ? Player.Black : Player.White); // Réupère le ScoreBoard de l'adversaire

        for (int y = 0; y < GomokuBoard.size; y++){
            for (int x = 0; x < GomokuBoard.size; x++){
                if (board.get(x, y) == TileState.Empty) continue; // Si la case est vide, passer à la suivante

                int aiCellScore = aiScoreBoard.get(x, y); // Récupère le score de l'IA pour la case
                int opponentCellScore = opponentScoreBoard.get(x, y); // Récupère le score de l'adversaire pour la case

                aiScore = Utils.safeAdd(aiScore, aiCellScore); // Ajouter le score de la case au score total de l'IA
                opponentScore = Utils.safeAdd(opponentScore, opponentCellScore); // Ajouter le score de la case au score total de l'adversaire
            }
        }

        return Utils.safeAdd((int)(aiScoreRatio*aiScore), -opponentScore); // Retourne la différence de score entre l'IA et l'adversaire;
    }
}