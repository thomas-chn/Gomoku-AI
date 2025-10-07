package TP_GOMOKU_COHEN.tests;

import TP_GOMOKU_COHEN.gamecore.Array2D;
import TP_GOMOKU_COHEN.gamecore.Coords;
import TP_GOMOKU_COHEN.gamecore.GomokuBoard;
import TP_GOMOKU_COHEN.gamecore.Utils;
import TP_GOMOKU_COHEN.gamecore.GomokuBoardStorage;
import TP_GOMOKU_COHEN.gamecore.enums.Player;
import TP_GOMOKU_COHEN.gamecore.enums.TileState;
import TP_GOMOKU_COHEN.gamecore.enums.WinnerState;
import TP_GOMOKU_COHEN.controllers.PlayerController;
import TP_GOMOKU_COHEN.controllers.ai.Customizable_AI_Sweep;;


/**
 * Classe de tests unitaires
 */
public class Tests {

    /**
     * Provoque une exception si la condition n'est pas vraie
     * @param condition Condition à vérifier
     */
    public static void AssertTrue(boolean condition){
        if (!condition){
            throw new RuntimeException("Test failed: Expected true, got false");
        }
    }

    /**
     * Provoque une exception si la condition n'est pas fausse
     * @param condition Condition à vérifier
     */
    public static void AssertFalse(boolean condition){
        if (condition){
            throw new RuntimeException("Test failed: Expected false, got true");
        }
    }

    /**
     * Provoque une exception si les deux objets ne sont pas égaux
     * @param expected Valeur attendue
     * @param actual Valeur obtenue
     */
    public static void AssertEquals(Object expected, Object actual){
        if (!expected.equals(actual)){
            throw new RuntimeException("Test failed:" + " Expected: " + expected + " Got: " + actual);
        }
    }

    /**
     * Provoque une exception si l'objet testé n'est pas dans le tableau des valeurs attendues
     * @param expected Tableau des valeurs attendues
     * @param actual Valeur obtenue
     */
    public static void AssertEquals(Object[] expected, Object actual){
        boolean areEqual = false;

        for (int i = 0; i < expected.length; i++){
            if (expected[i].equals(actual)){
                areEqual = true;
                break;
            }
        }

        if (!areEqual){
            String expectedString = "";
            for (int i = 0; i < expected.length-1; i++){
                expectedString += expected[i] + " or ";
            }
            expectedString += expected[expected.length-1];

            throw new RuntimeException("Test failed:" + " Expected: " + expectedString + " Got: " + actual);
        }

    }

    /**
     * Provoque une exception si les deux objets sont égaux
     * @param notExpected Valeur non attendue
     * @param actual Valeur obtenue
     */
    public static void AssertNotEquals(Object notExpected, Object actual){
        if (notExpected.equals(actual)){
            throw new RuntimeException("Test failed: " + "Expected not " + notExpected + " Got: " + actual);
        }
    }

    /**
     * Provoque une exception si l'objet testé est dans le tableau des valeurs non attendues
     * @param notExpected Tableau des valeurs non attendues
     * @param actual Valeur obtenue
     */
    public static void AssertNotEquals(Object[] notExpected, Object actual){
        boolean areEqual = false;

        for (int i = 0; i < notExpected.length; i++){
            if (notExpected[i].equals(actual)){
                areEqual = true;
                break;
            }
        }

        if (areEqual){
            String expectedString = "";
            for (int i = 0; i < notExpected.length-1; i++){
                expectedString += notExpected[i] + " or ";
            }
            expectedString += notExpected[notExpected.length-1];

            throw new RuntimeException("Test failed:" + " Expected not " + expectedString + " Got: " + actual);
        }

    }


    /**
     * Lance tous les tests unitaires et affiche les résultats
     */
    public static void RunAll() throws Exception{
        ThrowingRunnable[] tests = new ThrowingRunnable[]{
            Tests::testArray2D,
            Tests::testCoords,
            Tests::testUtils,
            Tests::testGomokuBoard,
            Tests::testGomokuBoardStorage
        };

        for (ThrowingRunnable test : tests){
            System.out.println("Running test " + test);
            test.run();
        }

        System.out.println("All tests passed");
    }


    public static void testArray2D(){
        Array2D<Integer> array = new Array2D<>(3, 4, 5);

        AssertEquals(3, array.getWidth());
        AssertEquals(4, array.getHeight());

        AssertEquals(5, array.get(0, 0));
        array.set(0, 0, 1);
        AssertEquals(1, array.get(0, 0));

        AssertTrue(array.areCoordsValid(0, 0));
        AssertTrue(array.areCoordsValid(2, 3));
        AssertFalse(array.areCoordsValid(3, 3));
        AssertFalse(array.areCoordsValid(2, 4));
        AssertFalse(array.areCoordsValid(-1, 0));
        AssertFalse(array.areCoordsValid(0, -1));

        Array2D<Integer> clone = array.clone();
        AssertEquals(3, clone.getWidth());
        AssertEquals(4, clone.getHeight());
        AssertEquals(1, clone.get(0, 0));
        AssertEquals(5, clone.get(1, 1));
    }

