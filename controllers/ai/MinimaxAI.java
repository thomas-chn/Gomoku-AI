package TP_GOMOKU_COHEN.controllers.ai;

import TP_GOMOKU_COHEN.controllers.PlayerController;
import TP_GOMOKU_COHEN.gamecore.Coords;
import TP_GOMOKU_COHEN.gamecore.GomokuBoard;
import TP_GOMOKU_COHEN.gamecore.GomokuBoardStorage;
import TP_GOMOKU_COHEN.gamecore.enums.Player;
import TP_GOMOKU_COHEN.gamecore.enums.TileState;
import TP_GOMOKU_COHEN.gamecore.enums.WinnerState;

/**Représente une intelligence artificielle utilisant un algorithme minimax pour joueur au Gomoku*/
public abstract class MinimaxAI extends PlayerController {

    /**Profondeur de recherche pour l'algorithme minimax */
    public final int minimaxDepth;

    /**Activer la lecture des résultats du minimax stockés pour accélérer les calculs*/
    public boolean enableReadStorage = false;

    /**Activer l'enregistrement des résultats du minimax minimax pour accélérer les calcul */
    public boolean enableWriteStorage = false;

    /**Crée une IA minimax
     * @param minimaxDepth Profondeur de recherche pour l'algorithme minimax
    */
    public MinimaxAI(int minimaxDepth){
        this.minimaxDepth = minimaxDepth;
    }
    

    /**Calcule le score instantané du plateau pour le joueur indiqué
     * @param board Plateau de jeu
     * @param player Joueur pour lequel calculer le score
     * @return Score du plateau pour le joueur. Integer.MAX_VALUE si le joueur a gagné, Integer.MIN_VALUE si l'adversaire a gagné
    */
    public abstract int evaluateBoard(GomokuBoard board, Player player);

    /**Calcule la liste des coups jouables par le joueur indiqué, triée par ordre de priorité décroissante
     * @param board Plateau de jeu
     * @param player Joueur pour lequel obtenir les coups
     * @return Liste des coups jouables, triée par ordre de priorité décroissante
    */
    public abstract Coords[] getAvailableMoves(GomokuBoard board, Player player); 

    /**Calcule le meilleur coup à jouer d'après le résultat de l'algorithme minimax
     * @param board Plateau de jeu
     * @param player Joueur pour lequel calculer le meilleur coup
     * @return Coordonnées du meilleur coup à jouer
    */
    public Coords getBestMove(GomokuBoard board, Player player){
        if (player == Player.Black) board = board.getSwappedBoard(); // Inverser le plateau pour que l'IA joue toujours les blancs

        int bestScore = Integer.MIN_VALUE; // Score du meilleur coup trouvé
        Coords bestMove = new Coords(); // Coordonnées du meilleur coup trouvé

        int alpha = Integer.MIN_VALUE; // Valeur minimale actuelle pour l'élagage alpha-beta
        int moveScore; // Score du coup actuellement testé

        for (Coords move : getAvailableMoves(board, Player.White)){
            board.set(move, TileState.White); // Jouer le coup
            
            int boardDataIndex = -1; // Indice du plateau dans le stockage
            try {
                boardDataIndex = GomokuBoardStorage.getBoardDataIndex(board); // Récupère l'indice du plateau dans le stockage
            } catch (Exception e) {

            }

            if (enableReadStorage && boardDataIndex != -1){ // Si on doit chercher le score du plateau dans les fichiers de stockage et qu'il est présent
                moveScore = GomokuBoardStorage.getScore(board, boardDataIndex); // Récupère le score du plateau depuis le stockage
            }
            else{
                moveScore = getMinimaxScore(minimaxDepth-1, alpha, Integer.MAX_VALUE, false, board, Player.White); // Calcule le score minimax du coup
                if (enableWriteStorage && boardDataIndex == -1) GomokuBoardStorage.saveBoard(board, moveScore); // Si on doit enregistrer le score du plateau et qu'il n'est pas déjà présent, l'enregistrer
            }

            board.set(move, TileState.Empty); // Annule le coup

            // Met à jour le meilleur coup si le score du coup est supérieur au meilleur score précédent
            if (moveScore > bestScore){
                bestScore = moveScore;
                bestMove = move;
            }

            alpha = Math.max(alpha, moveScore); // Met à jour alpha pour l'élagage
        }

        return bestMove;
    }

