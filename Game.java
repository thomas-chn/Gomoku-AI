package TP_GOMOKU_COHEN;


import TP_GOMOKU_COHEN.controllers.PlayerController;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

import TP_GOMOKU_COHEN.controllers.HumanPlayer;
import TP_GOMOKU_COHEN.controllers.ai.AI_Sweep;
import TP_GOMOKU_COHEN.controllers.ai.Customizable_AI_Sweep;
import TP_GOMOKU_COHEN.controllers.ai.AI_Star;
import TP_GOMOKU_COHEN.gamecore.Coords;
import TP_GOMOKU_COHEN.gamecore.GomokuBoard;
import TP_GOMOKU_COHEN.gamecore.GomokuBoardStorage;
import TP_GOMOKU_COHEN.gamecore.Utils;
import TP_GOMOKU_COHEN.gamecore.enums.Player;
import TP_GOMOKU_COHEN.gamecore.enums.TileState;
import TP_GOMOKU_COHEN.gamecore.enums.WinnerState;
import TP_GOMOKU_COHEN.tests.Tests;
import TP_GOMOKU_COHEN.tests.ThrowingRunnable;

public class Game {
    
    /**Lancer une partie entre deux joueurs de Gomoku
     * @param player1 Joueur 1
     * @param player2 Joueur 2
     * @param showInConsole Afficher la partie dans la console
     * @param useStorage Utiliser le stockage pour les IA
     * @return Vainqueur de la partie
    */
    public static WinnerState startMatch(PlayerController player1, PlayerController player2, boolean showInConsole){
        GomokuBoardStorage.initStorage();

        GomokuBoard board = new GomokuBoard();
        WinnerState winnerState;
        Player currentPlayer = Player.Black;

        int roundCount = 0;
        
        long player1TotalPlayTime = 0;
        long player2TotalPlayTime = 0;
        long player1LongestPlayTime = 0;
        long player2LongestPlayTime = 0;
        long player1ShortestPlayTime = Long.MAX_VALUE;
        long player2ShortestPlayTime = Long.MAX_VALUE;

        while ((winnerState = board.getWinnerState()) == WinnerState.None){ // Tant que la partie n'est pas finie
            roundCount++;

            if (showInConsole) System.out.println("Tour " + roundCount + ": " + (currentPlayer == Player.White ? "BLANC" : "NOIR"));
            long startTime = System.currentTimeMillis();
            Coords move = currentPlayer == Player.White ? player1.play(board, Player.White) : player2.play(board, Player.Black); // Obtenir le coup du joueur
            long moveDuration = System.currentTimeMillis() - startTime;

            if (currentPlayer == Player.White){
                player1TotalPlayTime += moveDuration;
                player1LongestPlayTime = Math.max(player1LongestPlayTime, moveDuration);
                player1ShortestPlayTime = Math.min(player1ShortestPlayTime, moveDuration);
            }
            else{
                player2TotalPlayTime += moveDuration;
                player2LongestPlayTime = Math.max(player2LongestPlayTime, moveDuration);
                player2ShortestPlayTime = Math.min(player2ShortestPlayTime, moveDuration);
            }

            board.set(move, currentPlayer == Player.White ? TileState.White : TileState.Black); // Jouer le coup

            if (showInConsole) {
                System.out.println("Ligne: " + move.row);
                System.out.println("Colonne: " + move.column);
                System.out.println();
                board.print();
                System.out.println();
            }

            currentPlayer = currentPlayer == Player.White ? Player.Black : Player.White; // Changer de joueur
        }

        if (showInConsole){
            if (winnerState == WinnerState.Tie) System.out.println("Égalité !");
            else System.out.println("Vainqueur: " + (winnerState == WinnerState.White ? "Blanc" : "Noir"));
    
            double movePerPlayer = (double)(roundCount / 2);
            int player1MoveCount = (int)Math.ceil(movePerPlayer);
            int player2MoveCount = (int)Math.floor(movePerPlayer);
    
            System.out.println("\nStatistiques :");
            System.out.println("Blanc: " + player1MoveCount + " coups, " + (player1TotalPlayTime/player1MoveCount) + " ms/coup, " + player1LongestPlayTime + " ms (max), " + player1ShortestPlayTime + " ms (min)");
            System.out.println("Noir: " + player2MoveCount + " coups, " + (player2TotalPlayTime/player2MoveCount) + " ms/coup, " + player2LongestPlayTime + " ms (max), " + player2ShortestPlayTime + " ms (min)");
        }

        return winnerState;
    }

    /**Lancer un entraînement de l'IA Sweep par algorithme génétique
     * @param populationSize Taille de la population
     * @param generationCount Nombre de générations
    */
    public static void startSweepTraining(int populationSize, int generationCount){
        ExecutorService executor = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors()); // Créer un pool de threads
        CompletableFuture<Void>[] futures = new CompletableFuture[populationSize];

