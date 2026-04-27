package ca.qc.bdeb.sim.tp2invasionagricole;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Entite hostile au sol: peut etre capturee par le rayon et lance periodiquement des projectiles.
 */
public class Humain extends ObjetJeu {
    private final Image image;
    private double tempsDepuisDernierProjectile; // Temps écoulé depuis le dernier lancement
    private static final double TEMPS_ENTRE_PROJECTILES = 2.0; // Intervalle entre les lancements

    private double delaiProjectile;
    private final List<Projectile> projectilesLances = new ArrayList<>();

    private boolean capturee;
    private boolean enMontee;

    private double vitesseY;

    private static final double LARGEUR_HUMAIN = 83;
    private static final double HAUTEUR_HUMAIN = 185;

    private static final Random random = new Random();

    public Humain(double x, double y) {
        super(x, y, LARGEUR_HUMAIN, HAUTEUR_HUMAIN);
        this.image = new Random().nextBoolean() ? new Image("fermier.png") : new Image("fermiere.png");
        this.capturee = false;
        this.enMontee = false;
        this.vitesseY = 0;
        this.delaiProjectile = random.nextDouble() * TEMPS_ENTRE_PROJECTILES; // Compteur aléatoire pour démarrer à un moment variable
    }

    @Override
    public void dessiner(GraphicsContext gc, Camera camera) {
        double ecranX = camera.calculerEcranX(x);
        if (ecranX + largeur > 0 && ecranX < Main.LARGEUR) {
            gc.drawImage(image, ecranX, y, largeur, hauteur);

            // Dessiner un rectangle jaune autour de l'humain si le mode débogage est activé
            if (Debogage.modeDebug) {
                gc.setStroke(Color.YELLOW);
                gc.setLineWidth(4);
                gc.strokeRect(ecranX, y, largeur, hauteur);
            }
        }

        // Dessiner les projectiles lancés
        for (Projectile projectile : projectilesLances) {
            projectile.dessiner(gc, camera);
        }
    }

    public void mettreAJour(double deltaTime, boolean rayonActif, double rayonX, double rayonY, double rayonLargeur, double rayonHauteur, Vaisseau vaisseau, Camera camera) {
        // Etat 1: humain capture en train de monter dans le rayon.
        if (capturee && enMontee) {
            // Si capturé et en montée
            if (rayonActif && estDansLeRayon(rayonX, rayonY, rayonLargeur, rayonHauteur)) {
                vitesseY = -Vache.VITESSE_MONTEE; // Même vitesse de montée que la vache
                y += vitesseY * deltaTime;
            } else {
                enMontee = false; // Arrête de monter si le rayon n'est plus actif
            }
        }

        if (!enMontee) {
            // Etat 2: chute/au sol avec gravite, jusqu'a revenir au plancher.
            vitesseY += Vache.GRAVITE * deltaTime; // Même gravité que la vache
            y += vitesseY * deltaTime;

            // Si l'humain touche le sol
            if (y > Main.HAUTEUR - hauteur) {
                y = Main.HAUTEUR - hauteur; // Limiter à la hauteur de l'écran
                vitesseY = 0; // Réinitialiser la vitesse
                capturee = false; // Marquer comme non capturé
            }
        }

        // Transition vers l'etat capture si le rayon recoupe la hitbox.
        if (rayonActif && estDansLeRayon(rayonX, rayonY, rayonLargeur, rayonHauteur)) {
            capturee = true; // Marquer comme capturé
            enMontee = true; // Commence la montée
            vitesseY = 0; // Réinitialiser la vitesse verticale
        }

        // Gérer le lancement des projectiles
        mettreAJourProjectile(deltaTime, vaisseau, camera);
    }

    private boolean estDansLeRayon(double rayonX, double rayonY, double rayonLargeur, double rayonHauteur) {
        return x < rayonX + rayonLargeur && x + largeur > rayonX &&
                y < rayonY + rayonHauteur && y + hauteur > rayonY;
    }

    public boolean collisionAvecVaisseau(double vaisseauX, double vaisseauY, double vaisseauLargeur, double vaisseauHauteur) {
        return enMontee &&
                x < vaisseauX + vaisseauLargeur && x + LARGEUR_HUMAIN > vaisseauX &&
                y < vaisseauY + vaisseauHauteur && y + HAUTEUR_HUMAIN > vaisseauY;
    }

    public void mettreAJourProjectile(double deltaTime, Vaisseau vaisseau, Camera camera) {
        if (vaisseau.estEnChute()) {
            // Si le vaisseau est en chute, ne pas lancer de nouveaux projectiles
            return;
        }

        // Mettre à jour le temps écoulé
        tempsDepuisDernierProjectile += deltaTime / 2 ;

        // Les tirs ne sont emis que quand l'humain est visible a l'ecran.
        double ecranX = camera.calculerEcranX(x);

        if (ecranX + largeur > 0 && ecranX < Main.LARGEUR) {
            // Lancer un projectile uniquement si le temps écoulé dépasse le délai défini
            if (tempsDepuisDernierProjectile >= TEMPS_ENTRE_PROJECTILES) {
                lancerProjectile(vaisseau);
                tempsDepuisDernierProjectile = 0; // Réinitialiser le compteur après le lancement
                delaiProjectile = random.nextDouble() * TEMPS_ENTRE_PROJECTILES;

            }
        }

        // Mettre à jour les projectiles existants
        for (Projectile projectile : projectilesLances) {
            projectile.mettreAJour(deltaTime, vaisseau);
        }

        // Supprimer les projectiles hors de l'écran
        projectilesLances.removeIf(Projectile::estHorsDeLEcran);
    }

    private void lancerProjectile(Vaisseau vaisseau) {
        Random rand = new Random();

        Projectile[] projectiles = {
                new Girouette(this, vaisseau),
                new PotDeFleurs(x + largeur / 2, y + hauteur / 2, vaisseau),
                new Aimant(x + largeur / 2, y + hauteur / 2, vaisseau)
        };

        // Choix aleatoire pour varier la pression sur le joueur.
        Projectile projectile = projectiles[rand.nextInt(projectiles.length)];

        // Ajouter le projectile à la liste
        projectilesLances.add(projectile);
    }


    public List<Projectile> getProjectilesLances() {
        return projectilesLances;
    }
}