    /**Calcule le score du plateau avec l'algorithme minimax
     * @param depth Profondeur de recherche restante
     * @param alpha Valeur minimale actuelle
     * @param beta Valeur maximale actuelle
     * @param maximizingScore true si on cherche à maximiser le score, false si on cherche à minimiser le score
     * @param board Plateau de jeu
     * @param player Joueur pour lequel calculer le score
     * @return Score du plateau pour le joueur
    */
    public int getMinimaxScore(int depth, int alpha, int beta, boolean maximizingScore, GomokuBoard board, Player player){
        if (depth == 0 || board.getWinnerState() != WinnerState.None) return evaluateBoard(board, player); // Si la profondeur est nulle ou qu'un des joueurs a gagné, retourner le instantané immédiat

        TileState playerState;
        TileState opponentState;
        Player opponent;

        if (player == Player.White){
            playerState = TileState.White;
            opponentState = TileState.Black;
            opponent = Player.Black;
        }
        else{
            playerState = TileState.Black;
            opponentState = TileState.White;
            opponent = Player.White;
        }


        if (maximizingScore){ // Si on veut trouver le coup qui rapporte le plus à l'IA
            int maxScore = Integer.MIN_VALUE;

            for (Coords move : getAvailableMoves(board, player)){
                board.set(move, playerState); // Jouer le coup
                int nextScore = getMinimaxScore(depth-1, alpha, beta, false, board, player); // Calculer le score minimal obtenable après le prochain coup de l'adversaire
                board.set(move, TileState.Empty); // Annuler le coup

                maxScore = Math.max(maxScore, nextScore); // Mettre à jour le meilleur score obtenable après le prochain coup de l'adversaire

                if (beta < maxScore) break; // Ne pas tester les autres coups si on a déjà trouvé un meilleur coup

                alpha = Math.max(alpha, maxScore); // Mettre à jour alpha pour l'élagage
            }

            return maxScore;
        }
        else{
            int minScore = Integer.MAX_VALUE;

            for (Coords move : getAvailableMoves(board, opponent)){
                board.set(move, opponentState); // Jouer le coup
                int nextScore = getMinimaxScore(depth-1, alpha, beta, true, board, player); // Calculer le score maximal obtenable après le prochain coup de l'IA
                board.set(move, TileState.Empty); // Annuler le coup

                minScore = Math.min(minScore, nextScore); // Mettre à jour le pire score obtenable après le prochain coup de l'IA

                if (minScore < alpha) break; // Ne pas tester les autres coups si on a déjà trouvé un pire coup

                beta = Math.min(beta, minScore); // Mettre à jour beta pour l'élagage
            }

            return minScore;
        }
    }

    /**Calcule le score du plateau avec l'algorithme minimax
     * @param board Plateau de jeu
     * @param player Joueur pour lequel calculer le score
     * @return Score du plateau pour le joueur
    */
    public int getMinimaxScore(GomokuBoard board, Player player){
        return getMinimaxScore(minimaxDepth, Integer.MIN_VALUE, Integer.MAX_VALUE, false, board, player);
    } 

    @Override
    public Coords play(GomokuBoard board, Player player){
        Coords coords = getBestMove(board, player); // Récupère le meilleur coup à jouer
        if (coords.row == -1) return getAvailableMoves(board, player)[0]; // S'il n'y a pas de meilleur coup (l'ia va forcément perdre), retourner le premier coup disponible
        else return coords; // Si un meilleur coup a été trouvé, le retourner
    }
}

