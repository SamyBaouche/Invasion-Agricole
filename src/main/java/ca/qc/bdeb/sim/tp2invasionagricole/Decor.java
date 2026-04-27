package ca.qc.bdeb.sim.tp2invasionagricole;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Decor du niveau: ciel/sol, etoiles et objets de fond repetes sur toute la largeur du monde.
 */
public class Decor {
    protected static final double LARGEUR_NIVEAU = Main.LARGEUR * 4; // Largeur totale du niveau
    private static final double HAUTEUR_SOL = Main.HAUTEUR * 0.10; // Hauteur du sol
    private static final double HAUTEUR_CIEL = Main.HAUTEUR * 0.90; // Hauteur du ciel
    private static final int NB_ETOILES = 100;

    private final Image grangeImage = new Image("grange.png");
    private final Image tracteurImage = new Image("tracteur.png");

    private final List<double[]> etoiles = new ArrayList<>();
    private final List<double[]> objetsFond = new ArrayList<>();

    public Decor() {
        genererEtoiles();
        genererObjetsFond();
    }

    private void genererEtoiles() {
        Random rand = new Random();
        etoiles.clear();
        for (int i = 0; i < NB_ETOILES; i++) {
            double x = rand.nextDouble() * LARGEUR_NIVEAU;
            double y = rand.nextDouble() * (Main.HAUTEUR * 0.5);
            double taille = 8 + rand.nextDouble() * 7;
            etoiles.add(new double[]{x, y, taille});
        }
    }

    private void genererObjetsFond() {
        Random rand = new Random();
        objetsFond.clear();

        // Espacement semi-aleatoire pour casser la repetitivite visuelle.
        double espacement = 500 + rand.nextDouble() * 300;

        double x = 0;
        while (x < LARGEUR_NIVEAU) {
            // Ajouter un tracteur
            objetsFond.add(new double[]{x + 50 , HAUTEUR_CIEL - tracteurImage.getHeight(), 1});
            x += espacement;

            // Ajouter une grange
            objetsFond.add(new double[]{x + 50, HAUTEUR_CIEL - grangeImage.getHeight(), 0});
            x += espacement;
        }
    }


    public void dessiner(GraphicsContext gc, Camera camera) {
        // Dessiner le ciel
        gc.setFill(Color.web("#1a1a1a"));
        gc.fillRect(0, 0, Main.LARGEUR, HAUTEUR_CIEL);

        // Dessiner le sol
        gc.setFill(Color.web("#225500"));
        gc.fillRect(0, HAUTEUR_CIEL, Main.LARGEUR, HAUTEUR_SOL);

        // Dessiner les étoiles
        gc.setFill(Color.WHITE);
        for (double[] etoile : etoiles) {
            double ecranX = camera.calculerEcranX(etoile[0]);
            if (ecranX >= 0 && ecranX <= Main.LARGEUR) {
                gc.setFont(javafx.scene.text.Font.font(etoile[2]));
                gc.fillText("*", ecranX, etoile[1]);
            }
        }

        // Dessiner les objets du fond (tracteurs et granges)
        for (double[] objet : objetsFond) {
            double ecranX = camera.calculerEcranX(objet[0]);
            if (ecranX >= -150 && ecranX <= Main.LARGEUR + 150) { // Vérifier si visible
                double y = objet[1];
                if (objet[2] == 0) { // Grange
                    gc.drawImage(grangeImage, ecranX, y);
                } else if (objet[2] == 1) { // Tracteur
                    gc.drawImage(tracteurImage, ecranX, y);
                }
            }
        }
    }

}
