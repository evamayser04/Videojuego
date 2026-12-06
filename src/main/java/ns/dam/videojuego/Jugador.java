package ns.dam.videojuego;

/** Nave que el usuario desplaza mediante los controles de la partida. */
final class Jugador extends Personaje {
    /** Ancho y alto del personaje en píxeles. */
    private static final int TAMANO = 50;
    /** Distancia en píxeles que la nave recorre en cada acción de movimiento. */
    private static final int PASO = 20;

    /**
     * Crea la nave del jugador en la posición indicada.
     *
     * @param x posición inicial del borde izquierdo en píxeles
     * @param y posición inicial del borde superior en píxeles
     */
    Jugador(int x, int y) {
        super("imagenes/jugador.png", "▲", x, y, TAMANO, TAMANO);
    }

    /**
     * Mueve la nave en la dirección indicada y limita su posición al escenario.
     *
     * @param horizontal sentido horizontal del movimiento
     * @param vertical sentido vertical del movimiento
     * @param ancho ancho del escenario en píxeles
     * @param alto alto del escenario en píxeles
     */
    void moverDentro(int horizontal, int vertical, int ancho, int alto) {
        int maxX = ancho - getWidth();
        int maxY = alto - getHeight();
        int x = Math.max(0, Math.min(maxX, getX() + horizontal * PASO));
        int y = Math.max(0, Math.min(maxY, getY() + vertical * PASO));
        setLocation(x, y);
    }
}
