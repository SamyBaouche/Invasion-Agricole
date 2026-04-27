package ca.qc.bdeb.sim.tp2invasionagricole;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public abstract class Projectile {
    protected double x, y;
    protected double vx, vy;

    protected double largeur, hauteur;

    public Projectile(double x, double y, double largeur, double hauteur) {
        this.x = x;
        this.y = y;
        this.largeur = largeur;
        this.hauteur = hauteur;
        this.vx = 0;
        this.vy = 0;
    }

    public abstract void mettreAJour(double deltaTime, Vaisseau vaisseau);

    public void dessiner(GraphicsContext gc, Camera camera) {
        double ecranX = camera.calculerEcranX(x);
        gc.drawImage(getImage(), ecranX, y, largeur, hauteur);

        if (Debogage.modeDebug) {
            gc.setStroke(Color.YELLOW);
            gc.setLineWidth(4);
            gc.strokeRect(ecranX, y, largeur, hauteur);
        }
    }

    protected abstract javafx.scene.image.Image getImage();

    public boolean estHorsDeLEcran() {
        return x + largeur < 0 || x > Decor.LARGEUR_NIVEAU || y > Main.HAUTEUR || y + hauteur < 0;
    }

    public boolean collisionAvecVaisseau(Vaisseau vaisseau) {
        return x < vaisseau.getX() + vaisseau.getLargeurVitre() &&
                x + largeur > vaisseau.getX() &&
                y < vaisseau.getY() + vaisseau.getHauteurVaisseau() &&
                y + hauteur > vaisseau.getY();
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getLargeur() {
        return largeur;
    }

    public double getHauteur() {
        return hauteur;
    }
}
