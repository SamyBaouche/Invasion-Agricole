package ca.qc.bdeb.sim.tp2invasionagricole;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;

/**
 * Superposition visuelle de debug (repères camera/zone de jeu).
 */
public class
Debogage {
    protected static boolean modeDebug = false; // Mode débogage
    private boolean modeInvincible = false; // Mode invincible
    private long dernierTempsTouche = 0; // Pour limiter la fréquence des appuis sur les touches
    private static final long TEMPS_ENTRE_APPUIS = 200_000_000; // 200 ms

    private final Vaisseau vaisseau;
    private final Rayon rayon;
    private final Partie partie;

    private final Camera camera;

    private double x;

    private double y;

    private double largeur;

    private double hauteur;

    public Debogage(Vaisseau vaisseau, Rayon rayon, Partie partie, Camera camera) {
        this.vaisseau = vaisseau;
        this.rayon = rayon;
        this.partie = partie;
        this.camera = camera;
    }




    /**
     * Dessine les lignes et rectangles de débogage.
     */
    public void dessiner(GraphicsContext gc) {
        if (!modeDebug) {
            return; // Ne rien dessiner si le mode débogage est désactivé
        }


        // Dessiner les lignes de débogage
        dessinerLignesDebug(gc);
    }


    private void dessinerLignesDebug(GraphicsContext gc) {
        gc.setStroke(Color.GRAY);
        gc.setLineWidth(3);

        // Repere vertical du plafond de deplacement du vaisseau.
        double ligneHorizontaleY = Main.HAUTEUR * 0.6;
        gc.strokeLine(0, ligneHorizontaleY, Main.LARGEUR, ligneHorizontaleY);

        // Fenetre de suivi de la camera (meme logique que Camera.mettreAJour()).
        double ligneVerticaleGaucheX = Main.LARGEUR * 0.3;
        double ligneVerticaleDroiteX = Main.LARGEUR * 0.7;

        gc.strokeLine(ligneVerticaleGaucheX, 0, ligneVerticaleGaucheX, Main.HAUTEUR);
        gc.strokeLine(ligneVerticaleDroiteX, 0, ligneVerticaleDroiteX, Main.HAUTEUR);
    }
}
