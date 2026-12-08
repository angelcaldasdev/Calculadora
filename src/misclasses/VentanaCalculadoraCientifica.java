package misclasses;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/**
 * Ventana de la calculadora científica (Swing).
 * Usa la clase CalculadoraCientifica para hacer todos los cálculos.
 *
 * Funcionamiento: igual que una calculadora de bolsillo.
 *  - Operadores de dos números (+, -, *, /, x^y, mod): se escribe un número,
 *    se pulsa el operador, se escribe el segundo número y se pulsa "=".
 *  - Funciones de un número (sin, cos, log, sqrt...): se aplican de inmediato
 *    al número que está en pantalla.
 */
public class VentanaCalculadoraCientifica extends JFrame {

    // ===================================================================
    // BLOQUE A: atributos y estructura de la ventana
    // ===================================================================

    // Objeto con toda la lógica matemática
    private final CalculadoraCientifica calculadora = new CalculadoraCientifica();

    // Componentes de la ventana
    private JTextField campoPantalla;     // muestra el número actual
    private JLabel etiquetaEstado;        // muestra DEG/RAD y la operación pendiente
    private JButton botonModoAngulo;      // botón DEG/RAD (guardamos la referencia para cambiarle el texto)

    // Estado de la calculadora
    private double primerNumero = 0;           // primer número de una operación (ej: el 5 en 5 + 3)
    private String operadorPendiente = "";     // operador elegido (ej: "+"), vacío si no hay
    private boolean esperandoNuevoNumero = true; // true = el siguiente dígito empieza un número nuevo
    private boolean hayError = false;          // true = se mostró un error, solo funciona "C"

    // Etiquetas de los botones, fila por fila (7 filas x 5 columnas)
    private static final String[] ETIQUETAS_BOTONES = {
        "DEG", "pi",  "e",   "C",   "DEL",
        "sin", "cos", "tan", "1/x", "/",
        "log", "ln",  "sqrt", "x^2", "*",
        "x^y", "7",   "8",   "9",   "-",
        "n!",  "4",   "5",   "6",   "+",
        "abs", "1",   "2",   "3",   "mod",
        "+/-", "0",   ".",   "%",   "="
    };

    /** Constructor: arma toda la ventana. */
    public VentanaCalculadoraCientifica() {
        configurarVentana();
        crearPantalla();
        crearPanelBotones();
        actualizarEtiquetaEstado();
    }

    /** Configura título, tamaño y comportamiento al cerrar. */
    private void configurarVentana() {
        setTitle("Calculadora Científica");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(420, 640);
        setLocationRelativeTo(null); // centra la ventana en la pantalla
        setLayout(new BorderLayout(8, 8));
    }

    /** Crea la parte de arriba: etiqueta de estado + pantalla de números. */
    private void crearPantalla() {
        JPanel panelPantalla = new JPanel(new BorderLayout());
        panelPantalla.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));

        etiquetaEstado = new JLabel(" ");
        etiquetaEstado.setHorizontalAlignment(SwingConstants.RIGHT);
        etiquetaEstado.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        etiquetaEstado.setForeground(Color.GRAY);

        campoPantalla = new JTextField("0");
        campoPantalla.setEditable(false); // solo se escribe con los botones
        campoPantalla.setHorizontalAlignment(SwingConstants.RIGHT);
        campoPantalla.setFont(new Font("Segoe UI", Font.BOLD, 34));
        campoPantalla.setBackground(Color.WHITE);
        campoPantalla.setPreferredSize(new java.awt.Dimension(0, 70));

        panelPantalla.add(etiquetaEstado, BorderLayout.NORTH);
        panelPantalla.add(campoPantalla, BorderLayout.CENTER);
        add(panelPantalla, BorderLayout.NORTH);
    }

    // ===================================================================
    // BLOQUE B: botones
    // ===================================================================

    /** Crea la cuadrícula de botones a partir del arreglo ETIQUETAS_BOTONES. */
    private void crearPanelBotones() {
        JPanel panelBotones = new JPanel(new GridLayout(7, 5, 6, 6));
        panelBotones.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        for (String etiqueta : ETIQUETAS_BOTONES) {
            JButton boton = new JButton(etiqueta);
            boton.setFont(new Font("Segoe UI", Font.BOLD, 16));
            boton.setFocusPainted(false);
            // Importante: fijamos el comando para que NO cambie cuando cambiemos el texto (DEG <-> RAD)
            boton.setActionCommand(etiqueta);
            boton.setBackground(obtenerColorBoton(etiqueta));
            boton.addActionListener(evento -> manejarComando(evento.getActionCommand()));

            if (etiqueta.equals("DEG")) {
                botonModoAngulo = boton;
            }
            panelBotones.add(boton);
        }
        add(panelBotones, BorderLayout.CENTER);
    }

    /** Devuelve un color según el tipo de botón (números, igual, funciones). */
    private Color obtenerColorBoton(String etiqueta) {
        if (etiqueta.matches("[0-9.]")) {
            return new Color(250, 250, 250);   // números: casi blanco
        }
        if (etiqueta.equals("=")) {
            return new Color(120, 200, 140);   // igual: verde
        }
        if (etiqueta.equals("C") || etiqueta.equals("DEL")) {
            return new Color(240, 150, 150);   // borrar: rojo suave
        }
        return new Color(215, 225, 240);       // operadores y funciones: azul claro
    }

    // ===================================================================
    // BLOQUE C: lógica de eventos (qué pasa al pulsar cada botón)
    // ===================================================================

    /** Recibe el texto del botón pulsado y decide qué hacer. */
    private void manejarComando(String comando) {
        // Si hubo un error, solo dejamos usar "C" para limpiar
        if (hayError && !comando.equals("C")) {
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
        if (esperandoNuevoNumero || textoActual.equals("0")) {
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
            return; // no hay nada que calcular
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
            return; // el número en pantalla es un resultado, no algo que se esté escribiendo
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
    // BLOQUE D: métodos de apoyo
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