    public static void testCoords(){
        Coords coords = new Coords();

        AssertFalse(coords.isDefined());
        coords.column = 1;
        AssertFalse(coords.isDefined());
        coords.row = 2;
        AssertTrue(coords.isDefined());

        Coords clone = coords.clone();
        Coords coords2 = new Coords(1, 2);

        AssertEquals(coords, clone);
        AssertEquals(coords, coords2);

        clone.column = 3;
        coords2.row = 4;

        AssertNotEquals(coords, clone);
        AssertNotEquals(coords, coords2);
        
    }

    public static void testUtils(){
        AssertEquals(3, Utils.safeAdd(1, 2));
        AssertEquals(100, Utils.safeAdd(200, -100));
        AssertEquals(Integer.MAX_VALUE, Utils.safeAdd(Integer.MAX_VALUE, 1));
        AssertEquals(Integer.MAX_VALUE, Utils.safeAdd(1, Integer.MAX_VALUE));
        AssertEquals(Integer.MIN_VALUE, Utils.safeAdd(Integer.MIN_VALUE, -1));
        AssertEquals(Integer.MIN_VALUE, Utils.safeAdd(-1, Integer.MIN_VALUE));
    }

    public static void testGomokuBoard(){
        GomokuBoard board = new GomokuBoard();

        AssertEquals(15, board.getWidth());
        AssertEquals(15, board.getHeight());

        AssertEquals(WinnerState.None, board.getWinnerState());

        board.set(0, 0, TileState.White);
        board.set(1, 0, TileState.White);
        board.set(2, 0, TileState.White);
        board.set(3, 0, TileState.White);
        board.set(4, 0, TileState.White);

        AssertEquals(WinnerState.White, board.getWinnerState());

        board.set(4, 0, TileState.Black);
        board.set(4, 1, TileState.Black);
        board.set(4, 2, TileState.Black);
        board.set(4, 3, TileState.Black);
        board.set(4, 4, TileState.Black);

        AssertEquals(WinnerState.Black, board.getWinnerState());

        GomokuBoard clone = board.clone();
        AssertEquals(WinnerState.Black, clone.getWinnerState());

        GomokuBoard swapped = board.getSwappedBoard();
        AssertEquals(WinnerState.White, swapped.getWinnerState());
        swapped = swapped.getSwappedBoard();
        AssertEquals(WinnerState.Black, swapped.getWinnerState());
    }

    public static void testGomokuBoardStorage(){
        GomokuBoard board = new GomokuBoard();
        board.randomize(0.3, 0.3);

        byte[] bytes = GomokuBoardStorage.getBytesFromBoard(board);
        GomokuBoard board2 = GomokuBoardStorage.getBoardFromBytes(bytes);

        for (int x = 0; x < board.getWidth(); x++){
            for (int y = 0; y < board.getHeight(); y++){
                AssertEquals(board.get(x, y), board2.get(x, y));
            }
        }
    }

    /**
     * Vérifie le bon fonctionnement de l'IA pour des cas basiques
     * @param ai IA à tester
     */
    public static void testAILogic(PlayerController ai){
        GomokuBoard board = new GomokuBoard();

        // Logique simple : Aligner 4 pièces / Empêcher l'adversaire d'aligner 4 pièces
        board.set(7, 7, TileState.White);
        board.set(8, 8, TileState.White);
        board.set(9, 9, TileState.White);
        AssertEquals(new Coords[]{new Coords(6, 6), new Coords(10, 10)}, ai.play(board, Player.White));
        AssertEquals(new Coords[]{new Coords(6, 6), new Coords(10, 10)}, ai.play(board, Player.Black));

        // Efficacité : Gagner maintenant plutôt que plus tard
        board.set(11, 11, TileState.White);
        AssertEquals(new Coords(10, 10), ai.play(board, Player.White));
        AssertEquals(new Coords(10, 10), ai.play(board, Player.Black));
        board.set(11, 11, TileState.Empty);

        // Perception du temps : Gagner juste avant l'adversaire
        board.set(3, 3, TileState.Black);
        board.set(3, 4, TileState.Black);
        board.set(3, 5, TileState.Black);
        AssertEquals(new Coords[]{new Coords(6, 6), new Coords(10, 10)}, ai.play(board, Player.White));
        AssertEquals(new Coords[]{new Coords(3, 2), new Coords(3, 6)}, ai.play(board, Player.Black));
        board.set(3, 6, TileState.Black);
        board.set(6, 6, TileState.White);
        AssertEquals(new Coords[]{new Coords(5, 5), new Coords(10, 10)}, ai.play(board, Player.White));
        AssertEquals(new Coords[]{new Coords(3, 2), new Coords(3, 7)}, ai.play(board, Player.Black));

        // Sang froid : Résister à la tentation de jouer un coup alléchant mais fatal / Ne pas paniquer en tant qu'adversaire
        board.set(6, 6, TileState.Empty);
        board.set(3, 6, TileState.Empty);
        board.set(3,5, TileState.Empty);
        board.set(3, 4, TileState.Empty);
        board.set(4, 3, TileState.Black);
        board.set(5,2, TileState.Black);
        board.set(5,1, TileState.Black);
        board.set(2,0, TileState.Black);
        board.set(6,2, TileState.Black);
        board.set(11,11, TileState.Black);
        board.set(6,4, TileState.Black);
        board.set(7,5, TileState.Black);
        AssertEquals(new Coords(6, 6), ai.play(board, Player.White));
        AssertEquals(new Coords[]{new Coords(6, 6), new Coords(10, 10)}, ai.play(board, Player.Black));

        
    }
}
