package TP_GOMOKU_COHEN.gamecore;

public class Utils {
    
    /** Ajoute deux entiers et renvoie Integer.MAX_VALUE si le résultat dépasse la valeur maximale d'un entier ou Integer.MIN_VALUE si le résultat est inférieur à la valeur minimale d'un entier
     */
    public static int safeAdd(int a, int b){

        if (a > 0 && b > Integer.MAX_VALUE - a) return Integer.MAX_VALUE;
        if (b > 0 && a > Integer.MAX_VALUE - b) return Integer.MAX_VALUE;
        if (a < 0 && b < Integer.MIN_VALUE - a) return Integer.MIN_VALUE;
        if (b < 0 && a < Integer.MIN_VALUE - b) return Integer.MIN_VALUE;

        return a + b;
    }
}
