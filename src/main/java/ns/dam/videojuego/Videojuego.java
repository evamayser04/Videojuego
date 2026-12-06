package ns.dam.videojuego;

import java.awt.*;
import java.awt.event.ActionEvent;
import javax.swing.*;

/** Ventana principal que reúne el escenario, los controles y la lógica de la partida. */
public final class Videojuego extends JFrame {
    /** Ancho del escenario en píxeles. */
    private static final int ANCHO = 600;
    /** Alto del escenario en píxeles. */
    private static final int ALTO = 400;
    /** Puntuación que se necesita para ganar. */
    private static final int META = 200;

    /** Panel que contiene la nave y los drones. */
    private final JPanel escenario = new JPanel(null);
    /** Nave controlada por el usuario. */
    private final Jugador jugador = new Jugador(275, 320);
    /** Primer dron del escenario. */
    private final Enemigo enemigo1 = new Enemigo(100, 80);
    /** Segundo dron del escenario. */
    private final Enemigo enemigo2 = new Enemigo(430, 150);
    /** Etiqueta que muestra las vidas restantes y los puntos. */
    private final JLabel marcador = new JLabel("", SwingConstants.CENTER);
    /** Temporizador que actualiza el movimiento de los drones y comprueba las colisiones. */
    private final Timer movimiento = new Timer(20, evento -> actualizarJuego());
    /** Temporizador que suma puntos cada cinco segundos. */
    private final Timer puntuacion = new Timer(5000, evento -> sumarPuntos());
    /** Número de vidas restantes. */
    private int vidas = 3;
    /** Puntuación acumulada durante la partida. */
    private int puntos;
    /** Indica si la partida ha concluido por victoria o derrota. */
    private boolean terminada;

    /** Configura la ventana, el escenario, el marcador y los controles. */
    public Videojuego() {
        super("Videojuego");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        escenario.setPreferredSize(new Dimension(ANCHO, ALTO));
        escenario.setBackground(new Color(10, 17, 35));
        escenario.add(jugador);
        escenario.add(enemigo1);
        escenario.add(enemigo2);
        add(escenario, BorderLayout.CENTER);

        marcador.setOpaque(true);
        marcador.setBackground(new Color(24, 38, 63));
        marcador.setForeground(Color.WHITE);
        marcador.setFont(marcador.getFont().deriveFont(Font.BOLD, 16f));
        marcador.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        actualizarMarcador();
        add(marcador, BorderLayout.NORTH);

        JPanel controles = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));
        controles.add(new JLabel("Mover  ·  Botones o flechas del teclado"));
        agregarControl(controles, "←", "Izquierda", "LEFT", -1, 0);
        agregarControl(controles, "↑", "Arriba", "UP", 0, -1);
        agregarControl(controles, "↓", "Abajo", "DOWN", 0, 1);
        agregarControl(controles, "→", "Derecha", "RIGHT", 1, 0);
        add(controles, BorderLayout.SOUTH);

        setResizable(false);
        pack();
        setLocationRelativeTo(null);
    }

    /**
     * Comparte una misma acción entre un botón de dirección y una tecla.
     *
     * @param controles panel en el que se añade el botón
     * @param simbolo símbolo visible en el botón
     * @param nombre nombre accesible de la dirección
     * @param tecla tecla que activa el movimiento
     * @param horizontal sentido horizontal del desplazamiento
     * @param vertical sentido vertical del desplazamiento
     */
    private void agregarControl(JPanel controles, String simbolo, String nombre,
                                String tecla, int horizontal, int vertical) {
        AbstractAction accion = new AbstractAction(simbolo) {
            /**
             * Mueve la nave y comprueba las colisiones si la partida sigue en curso.
             *
             * @param evento evento del botón o del enlace de teclado
             */
            @Override
            public void actionPerformed(ActionEvent evento) {
                if (!terminada) {
                    jugador.moverDentro(horizontal, vertical, escenario.getWidth(), escenario.getHeight());
                    comprobarColisiones();
                }
            }
        };
        JButton boton = new JButton(accion);
        boton.getAccessibleContext().setAccessibleName(nombre);
        controles.add(boton);
        escenario.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(tecla), nombre);
        escenario.getActionMap().put(nombre, accion);
    }

    /** Mueve los drones y comprueba sus colisiones con la nave en una partida activa. */
    private void actualizarJuego() {
        if (terminada) {
            return;
        }
        enemigo1.avanzar(escenario.getWidth(), escenario.getHeight());
        enemigo2.avanzar(escenario.getWidth(), escenario.getHeight());
        comprobarColisiones();
    }

    /** Detecta el contacto de la nave con cualquiera de los drones y descuenta una sola vida. */
    private void comprobarColisiones() {
        // Un mismo instante de contacto, aunque coincidan ambos drones, cuesta una vida.
        if (jugador.colisionaCon(enemigo1) || jugador.colisionaCon(enemigo2)) {
            perderVida();
        }
    }

    /** Descuenta una vida y recoloca los drones implicados, o termina la partida si se agotan las vidas. */
    private void perderVida() {
        vidas--;
        actualizarMarcador();
        if (vidas == 0) {
            finalizar("Fin de la partida");
            return;
        }
        if (jugador.colisionaCon(enemigo1)) {
            enemigo1.reaparecer(escenario.getWidth(), escenario.getHeight(), jugador, enemigo2);
        }
        if (jugador.colisionaCon(enemigo2)) {
            enemigo2.reaparecer(escenario.getWidth(), escenario.getHeight(), jugador, enemigo1);
        }
    }

    /** Añade diez puntos a la partida activa y declara la victoria si se alcanza la meta. */
    private void sumarPuntos() {
        if (terminada) {
            return;
        }
        puntos += 10;
        actualizarMarcador();
        if (puntos >= META) {
            finalizar("¡Has ganado!");
        }
    }

    /** Actualiza la etiqueta con las vidas, los puntos y la meta. */
    private void actualizarMarcador() {
        marcador.setText("Vidas: " + vidas + "     Puntos: " + puntos + " / " + META);
    }

    /**
     * Marca la partida como terminada, detiene los temporizadores y muestra el resultado antes de cerrar.
     *
     * @param mensaje texto que indica la victoria o la derrota
     */
    private void finalizar(String mensaje) {
        terminada = true;
        detenerTemporizadores();
        JOptionPane.showMessageDialog(this, mensaje + " · Puntos: " + puntos);
        dispose();
    }

    /** Detiene las actualizaciones de movimiento y puntuación. */
    private void detenerTemporizadores() {
        movimiento.stop();
        puntuacion.stop();
    }

    /** Detiene los temporizadores y libera los recursos de la ventana. */
    @Override
    public void dispose() {
        detenerTemporizadores();
        super.dispose();
    }

    /**
     * Abre la ventana e inicia la partida en el hilo de eventos de Swing.
     *
     * @param args argumentos de la línea de comandos
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Videojuego juego = new Videojuego();
            juego.setVisible(true);
            juego.movimiento.start();
            juego.puntuacion.start();
        });
    }
}
