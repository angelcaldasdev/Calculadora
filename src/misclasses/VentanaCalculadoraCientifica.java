package misclasses;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.KeyEventDispatcher;
import java.awt.KeyboardFocusManager;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/**
 * Ventana principal de la calculadora científica en Java Swing.
 * Delega los cálculos matemáticos a {@link CalculadoraCientifica} y permite
 * operar tanto con el ratón como directamente desde el teclado.
 */
public class VentanaCalculadoraCientifica extends JFrame {

    // ===================================================================
    // 1. CONSTANTES DE DISEÑO Y ETIQUETAS
    // ===================================================================

    private static final Color COLOR_FONDO_VENTANA    = new Color(30, 34, 42);
    private static final Color COLOR_PANEL_PANTALLA   = new Color(42, 48, 60);
    private static final Color COLOR_TEXTO_PRINCIPAL  = new Color(235, 240, 245);
    private static final Color COLOR_TEXTO_ESTADO     = new Color(156, 168, 184);
    private static final Color COLOR_BORDE_SUAVE      = new Color(72, 82, 100);

    private static final Color COLOR_BOTON_NUMERO     = new Color(68, 96, 138);
    private static final Color COLOR_BOTON_CIENTIFICO = new Color(92, 82, 130);
    private static final Color COLOR_BOTON_OPERADOR   = new Color(168, 118, 62);
    private static final Color COLOR_BOTON_BORRAR     = new Color(166, 76, 82);
    private static final Color COLOR_BOTON_IGUAL      = new Color(66, 138, 104);

    private static final String[] ETIQUETAS_BOTONES = {
        "DEG", "pi",  "e",    "C",   "DEL",
        "sin", "cos", "tan",  "1/x", "/",
        "log", "ln",  "sqrt", "x^2", "*",
        "x^y", "7",   "8",    "9",   "-",
        "n!",  "4",   "5",    "6",   "+",
        "abs", "1",   "2",    "3",   "mod",
        "+/-", "0",   ".",    "%",   "="
    };

    // ===================================================================
    // 2. COMPONENTES Y ESTADO DE LA CALCULADORA
    // ===================================================================

    private final CalculadoraCientifica calculadora = new CalculadoraCientifica();

    private JPanel panelPantalla;
    private JPanel panelBotones;
    private JTextField campoPantalla;
    private JLabel etiquetaEstado;
    private JButton botonModoAngulo;
    private KeyEventDispatcher despachadorTeclado;

    private double primerNumero = 0;
    private String operadorPendiente = "";
    private boolean esperandoNuevoNumero = true;
    private boolean hayError = false;

    public VentanaCalculadoraCientifica() {
        configurarVentana();
        crearPantalla();
        crearPanelBotones();
        aplicarEstilosVisuales();
        configurarTecladoGlobal();
        actualizarEtiquetaEstado();
    }

    // ===================================================================
    // 3. CONSTRUCCIÓN Y ESTILO VISUAL
    // ===================================================================

