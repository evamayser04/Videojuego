package ns.dam.videojuego;

import java.awt.Rectangle;
import java.util.concurrent.ThreadLocalRandom;

/** Dron que avanza automáticamente y rebota en los bordes del escenario. */
final class Enemigo extends Personaje {
    /** Ancho y alto del personaje en píxeles. */
    private static final int TAMANO = 50;
    /** Desplazamiento horizontal del dron en píxeles por actualización. */
    private int dx = 3;
    /** Desplazamiento vertical del dron en píxeles por actualización. */
    private int dy = 2;

    /**
     * Crea un dron en la posición indicada.
     *
     * @param x posición inicial del borde izquierdo en píxeles
     * @param y posición inicial del borde superior en píxeles
     */
    Enemigo(int x, int y) {
        super("imagenes/enemigo.png", "◆", x, y, TAMANO, TAMANO);
    }

    /**
     * Desplaza el dron e invierte el sentido de cada eje que alcanza un borde.
     *
     * @param ancho ancho del escenario en píxeles
     * @param alto alto del escenario en píxeles
     */
    void avanzar(int ancho, int alto) {
        int maxX = ancho - getWidth();
        int maxY = alto - getHeight();
        int x = getX() + dx;
        int y = getY() + dy;
        if (x <= 0 || x >= maxX) {
            dx = x <= 0 ? Math.abs(dx) : -Math.abs(dx);
        }
        if (y <= 0 || y >= maxY) {
            dy = y <= 0 ? Math.abs(dy) : -Math.abs(dy);
        }
        setLocation(Math.max(0, Math.min(x, maxX)), Math.max(0, Math.min(y, maxY)));
    }

    /**
     * Busca una posición libre para el dron y, si los intentos aleatorios fallan, prueba las esquinas.
     *
     * @param ancho ancho del escenario en píxeles
     * @param alto alto del escenario en píxeles
     * @param jugador nave que debe quedar fuera de la zona de reaparición
     * @param otro segundo dron que debe quedar fuera de la zona de reaparición
     */
    void reaparecer(int ancho, int alto, Jugador jugador, Enemigo otro) {
        int maxX = ancho - getWidth();
        int maxY = alto - getHeight();
        ThreadLocalRandom azar = ThreadLocalRandom.current();
        for (int intento = 0; intento < 32; intento++) {
            if (colocarSiLibre(azar.nextInt(maxX + 1), azar.nextInt(maxY + 1), jugador, otro)) {
                return;
            }
        }
        for (int x : new int[]{0, maxX}) {
            for (int y : new int[]{0, maxY}) {
                if (colocarSiLibre(x, y, jugador, otro)) {
                    return;
                }
            }
        }
    }

    /**
     * Coloca el dron si la posición deja un margen respecto a la nave y al otro enemigo.
     *
     * @param x posición propuesta del borde izquierdo en píxeles
     * @param y posición propuesta del borde superior en píxeles
     * @param jugador nave que debe quedar fuera de la zona de reaparición
     * @param otro segundo dron que debe quedar fuera de la zona de reaparición
     * @return true si se ha colocado el dron
     */
    private boolean colocarSiLibre(int x, int y, Jugador jugador, Enemigo otro) {
        // Deja espacio para que la nave pueda reaccionar tras la reaparición.
        Rectangle zona = new Rectangle(x, y, getWidth(), getHeight());
        zona.grow(20, 20);
        if (zona.intersects(jugador.getBounds()) || zona.intersects(otro.getBounds())) {
            return false;
        }
        setLocation(x, y);
        return true;
    }
}
