package TP_GOMOKU_COHEN.controllers.ai;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

import TP_GOMOKU_COHEN.gamecore.Coords;
import TP_GOMOKU_COHEN.gamecore.GomokuBoard;
import TP_GOMOKU_COHEN.gamecore.Utils;
import TP_GOMOKU_COHEN.gamecore.enums.Player;
import TP_GOMOKU_COHEN.gamecore.enums.TileState;


// IA dépréciée, utiliser AI_Sweep à la place

public class AI_Star extends MinimaxAI {

    /**Ratio d'agressivité de l'IA*/
    public double aiScoreRatio = 0.5;

    /**Crée une IA Star avec une profondeur de recherche minimax donnée
     * @param minimaxDepth Profondeur de recherche minimax
     */
    public AI_Star(int minimaxDepth){
        super(minimaxDepth);
    }

    @Override
    public int evaluateBoard(GomokuBoard board, Player ai){
        TileState aiState = ai == Player.White ? TileState.White : TileState.Black;

        TileState currentTileState; // Pour stocker l'état de la case testée
        Coords tempTileCoords = new Coords(); // Pour stocker les coordonnées d'une case temporairement
        TileState tempTileState; // Pour stocker l'état de la case temporaire

        int aiScore = 0; // Initialise le score de l'IA
        int opponentScore = 0; // Initialise le score de l'adversaire

        boolean hasPlayerWon = false;

        main_loop:
        for (int row = 0; row < GomokuBoard.size; row++){
            for (int column = 0; column < GomokuBoard.size; column++){
                
                currentTileState = board.get(column, row); // Récupère l'état de la case actuelle

                if (currentTileState != TileState.Empty){ // Si la case n'est pas vide

                    int cellScore = 0; // Initialise le score de la case

                    // Pour chaque direction possible
                    for (int dy = -1; dy <= 1; dy++){
                        for (int dx = -1; dx <= 1; dx++){
                            if (dy != 0 || dx != 0){

                                int directionScore = 0; // Initialise le score de la direction
                                hasPlayerWon = true;

                                for (int step = 1; step <= 4; step++){ // Pour chaque pas allant de 1 à 4

                                    // Déplace la case temporaire d'un pas dans la direction actuelle par rapport à la case actuelle
                                    tempTileCoords.row = row + dy * step;
                                    tempTileCoords.column = column + dx * step;

                                    // Si on sort du plateau, la direction ne rapporte rien
                                    if (!board.areCoordsValid(tempTileCoords)){
                                        directionScore = 0;
                                        hasPlayerWon = false;
                                        break;
                                    }

                                    tempTileState = board.get(tempTileCoords); // Récupère l'état de la case temporaire

                                    // Si la case temporaire est alliée, ajouter des points à la direction
                                    if (tempTileState == currentTileState){
                                        directionScore += 2;
                                        directionScore *= 2;
                                    }

                                    // Si la case temporaire est vide, ajouter un point à la direction
                                    else if (tempTileState == TileState.Empty){
                                        directionScore += 1;
                                        hasPlayerWon = false;
                                    }

                                    // Si la case temporaire est occupée par l'adversaire, la direction ne rapporte rien et on arrête de tester la direction
                                    else {
                                        directionScore = 0;
                                        hasPlayerWon = false;
                                        break;
                                    }

                                    // Lire la documentation pour plus d'explications sur la distribution des points
                                }

                                // Si un joueur a gagné, lui donner le nombre de points max et arrêter d'évaluer le plateau
                                if (hasPlayerWon){
                                    if (currentTileState == aiState) aiScore = Integer.MAX_VALUE;
                                    else opponentScore = Integer.MAX_VALUE;

                                    break main_loop;
                                }

                                // Déplace la case temporaire d'un pas dans la direction opposée par rapport à la case actuelle
                                tempTileCoords.row = row - dy;
                                tempTileCoords.column = column - dx;

                                // Si la case temporaire est valide et vide, ajouter des points à la direction selon la disposition des pièces
                                if (board.areCoordsValid(tempTileCoords) && board.get(tempTileCoords) == TileState.Empty){
                                    
                                    // Configuration [Vide, Joueur, Joueur, Joueur, Joueur, Vide]
                                    if (directionScore == 29){
                                        directionScore = 500;
                                    }

                                    // Configurations avec 3 pièces dans la direction
                                    else if (directionScore == 14 || directionScore == 15 || directionScore == 17){
                                        directionScore = 100;
                                    }

                                }

                                cellScore = Utils.safeAdd(cellScore, directionScore); // Ajoute le score de la direction au score total de la case
                            }
                        }
                    }
                    
                    // Ajoute le score de la case au score total du joueur possédant la case
                    if (currentTileState == aiState) aiScore = Utils.safeAdd(aiScore, cellScore);
                    else opponentScore = Utils.safeAdd(opponentScore, cellScore);
                }
            }
        }

        int boardScore = 0; // Initialise le score du plateau

        if (aiScore == Integer.MAX_VALUE) boardScore = Integer.MAX_VALUE; // Si l'IA a gagné, alors le score total est MAX_VALUE
        else if (opponentScore == Integer.MAX_VALUE) boardScore = Integer.MIN_VALUE; // Si l'adversaire a gagné, alors le score total est MIN_VALUE
        else boardScore = (int)(aiScoreRatio * aiScore - opponentScore); // Si personne n'a gagné, alors le score total est la différence entre le score de l'IA et celui de l'adversaire

        return boardScore; // Retourne le score total
    }

    @Override
    public Coords[] getAvailableMoves(GomokuBoard board, Player ai){
        Coords currentCellCoords = new Coords();

        TileState aiState = ai == Player.White ? TileState.White : TileState.Black;
        
        Map<Coords, Integer> moves = new HashMap<>();

        // Pour chaque case vide du plateau
        for (currentCellCoords.row = 0; currentCellCoords.row < GomokuBoard.size; currentCellCoords.row++){
            for (currentCellCoords.column = 0; currentCellCoords.column < GomokuBoard.size; currentCellCoords.column++){
                if (board.get(currentCellCoords) == TileState.Empty){
                    
                    // Évalue le coup
                    board.set(currentCellCoords, aiState);
                    int score = evaluateBoard(board, ai);
                    board.set(currentCellCoords, TileState.Empty);

                    moves.put(currentCellCoords.clone(), score); // Enregistre le coup et son score dans la liste des coups
                }
            }
        }

        Stream<Map.Entry<Coords, Integer>> sorted = moves.entrySet().stream().sorted(Collections.reverseOrder(Map.Entry.comparingByValue())); // Trie les coups par score décroissant

        return sorted.map(Map.Entry::getKey).toArray(Coords[]::new); // Retourne les coordonnées des coups triés
    }
}
