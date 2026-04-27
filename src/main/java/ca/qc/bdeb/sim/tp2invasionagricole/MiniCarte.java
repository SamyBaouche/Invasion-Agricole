package ca.qc.bdeb.sim.tp2invasionagricole;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.util.List;

public class MiniCarte {
    private static final double LARGEUR_MINI_CARTE = 220; // Largeur fixe de la mini-carte
    private static final double POSITION_X = 10; // Position horizontale de la mini-carte
    private static final double POSITION_Y = 70; // Position verticale de la mini-carte
    private static final double TAILLE_CERCLE = 10; // Taille des cercles pour le vaisseau et les vaches

    public void dessiner(GraphicsContext gc, Vaisseau vaisseau, List<Vache> vaches) {
        // Dessiner la ligne blanche représentant la mini-carte
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(3);
        gc.strokeLine(POSITION_X, POSITION_Y, POSITION_X + LARGEUR_MINI_CARTE, POSITION_Y);

        // Dessiner les positions des vaches (cercles blancs)
        gc.setFill(Color.WHITE);
        for (Vache vache : vaches) {
            // Calculer la position proportionnelle de la vache sur la mini-carte
            double positionVache = POSITION_X + ((vache.getX() / (Decor.LARGEUR_NIVEAU - vache.getLargeur())) * LARGEUR_MINI_CARTE);

            // Limiter la position pour qu'elle ne dépasse pas le bord droit
            positionVache = Math.min(POSITION_X + LARGEUR_MINI_CARTE, positionVache);

            // Dessiner le cercle blanc
            gc.fillOval(positionVache - TAILLE_CERCLE / 2, POSITION_Y - TAILLE_CERCLE / 2, TAILLE_CERCLE, TAILLE_CERCLE);
        }

        // Dessiner la position du vaisseau (cercle vert-jaune)
        double positionVaisseau = POSITION_X + ((vaisseau.getX() / (Decor.LARGEUR_NIVEAU - vaisseau.getLargeur())) * LARGEUR_MINI_CARTE);

        // Limiter la position pour qu'elle ne dépasse pas le bord droit
        positionVaisseau = Math.min(POSITION_X + LARGEUR_MINI_CARTE, positionVaisseau);

        // Dessiner le cercle vert
        gc.setFill(Color.GREENYELLOW);
        gc.fillOval(positionVaisseau - TAILLE_CERCLE / 2, POSITION_Y - TAILLE_CERCLE / 2, TAILLE_CERCLE, TAILLE_CERCLE);
    }
}
