package ca.qc.bdeb.sim.tp2invasionagricole;

import javafx.scene.input.KeyCode;

import java.util.HashMap;

/**
 * Registre global des touches enfoncees.
 * Permet une lecture continue des controles dans la boucle de jeu.
 */
public class Input {

    private static HashMap<KeyCode, Boolean> touches = new HashMap<>();

    public static boolean isKeyPressed(KeyCode code) {
        return touches.getOrDefault(code, false);
    }

    public static void setKeyPressed(KeyCode code, boolean isPressed) {
        touches.put(code, isPressed);
    }


}