        Customizable_AI_Sweep[] population = new Customizable_AI_Sweep[populationSize];

        int matchCount = (int)(populationSize * 0.3); // Chaque IA jouera contre 30% des autres

        // Initialiser la population
        for (int i = 0; i < populationSize; i++){
            population[i] = new Customizable_AI_Sweep(4);
            population[i].enablePatternMatching = true;

            final int index = i;
            futures[i] = CompletableFuture.runAsync(() -> {
                population[index].randomize(); // Définir les valeurs de l'IA de manière aléatoire
    
                // Tant que la logique de l'IA n'est pas bonne, la redéfinir aléatoirement
                boolean isLogicValid = false;
                while (!isLogicValid){
                    try {
                        Tests.testAILogic(population[index]);
                        isLogicValid = true;
                        System.out.println(population[index] + " : Logique valide");
                    } catch (Exception e){
                        population[index].randomize();
                    }
                }
            }, executor);
        }

        // Attendre la fin de toutes les initialisations
        for (int i = 0; i < populationSize; i++){
            futures[i].join();
        }

        for (int generation = 0; generation < generationCount; generation++){
            System.out.println("Génération " + generation + " :");

            // Faire jouer chaque IA contre 30% des autres
            for (int i = 0; i < populationSize; i++){

                final int index = i;

                futures[i] = CompletableFuture.runAsync(() -> {
                    for (int j = 0; j < matchCount; j++){
                        int opponentIndex = (int)(Math.random() * populationSize); // Sélectionner un adversaire aléatoire
                        WinnerState winner = startMatch(population[index], population[opponentIndex], false);

                        if (winner == WinnerState.White){
                            population[index].score += 3;
                            System.out.println(population[index] + " VS " + population[opponentIndex] + " : VICTOIRE");
                        }
                        else if (winner == WinnerState.Black){
                            population[index].score -= 3;
                            System.out.println(population[index]+ " VS " + population[opponentIndex] + " : DÉFAITE");
                        }
                        else{
                            population[index].score += 1;
                            System.out.println(population[index] + " VS " + population[opponentIndex] + " : ÉGALITÉ");
                        }
                    }
                }, executor);
            }

            // Attendre la fin de tous les matchs
            for (int i = 0; i < populationSize; i++){
                futures[i].join();
            }

            // Trier la population par score
            Arrays.sort(population, (a, b) -> b.score - a.score);

            System.out.println("Classement :");
            for (int i = 0; i < populationSize; i++){
                System.out.println(population[i]);
            }
            System.out.println();

            // Faire reproduire les 50% les plus performants entre eux
            System.out.println("Reproduction :");
            for (int i = 0; i < populationSize / 2; i++){
                population[i].score = 0;

                Customizable_AI_Sweep parent1 = population[i];
                Customizable_AI_Sweep parent2 = population[(int)(Math.random() * populationSize / 2)];

                Customizable_AI_Sweep child = new Customizable_AI_Sweep(parent1, parent2);

                boolean isLogicValid = false;
                while (!isLogicValid){
                    try {
                        Tests.testAILogic(child);
                        isLogicValid = true;
                        System.out.println(child + " : Logique valide");
                    } catch (Exception e){
                        child.mutate(0.5);
                    }
                }

                population[i + populationSize / 2] = child;
            }

        }

    }


    public static void main(String[] args) throws Exception{

        // REMARQUE : L'IA la plus aboutie est AI_Sweep en profondeur 4.

        //GomokuBoardStorage.initStorage(); // Initialiser le stockage des plateaux

        //Tests.RunAll(); // Lancer tous les tests unitaires
        //startSweepTraining(20, 5); // Lancer un entraînement de l'IA Sweep par algorithme génétique (20 IA, 5 générations)

        AI_Sweep a = new AI_Sweep(4);
        a.enablePatternMatching = false;
        a.enableWriteStorage = false;
        a.enableReadStorage = false;

        AI_Sweep b = new AI_Sweep(4);
        b.enablePatternMatching = false;
        b.enableWriteStorage = false;
        b.enableReadStorage = false;

        startMatch(a, b, true); // Lancer une partie entre deux IA Sweep
        //startMatch(a, new HumanPlayer(), true); // Lancer une partie entre un joueur humain et une IA Sweep



        // startTime = System.currentTimeMillis();
        // for (int i = 0; i < 100000; i++){
        //     b.evaluateBoard(board, Player.White);
        // }
        // endTime = System.currentTimeMillis();
        // System.out.println("Durée d'évaluation SWEEP: " + (double)(endTime - startTime)/100000 + " ms");
    }

}
