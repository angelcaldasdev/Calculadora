package misclasses;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Pruebas unitarias de CalculadoraCientifica (JUnit 5).
 * Se ejecutan con Alt + F6 (Test File) en NetBeans.
 */
class CalculadoraCientificaTest {

    // Margen de error permitido al comparar números con decimales
    private static final double MARGEN_ERROR = 0.000001;

    private CalculadoraCientifica calculadora;

    /** Se ejecuta antes de CADA test: crea una calculadora nueva (en modo grados). */
    @BeforeEach
    void prepararCalculadora() {
        calculadora = new CalculadoraCientifica();
    }

    // ---------------- BLOQUE 1: operaciones básicas ----------------

    @Test
    void sumarDebeDevolverLaSuma() {
        assertEquals(5, calculadora.sumar(2, 3), MARGEN_ERROR);
    }

    @Test
    void restarDebeDevolverLaDiferencia() {
        assertEquals(-1, calculadora.restar(2, 3), MARGEN_ERROR);
    }

    @Test
    void multiplicarDebeDevolverElProducto() {
        assertEquals(12, calculadora.multiplicar(3, 4), MARGEN_ERROR);
    }

    @Test
    void dividirDebeDevolverElCociente() {
        assertEquals(2.5, calculadora.dividir(10, 4), MARGEN_ERROR);
    }

    @Test
    void dividirEntreCeroDebeLanzarExcepcion() {
        assertThrows(ArithmeticException.class, () -> calculadora.dividir(5, 0));
    }

    // ---------------- BLOQUE 2: potencias y raíces ----------------

    @Test
    void potenciaDebeElevarCorrectamente() {
        assertEquals(1024, calculadora.potencia(2, 10), MARGEN_ERROR);
    }

    @Test
    void potenciaInvalidaDebeLanzarExcepcion() {
        // (-8) elevado a 0.5 no existe en los reales
        assertThrows(ArithmeticException.class, () -> calculadora.potencia(-8, 0.5));
    }

    @Test
    void raizCuadradaDebeCalcularBien() {
        assertEquals(12, calculadora.raizCuadrada(144), MARGEN_ERROR);
    }

    @Test
    void raizCuadradaDeNegativoDebeLanzarExcepcion() {
        assertThrows(ArithmeticException.class, () -> calculadora.raizCuadrada(-4));
    }

    @Test
    void inversoDebeCalcularBien() {
        assertEquals(0.25, calculadora.inverso(4), MARGEN_ERROR);
    }

    @Test
    void inversoDeCeroDebeLanzarExcepcion() {
        assertThrows(ArithmeticException.class, () -> calculadora.inverso(0));
    }

    @Test
    void moduloDebeDevolverElResiduo() {
        assertEquals(1, calculadora.modulo(10, 3), MARGEN_ERROR);
    }

    @Test
    void porcentajeDebeDividirEntreCien() {
        assertEquals(0.5, calculadora.porcentaje(50), MARGEN_ERROR);
    }

    @Test
    void cambiarSignoDebeInvertirElSigno() {
        assertEquals(-5, calculadora.cambiarSigno(5), MARGEN_ERROR);
        assertEquals(5, calculadora.cambiarSigno(-5), MARGEN_ERROR);
    }

    // ---------------- BLOQUE 3: trigonometría ----------------

    /** Un mismo test que se repite con varios ángulos (formato: angulo,resultadoEsperado). */
    @ParameterizedTest
    @CsvSource({"0,0", "30,0.5", "90,1", "180,0", "270,-1"})
    void senoEnGradosDebeSerCorrecto(double angulo, double esperado) {
        assertEquals(esperado, calculadora.seno(angulo), MARGEN_ERROR);
    }

    @Test
    void cosenoEnGradosDebeSerCorrecto() {
        assertEquals(0.5, calculadora.coseno(60), MARGEN_ERROR);
        assertEquals(0, calculadora.coseno(90), MARGEN_ERROR);
    }

    @Test
    void tangenteDe45GradosDebeSerUno() {
        assertEquals(1, calculadora.tangente(45), MARGEN_ERROR);
    }

    @Test
    void tangenteDe90GradosDebeLanzarExcepcion() {
        assertThrows(ArithmeticException.class, () -> calculadora.tangente(90));
    }

    @Test
    void modoRadianesDebeCambiarElResultado() {
        calculadora.alternarModoAngulo();
        assertTrue(!calculadora.isModoGrados());
        assertEquals(1, calculadora.seno(Math.PI / 2), MARGEN_ERROR);
    }

    // ---------------- BLOQUE 4: logaritmos y factorial ----------------

    @Test
    void logaritmoDecimalDebeCalcularBien() {
        assertEquals(3, calculadora.logaritmoDecimal(1000), MARGEN_ERROR);
    }

    @Test
    void logaritmoNaturalDebeCalcularBien() {
        assertEquals(1, calculadora.logaritmoNatural(Math.E), MARGEN_ERROR);
    }

    @Test
    void logaritmoDeCeroDebeLanzarExcepcion() {
        assertThrows(ArithmeticException.class, () -> calculadora.logaritmoDecimal(0));
        assertThrows(ArithmeticException.class, () -> calculadora.logaritmoNatural(-3));
    }

    @Test
    void factorialDebeCalcularBien() {
        assertEquals(120, calculadora.factorial(5), MARGEN_ERROR);
        assertEquals(1, calculadora.factorial(0), MARGEN_ERROR);
    }

    @Test
    void factorialInvalidoDebeLanzarExcepcion() {
        assertThrows(ArithmeticException.class, () -> calculadora.factorial(-1));
        assertThrows(ArithmeticException.class, () -> calculadora.factorial(2.5));
        assertThrows(ArithmeticException.class, () -> calculadora.factorial(21));
    }
}