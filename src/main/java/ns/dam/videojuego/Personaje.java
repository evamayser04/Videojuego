package ns.dam.videojuego;

import javax.swing.*;
import java.awt.*;
import java.net.URL;

/** Componente gráfico que representa una entidad con posición y área de colisión. */
class Personaje extends JLabel {
    /**
     * Crea el personaje, carga su imagen y fija sus dimensiones y posición.
     *
     * @param ruta ruta de la imagen dentro de los recursos del proyecto
     * @param alternativa texto que se muestra si falta la imagen
     * @param x posición inicial del borde izquierdo en píxeles
     * @param y posición inicial del borde superior en píxeles
     * @param ancho ancho del personaje en píxeles
     * @param alto alto del personaje en píxeles
     */
    public Personaje(String ruta, String alternativa,
                     int x, int y, int ancho, int alto) {
        super();
        URL recurso = Personaje.class.getResource("/" + ruta);
        ImageIcon icono = recurso == null ? new ImageIcon() : new ImageIcon(recurso);
        if (icono.getIconWidth() > 0) {
            Image imagen = icono.getImage()
                    .getScaledInstance(
                            ancho, alto, Image.SCALE_SMOOTH);
            setIcon(new ImageIcon(imagen));
        } else {
            setText(alternativa);
            setFont(new Font("Arial", Font.PLAIN, 35));
            setHorizontalAlignment(SwingConstants.CENTER);
        }
        setBounds(x, y, ancho, alto);
    }
    /**
     * Comprueba si se solapan los rectángulos que ocupan dos personajes.
     *
     * @param otro personaje con el que se comprueba la colisión
     * @return true si ambos rectángulos se solapan
     */
    public boolean colisionaCon(Personaje otro) {
        return getBounds().intersects(otro.getBounds());
    }
}
