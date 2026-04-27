package ca.qc.bdeb.sim.tp2invasionagricole;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

import java.util.List;

/**
 * Orchestrateur de la progression de partie:
 * niveaux, transitions visuelles, HUD et compteurs de captures.
 */
public class Partie {
    private int niveauActuel = 1; // Numéro du niveau
    private long tempsDebutTransition = 0; // Temps au début de la transition
    private boolean enTransition = false; // Indique si une transition est en cours

    private static final double DUREE_FONDU = 2.5; // Temps total pour rendre l'écran noir
    private final Vaisseau vaisseau;
    private final List<Vache> vaches;
    private final List<Humain> humains;
    private final MiniCarte miniCarte;


    protected static int vachesCapturees = 0; // Nombre total de vaches capturées

    protected int humainsCaptures = 0;

    public Partie(Vaisseau vaisseau, List<Vache> vaches, List<Humain> humains) {
        this.vaisseau = vaisseau;
        this.vaches = vaches;
        this.humains = humains;
        this.miniCarte = new MiniCarte();
    }

    /**
     * Vérifie si le niveau est terminé et gère la transition vers le niveau suivant.
     */
    public void verifierFinNiveau(GraphicsContext gc) {
        // Le niveau est termine quand toutes les vaches ont ete recuperees.
        if (vaches.isEmpty() && !enTransition) {
            afficherMessageFinNiveau(gc);
            tempsDebutTransition = System.nanoTime();
            enTransition = true;
        }

        if (enTransition) {
            gererTransition(gc);
        }
    }

    /**
     * Affiche le message de fin de niveau au centre de l'écran.
     */
    private void afficherMessageFinNiveau(GraphicsContext gc) {
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font(50));
        gc.fillText("Niveau " + niveauActuel + " complété", Main.LARGEUR / 2 - 180, Main.HAUTEUR / 2);
    }

    /**
     * Gère la transition visuelle lors du passage à un nouveau niveau.
     */
    private void gererTransition(GraphicsContext gc) {
        long tempsActuel = System.nanoTime();
        double deltaTemps = (tempsActuel - tempsDebutTransition) / 1_000_000_000.0;

        if (deltaTemps <= DUREE_FONDU) {
            // Fondu progressif vers noir pendant l'affichage du message de fin de niveau.
            double progression = deltaTemps / DUREE_FONDU; // Progression entre 0 et 1
            gc.setFill(Color.color(0, 0, 0, progression));
            gc.fillRect(0, 0, Main.LARGEUR, Main.HAUTEUR);
            afficherMessageFinNiveau(gc);
        } else {
            // Transition terminée : passer au prochain niveau
            enTransition = false;
            niveauActuel++;
            reinitialiserNiveau();
        }
    }

    /**
     * Réinitialise le niveau avec de nouvelles vaches et humains.
     */
    public void reinitialiserNiveau() {
        // Nouveau niveau = remise a zero de l'etat du vaisseau + regeneration des entites.
        vaisseau.reinitialiser();

        vaisseau.setX((Main.LARGEUR - vaisseau.getLargeur()) / 2); // Centrer horizontalement
        vaisseau.setY(100); // Positionner à 100px du haut


        vaches.clear();
        humains.clear();

        // Progression de difficulte lineaire par niveau.
        int nbVaches = 5 + 2 * niveauActuel;
        int nbHumains = 3 + 3 * (niveauActuel - 1);

        // Placer les vaches à des positions aléatoires
        for (int i = 0; i < nbVaches; i++) {
            double x = Math.random() * (Decor.LARGEUR_NIVEAU - 136); // Largeur d'une vache : 136px
            double y = Main.HAUTEUR - 134; // Hauteur d'une vache : 134px
            vaches.add(new Vache(y));
        }

        // Placer les humains à des positions aléatoires
        for (int i = 0; i < nbHumains; i++) {
            double x = Math.random() * (Decor.LARGEUR_NIVEAU - 83); // Largeur d'un humain : 83px
            double y = Main.HAUTEUR - 185; // Hauteur d'un humain : 185px
            humains.add(new Humain(x, y));
        }
    }

    /**
     * Dessine les éléments d'information (vaches capturées, vies, mini-carte).
     */
    public void dessiner(GraphicsContext gc) {
        // HUD en haut a gauche: captures, vies puis mini-carte.
        double positionX = Main.LARGEUR - 650;
        double positionY = 8;

        // Dessiner l'icône de vache suivie du compteur
        Image imageVache = new Image("mini-vache.png");
        gc.drawImage(imageVache, positionX, positionY, 40, 50);
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font(45));
        gc.fillText(String.valueOf(vachesCapturees), positionX + 60, positionY + 40);

        // Dessiner l'icône extraterrestre suivie du compteur des vies
        Image imageExtraterrestre = new Image("extraterrestre.png");
        gc.drawImage(imageExtraterrestre, positionX + 120, positionY, 40, 50);
        gc.setFill(Color.WHITE);
        if (vaisseau.modeInvincible) {
            gc.fillText(":)", positionX + 180, positionY + 40); // Affiche un sourire
        } else {
            gc.setFill(vaisseau.getVies() > 0 ? Color.WHITE : Color.RED);
            gc.fillText(String.valueOf(vaisseau.getVies()), positionX + 180, positionY + 40);
        }

        // Dessiner la mini-carte
        miniCarte.dessiner(gc, vaisseau, vaches);
    }

    public void humainCapture() {
        humainsCaptures++;

        // Recompense: 1 vie tous les 2 humains captures (max 4 vies).
        if (humainsCaptures % 2 == 0 && vaisseau.getVies() < 4) {
            vaisseau.ajouterVie();
        }
    }


    public static void incrementerVachesCapturees(int nombre) {
        vachesCapturees += nombre;
    }



    public List<Humain> getHumains() {
        return humains;
    }

    public void forcerFinNiveau() {
        if (!enTransition) { // Vérifie si une transition n'est pas déjà en cours
            enTransition = true; // Déclenche la transition
            tempsDebutTransition = System.nanoTime(); // Initialise le temps de transition
        }
    }

    public void reinitialiserCompteurs() {
        vachesCapturees = 0; // Réinitialiser les vaches capturées
        humainsCaptures = 0; // Réinitialiser les humains capturés
    }
}




