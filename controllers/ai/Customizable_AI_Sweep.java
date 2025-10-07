package TP_GOMOKU_COHEN.controllers.ai;

import TP_GOMOKU_COHEN.gamecore.Utils;

/**
 * IA basée sur Sweep avec des paramètres personnalisables
 */
public class Customizable_AI_Sweep extends AI_Sweep {

    public int score; // Score de l'IA

    public int value1; // Score à ajouter lorsque le buffer contient 1 pion
    public int value2; // Score à ajouter lorsque le buffer contient 2 pions
    public int value3; // Score à ajouter lorsque le buffer contient 3 pions
    public int value4; // Score à ajouter lorsque le buffer contient 4 pions

    private final int MAX_VALUE = 10000; // Valeur maximale pour les paramètres

    /**
     * Crée une IA Sweep personnalisable
     * @param value1 Score à ajouter lorsque le buffer contient 1 pion
     * @param value2 Score à ajouter lorsque le buffer contient 2 pions
     * @param value3 Score à ajouter lorsque le buffer contient 3 pions
     * @param value4 Score à ajouter lorsque le buffer contient 4 pions
     * @param aiScoreRatio Ratio d'agressivité de l'IA
     * @param minimaxDepth Profondeur de recherche minimax
     */
    public Customizable_AI_Sweep(int value1, int value2, int value3, int value4, double aiScoreRatio, int minimaxDepth){
        super(minimaxDepth);
        super.aiScoreRatio = aiScoreRatio;
        this.value1 = value1;
        this.value2 = value2;
        this.value3 = value3;
        this.value4 = value4;
        this.score = 0;
    }

    /**
     * Crée une IA Sweep personnalisable avec des poids et un ratio d'agressivité par défaut
     * @param minimaxDepth Profondeur de recherche minimax
     */
    public Customizable_AI_Sweep(int minimaxDepth){
        super(minimaxDepth);
        super.aiScoreRatio = 0.8;
        this.value1 = 8; // 8^1
        this.value2 = 64; // 8^2
        this.value3 = 512; // 8^3
        this.value4 = 4096; // 8^4
        this.score = 0;
    }

    /**
     * Crée une IA Sweep personnalisable avec des poids et un ration d'aggresivité issus de la combinaison aléatoire de deux parents suivie d'une mutation
     * @param parent1 Parent 1
     * @param parent2 Parent 2
     */
    public Customizable_AI_Sweep(Customizable_AI_Sweep parent1, Customizable_AI_Sweep parent2){
        super(parent1.minimaxDepth); // Conserver la profondeur de recherche du parent 1
        combine(parent1, parent2); // Croiser les valeurs des parents
        mutate(0.5); // Muter les valeurs avec une probabilité de 50%
        score = 0;
    }

    
    @Override
    public int getBufferScore(int tileCount){
        switch (tileCount){
            case 1:
                return value1;
            case 2:
                return value2;
            case 3:
                return value3;
            case 4:
                return value4;
            default:
                return 1;
        }
    }


    /** Définit aléatoirement les valeurs de l'IA*/
    public void randomize(){
        value1 = (int) (Math.random() * MAX_VALUE);
        value2 = (int) (Math.random() * MAX_VALUE);
        value3 = (int) (Math.random() * MAX_VALUE);
        value4 = (int) (Math.random() * MAX_VALUE);
        aiScoreRatio = Math.random();
    }

    /** Modifie les valeurs de l'IA de manière aléatoire
     * @param mutationRate Taux de mutation
    */
    public void mutate(double mutationRate){
        final int MAX_MUTATION = 1000; // Mutation maximale

        if (Math.random() < mutationRate){
            value1 += (int) (Math.random() * MAX_MUTATION) - MAX_MUTATION / 2;
            value1 = Math.max(0, value1);
            value1 = Math.min(MAX_VALUE, value1);
        }
        if (Math.random() < mutationRate){
            value2 += (int) (Math.random() * MAX_MUTATION) - MAX_MUTATION / 2;
            value2 = Math.max(0, value2);
            value2 = Math.min(MAX_VALUE, value2);
        }
        if (Math.random() < mutationRate){
            value3 += (int) (Math.random() * MAX_MUTATION) - MAX_MUTATION / 2;
            value3 = Math.max(0, value3);
            value3 = Math.min(MAX_VALUE, value3);
        }
        if (Math.random() < mutationRate){
            value4 += (int) (Math.random() * MAX_MUTATION) - MAX_MUTATION / 2;
            value4 = Math.max(0, value4);
            value4 = Math.min(MAX_VALUE, value4);
        }
        if (Math.random() < mutationRate){
            aiScoreRatio += (Math.random() * 0.2) - 0.1;
            aiScoreRatio = Math.max(0, aiScoreRatio);
            aiScoreRatio = Math.min(1, aiScoreRatio);
        }
    }

    /**
     * Combine les valeurs de deux parents pour créer un enfant (50% de chance de prendre la valeur du parent 1 ou 2)
     */
    public void combine(Customizable_AI_Sweep parent1, Customizable_AI_Sweep parent2){
        value1 = (Math.random() < 0.5) ? parent1.value1 : parent2.value1;
        value2 = (Math.random() < 0.5) ? parent1.value2 : parent2.value2;
        value3 = (Math.random() < 0.5) ? parent1.value3 : parent2.value3;
        value4 = (Math.random() < 0.5) ? parent1.value4 : parent2.value4;
        aiScoreRatio = (Math.random() < 0.5) ? parent1.aiScoreRatio : parent2.aiScoreRatio;
    }
    

    /**
     * Génère une liste d'IA aléatoires
     * @param count Nombre d'IA à générer
     * @param randomizeDepth Définit si la profondeur de recherche doit être aléatoire (si oui, la profondeur sera entre 2 et 4)
     * @return Liste d'IA aléatoires
     */
    public static Customizable_AI_Sweep[] getRandomAIs(int count, boolean randomizeDepth){
        Customizable_AI_Sweep[] ais = new Customizable_AI_Sweep[count];

        for (int i = 0; i < count; i++){
            if (randomizeDepth){
                ais[i] = new Customizable_AI_Sweep((int) (Math.random() * 3) + 2);
            }
            else{
                ais[i] = new Customizable_AI_Sweep(4);
            }
            ais[i].randomize();
        }
        return ais;
    }

    @Override
    public String toString(){
        return "Customizable_AI_Sweep{" +
                "score=" + score +
                ", value1=" + value1 +
                ", value2=" + value2 +
                ", value3=" + value3 +
                ", value4=" + value4 +
                ", aiScoreRatio=" + aiScoreRatio +
                ", minimaxDepth=" + minimaxDepth +
                '}';
    }
}
