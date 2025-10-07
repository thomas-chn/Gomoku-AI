package TP_GOMOKU_COHEN.controllers.ai;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import TP_GOMOKU_COHEN.gamecore.Coords;
import TP_GOMOKU_COHEN.gamecore.TileScore;
import TP_GOMOKU_COHEN.gamecore.GomokuBoard;
import TP_GOMOKU_COHEN.gamecore.enums.Player;
import TP_GOMOKU_COHEN.gamecore.enums.TileState;

/*
   NON UTILISÉ CAR PAS PERFORMANT DU TOUT
   Le multithreading parallélise les calculs mais empêche l'optimisation du minimax avec l'élagage alpha-beta
*/

/**Représente une intelligence artificielle utilisant un algorithme minimax pour joueur au Gomoku en utilisant plusieurs threads*/
public abstract class ThreadedMinimaxAI extends MinimaxAI {

    public ThreadedMinimaxAI(int minimaxDepth){
        super(minimaxDepth);
    }

    private ExecutorService executor; // Permet de gérer les threads

    @Override
    public Coords getBestMove(GomokuBoard board, Player ia){
        TileState playerState = (ia == Player.White) ? TileState.White : TileState.Black;
        Coords[] moves = getAvailableMoves(board, ia);

        executor = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors()); // Créer un pool de threads

        List<CompletableFuture<TileScore>> moveScores = new ArrayList<>(); // Liste des scores de chaque coup

        for (Coords move : moves){

            CompletableFuture<TileScore> future = CompletableFuture.supplyAsync(() -> {
                GomokuBoard clonedBoard = board.clone(); // Dupliquer le plateau pour éviter les conflits de threads
                clonedBoard.set(move, playerState); // Jouer le coup
                int moveScore = getMinimaxScore(minimaxDepth-1, Integer.MIN_VALUE, Integer.MAX_VALUE, false, clonedBoard, ia); // Calculer le score

                return new TileScore(move, moveScore); // Retourner le coup et son score
            }, executor);
    
            moveScores.add(future);
        }

        int bestScore = Integer.MIN_VALUE;
        Coords bestMove = new Coords();

        // Récupérer les résultats et déterminer le meilleur coup
        for (CompletableFuture<TileScore> future : moveScores) {
            try {
                TileScore result = future.get(); // Attendre la complétion du calcul du score
                if (result.score > bestScore) { // Comparer le score avec le meilleur score actuel
                    bestScore = result.score; // Mettre à jour le meilleur score
                    bestMove = result.coords; // Mettre à jour le meilleur coup
                }
            } catch (InterruptedException | ExecutionException e) {
                e.printStackTrace();
            }
        }

        executor.shutdown(); // Arrêter le pool de threads

        return bestMove; // Retourner le meilleur coup trouvé
    }
}