    private void configurarVentana() {
        setTitle("Calculadora Científica");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(430, 650);
        setMinimumSize(new Dimension(380, 560));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                limpiarDespachadorTeclado();
            }
        });
    }

    /** Crea la parte de arriba: etiqueta de estado + pantalla de números. */
    private void crearPantalla() {
        panelPantalla = new JPanel(new BorderLayout(0, 4));
        panelPantalla.setBorder(BorderFactory.createEmptyBorder(12, 12, 4, 12));

        etiquetaEstado = new JLabel(" ");
        etiquetaEstado.setHorizontalAlignment(SwingConstants.RIGHT);
        etiquetaEstado.setFont(new Font("Segoe UI", Font.BOLD, 13));

        campoPantalla = new JTextField("0");
        campoPantalla.setEditable(false);
        campoPantalla.setFocusable(false);
        campoPantalla.setHorizontalAlignment(SwingConstants.RIGHT);
        campoPantalla.setFont(new Font("Segoe UI", Font.BOLD, 34));
        campoPantalla.setPreferredSize(new Dimension(0, 74));

        panelPantalla.add(etiquetaEstado, BorderLayout.NORTH);
        panelPantalla.add(campoPantalla, BorderLayout.CENTER);
        add(panelPantalla, BorderLayout.NORTH);
    }

    // ===================================================================
    // BLOQUE B: botones
    // ===================================================================

    /** Crea la cuadrícula de botones a partir del arreglo ETIQUETAS_BOTONES. */
    private void crearPanelBotones() {
        panelBotones = new JPanel(new GridLayout(7, 5, 8, 8));
        panelBotones.setBorder(BorderFactory.createEmptyBorder(6, 12, 12, 12));

        for (String etiqueta : ETIQUETAS_BOTONES) {
            JButton boton = crearBoton(etiqueta);
            if ("DEG".equals(etiqueta)) {
                botonModoAngulo = boton;
            }
            panelBotones.add(boton);
        }

        add(panelBotones, BorderLayout.CENTER);
    }

    private JButton crearBoton(String etiqueta) {
        JButton boton = new JButton(etiqueta);
        boton.setFont(new Font("Segoe UI", Font.BOLD, 15));
        boton.setActionCommand(etiqueta);
        boton.setFocusPainted(false);
        boton.setFocusable(false);
        boton.setContentAreaFilled(true);
        boton.setOpaque(true);
        boton.setBorderPainted(false);
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        boton.setBackground(obtenerColorBoton(etiqueta));
        boton.setForeground(COLOR_TEXTO_PRINCIPAL);
        boton.addActionListener(evento -> manejarComando(evento.getActionCommand()));
        return boton;
    }

    private Color obtenerColorBoton(String etiqueta) {
        if (etiqueta.matches("[0-9.]")) {
            return COLOR_BOTON_NUMERO;
        }
        if ("=".equals(etiqueta)) {
            return COLOR_BOTON_IGUAL;
        }
        if ("C".equals(etiqueta) || "DEL".equals(etiqueta)) {
            return COLOR_BOTON_BORRAR;
        }
        if (etiqueta.matches("[+\\-*/]") || "x^y".equals(etiqueta) || "mod".equals(etiqueta)) {
            return COLOR_BOTON_OPERADOR;
        }
        return COLOR_BOTON_CIENTIFICO;
    }

    private void aplicarEstilosVisuales() {
        getContentPane().setBackground(COLOR_FONDO_VENTANA);
        panelPantalla.setBackground(COLOR_FONDO_VENTANA);
        panelBotones.setBackground(COLOR_FONDO_VENTANA);

        etiquetaEstado.setForeground(COLOR_TEXTO_ESTADO);

        campoPantalla.setBackground(COLOR_PANEL_PANTALLA);
        campoPantalla.setForeground(COLOR_TEXTO_PRINCIPAL);
        campoPantalla.setCaretColor(COLOR_TEXTO_PRINCIPAL);
        campoPantalla.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE_SUAVE, 2, true),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
    }

    // ===================================================================
    // 4. ENTRADA POR TECLADO GLOBAL
    // ===================================================================

    private void configurarTecladoGlobal() {
        limpiarDespachadorTeclado();
        despachadorTeclado = evento -> {
            if (evento.getID() != KeyEvent.KEY_PRESSED || !isShowing() || !isActive()) {
                return false;
            }

            char caracter = evento.getKeyChar();
            int codigo = evento.getKeyCode();

            if (Character.isDigit(caracter)) {
                manejarComando(String.valueOf(caracter));
                return true;
            }

            if (caracter == '.' || caracter == ',') {
                manejarComando(".");
                return true;
            }

            switch (caracter) {
                case '+', '-', '*', '/' -> {
                    manejarComando(String.valueOf(caracter));
                    return true;
                }
                case '^' -> {
                    manejarComando("x^y");
                    return true;
                }
                case '%' -> {
                    manejarComando("%");
                    return true;
                }
                case '=' -> {
                    manejarComando("=");
                    return true;
                }
                default -> {
                    // Se evalúan teclas especiales por código a continuación
                }
            }

            if (codigo == KeyEvent.VK_ENTER) {
                manejarComando("=");
                return true;
            }
            if (codigo == KeyEvent.VK_BACK_SPACE) {
                manejarComando("DEL");
                return true;
            }
            if (codigo == KeyEvent.VK_ESCAPE || Character.toLowerCase(caracter) == 'c') {
                manejarComando("C");
                return true;
            }

            return false;
        };
        KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(despachadorTeclado);
    }

    private void limpiarDespachadorTeclado() {
        if (despachadorTeclado != null) {
            KeyboardFocusManager.getCurrentKeyboardFocusManager().removeKeyEventDispatcher(despachadorTeclado);
            despachadorTeclado = null;
        }
    }

    // ===================================================================
    // 5. LÓGICA DE OPERACIONES Y COMANDOS
    // ===================================================================

    private void manejarComando(String comando) {
        if (hayError && !"C".equals(comando)) {
            return;
        }

        try {
            switch (comando) {
                case "0", "1", "2", "3", "4", "5", "6", "7", "8", "9" -> agregarDigito(comando);
                case "." -> agregarPunto();
                case "+", "-", "*", "/", "x^y", "mod" -> seleccionarOperador(comando);
                case "=" -> calcularResultado();
                case "C" -> limpiarTodo();
                case "DEL" -> borrarUltimoDigito();
                case "DEG" -> alternarModoAngulo();
                case "pi" -> mostrarNumero(Math.PI);
                case "e" -> mostrarNumero(Math.E);
                case "+/-" -> cambiarSigno();
                default -> aplicarFuncionUnaria(comando);
            }
        } catch (ArithmeticException error) {
            // Las excepciones de CalculadoraCientifica llegan aquí (división entre cero, etc.)
            mostrarError(error.getMessage());
        }
    }

    /** Agrega un dígito (0-9) al número que se está escribiendo. */
    private void agregarDigito(String digito) {
        String textoActual = campoPantalla.getText();
        if (esperandoNuevoNumero || "0".equals(textoActual)) {
            campoPantalla.setText(digito);
            esperandoNuevoNumero = false;
        } else {
            campoPantalla.setText(textoActual + digito);
        }
    }

    /** Agrega el punto decimal (solo uno por número). */
    private void agregarPunto() {
        if (esperandoNuevoNumero) {
            campoPantalla.setText("0.");
            esperandoNuevoNumero = false;
        } else if (!campoPantalla.getText().contains(".")) {
            campoPantalla.setText(campoPantalla.getText() + ".");
        }
    }

    /** Guarda el primer número y el operador, y espera el segundo número. */
    private void seleccionarOperador(String operador) {
        // Si ya había una operación pendiente (ej: 2 + 3 + ...) la resolvemos primero
        if (!operadorPendiente.isEmpty() && !esperandoNuevoNumero) {
            calcularResultado();
        }
        primerNumero = obtenerNumeroPantalla();
        operadorPendiente = operador;
        esperandoNuevoNumero = true;
        actualizarEtiquetaEstado();
    }

    /** Resuelve la operación pendiente (primerNumero operador segundoNumero). */
    private void calcularResultado() {
        if (operadorPendiente.isEmpty()) {
            return;
        }
        double segundoNumero = obtenerNumeroPantalla();
        double resultado = switch (operadorPendiente) {
            case "+" -> calculadora.sumar(primerNumero, segundoNumero);
            case "-" -> calculadora.restar(primerNumero, segundoNumero);
            case "*" -> calculadora.multiplicar(primerNumero, segundoNumero);
            case "/" -> calculadora.dividir(primerNumero, segundoNumero);
            case "x^y" -> calculadora.potencia(primerNumero, segundoNumero);
            case "mod" -> calculadora.modulo(primerNumero, segundoNumero);
            default -> throw new IllegalStateException("Operador desconocido: " + operadorPendiente);
        };
        operadorPendiente = "";
        mostrarNumero(resultado);
        actualizarEtiquetaEstado();
    }

    /** Aplica de inmediato una función al número en pantalla (sin, cos, log, sqrt...). */
    private void aplicarFuncionUnaria(String comando) {
        double valor = obtenerNumeroPantalla();
        double resultado = switch (comando) {
            case "sin" -> calculadora.seno(valor);
            case "cos" -> calculadora.coseno(valor);
            case "tan" -> calculadora.tangente(valor);
            case "log" -> calculadora.logaritmoDecimal(valor);
            case "ln" -> calculadora.logaritmoNatural(valor);
            case "sqrt" -> calculadora.raizCuadrada(valor);
            case "x^2" -> calculadora.cuadrado(valor);
            case "1/x" -> calculadora.inverso(valor);
            case "n!" -> calculadora.factorial(valor);
            case "abs" -> calculadora.valorAbsoluto(valor);
            case "%" -> calculadora.porcentaje(valor);
            default -> throw new IllegalArgumentException("Comando desconocido: " + comando);
        };
        mostrarNumero(resultado);
    }

    /** Cambia el signo del número en pantalla sin cortar la escritura. */
    private void cambiarSigno() {
        double valor = obtenerNumeroPantalla();
        campoPantalla.setText(formatearNumero(calculadora.cambiarSigno(valor)));
    }

    /** Alterna entre grados y radianes y actualiza el botón. */
    private void alternarModoAngulo() {
        calculadora.alternarModoAngulo();
        botonModoAngulo.setText(calculadora.isModoGrados() ? "DEG" : "RAD");
        actualizarEtiquetaEstado();
    }

    /** Borra el último dígito escrito. */
    private void borrarUltimoDigito() {
        if (esperandoNuevoNumero) {
            return;
        }
        String textoActual = campoPantalla.getText();
        boolean quedaUnSoloDigito = textoActual.length() == 1
                || (textoActual.length() == 2 && textoActual.startsWith("-"));
        if (quedaUnSoloDigito) {
            campoPantalla.setText("0");
            esperandoNuevoNumero = true;
        } else {
            campoPantalla.setText(textoActual.substring(0, textoActual.length() - 1));
        }
    }

    /** Reinicia la calculadora por completo (botón C). */
    private void limpiarTodo() {
        campoPantalla.setText("0");
        primerNumero = 0;
        operadorPendiente = "";
        esperandoNuevoNumero = true;
        hayError = false;
        actualizarEtiquetaEstado();
    }

    // ===================================================================
    // 6. MÉTODOS AUXILIARES DE PANTALLA Y FORMATO
    // ===================================================================

    /** Muestra un número en pantalla; el siguiente dígito empezará un número nuevo. */
    private void mostrarNumero(double numero) {
        campoPantalla.setText(formatearNumero(numero));
        esperandoNuevoNumero = true;
    }

    /** Lee el número que hay en pantalla. */
    private double obtenerNumeroPantalla() {
        return Double.parseDouble(campoPantalla.getText());
    }

    /** Si el número es entero lo muestra sin ".0" (5.0 -> 5). */
    private String formatearNumero(double numero) {
        if (numero == Math.rint(numero) && Math.abs(numero) < 1e15) {
            return String.valueOf((long) numero);
        }
        return String.valueOf(numero);
    }

    /** Muestra un error y bloquea la calculadora hasta pulsar C. */
    private void mostrarError(String mensaje) {
        campoPantalla.setText("Error");
        etiquetaEstado.setText(mensaje);
        operadorPendiente = "";
        esperandoNuevoNumero = true;
        hayError = true;
    }

    /** Actualiza la línea pequeña de arriba: modo (DEG/RAD) y operación pendiente. */
    private void actualizarEtiquetaEstado() {
        String modo = calculadora.isModoGrados() ? "DEG" : "RAD";
        String operacion = operadorPendiente.isEmpty()
                ? ""
                : formatearNumero(primerNumero) + " " + operadorPendiente;
        etiquetaEstado.setText(modo + "    " + operacion);
    }
}