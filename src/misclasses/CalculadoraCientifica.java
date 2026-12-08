package misclasses;

/**
 * Lógica de la calculadora científica.
 * Esta clase NO tiene ventanas: solo hace cálculos, así es fácil de probar con JUnit.
 *
 * El archivo está dividido en BLOQUES para que puedas ir pegándolos de a poco
 * y hacer un commit por cada bloque (mira la guía).
 */
public class CalculadoraCientifica {

    // ===================================================================
    // BLOQUE 1: operaciones básicas
    // ===================================================================

    /** Suma dos números. */
    public double sumar(double primerNumero, double segundoNumero) {
        return primerNumero + segundoNumero;
    }

    /** Resta el segundo número al primero. */
    public double restar(double primerNumero, double segundoNumero) {
        return primerNumero - segundoNumero;
    }

    /** Multiplica dos números. */
    public double multiplicar(double primerNumero, double segundoNumero) {
        return primerNumero * segundoNumero;
    }

    /** Divide el primer número entre el segundo. No permite dividir entre cero. */
    public double dividir(double dividendo, double divisor) {
        if (divisor == 0) {
            throw new ArithmeticException("No se puede dividir entre cero");
        }
        return dividendo / divisor;
    }

    // ===================================================================
    // BLOQUE 2: potencias, raíces y otras operaciones
    // ===================================================================

    /** Eleva la base al exponente (x^y). */
    public double potencia(double base, double exponente) {
        double resultado = Math.pow(base, exponente);
        // Math.pow puede devolver NaN (ej: (-8)^0.5) o infinito (ej: 10^1000)
        if (Double.isNaN(resultado) || Double.isInfinite(resultado)) {
            throw new ArithmeticException("Resultado no válido");
        }
        return resultado;
    }

    /** Eleva un número al cuadrado (x²). */
    public double cuadrado(double numero) {
        return numero * numero;
    }

    /** Raíz cuadrada. No existe para números negativos (en los reales). */
    public double raizCuadrada(double numero) {
        if (numero < 0) {
            throw new ArithmeticException("No existe raíz cuadrada de un negativo");
        }
        return Math.sqrt(numero);
    }

    /** Inverso de un número (1/x). */
    public double inverso(double numero) {
        if (numero == 0) {
            throw new ArithmeticException("No se puede dividir entre cero");
        }
        return 1 / numero;
    }

    /** Residuo de la división (módulo). */
    public double modulo(double dividendo, double divisor) {
        if (divisor == 0) {
            throw new ArithmeticException("No se puede dividir entre cero");
        }
        return dividendo % divisor;
    }

    /** Valor absoluto: quita el signo negativo. */
    public double valorAbsoluto(double numero) {
        return Math.abs(numero);
    }

    /** Cambia el signo del número (positivo <-> negativo). */
    public double cambiarSigno(double numero) {
        return numero * -1;
    }

    /** Porcentaje: convierte 50 en 0.5 (divide entre 100). */
    public double porcentaje(double numero) {
        return numero / 100;
    }

    // ===================================================================
    // BLOQUE 3: trigonometría con modo grados / radianes
    // ===================================================================

    // true = trabaja en grados (DEG), false = trabaja en radianes (RAD)
    private boolean modoGrados = true;

    /** Indica si la calculadora está en modo grados. */
    public boolean isModoGrados() {
        return modoGrados;
    }

    /** Cambia entre grados y radianes. */
    public void alternarModoAngulo() {
        modoGrados = !modoGrados;
    }

    /** Seno del ángulo (según el modo actual). */
    public double seno(double angulo) {
        return redondear(Math.sin(convertirARadianes(angulo)));
    }

    /** Coseno del ángulo (según el modo actual). */
    public double coseno(double angulo) {
        return redondear(Math.cos(convertirARadianes(angulo)));
    }

    /** Tangente del ángulo. No existe en 90°, 270°, etc. */
    public double tangente(double angulo) {
        double anguloEnRadianes = convertirARadianes(angulo);
        double cosenoRedondeado = redondear(Math.cos(anguloEnRadianes));
        if (cosenoRedondeado == 0) {
            throw new ArithmeticException("La tangente no existe para este ángulo");
        }
        return redondear(Math.tan(anguloEnRadianes));
    }

    /** Si estamos en grados, los pasa a radianes (Math.sin/cos/tan usan radianes). */
    private double convertirARadianes(double angulo) {
        return modoGrados ? Math.toRadians(angulo) : angulo;
    }

    /**
     * Redondea a 10 decimales para evitar resultados feos de la computadora,
     * por ejemplo sin(180°) = 0.00000000000000012246 en lugar de 0.
     */
    private double redondear(double valor) {
        return Math.rint(valor * 1e10) / 1e10;
    }

    // ===================================================================
    // BLOQUE 4: logaritmos y factorial
    // ===================================================================

    /** Logaritmo en base 10. Solo existe para números mayores que cero. */
    public double logaritmoDecimal(double numero) {
        if (numero <= 0) {
            throw new ArithmeticException("El logaritmo solo existe para números mayores que 0");
        }
        return Math.log10(numero);
    }

    /** Logaritmo natural (base e). Solo existe para números mayores que cero. */
    public double logaritmoNatural(double numero) {
        if (numero <= 0) {
            throw new ArithmeticException("El logaritmo solo existe para números mayores que 0");
        }
        return Math.log(numero);
    }

    /** Factorial (n!). Solo enteros de 0 a 20 (el 21! ya no cabe en un long). */
    public double factorial(double numero) {
        if (numero < 0 || numero != Math.floor(numero)) {
            throw new ArithmeticException("El factorial solo existe para enteros no negativos");
        }
        if (numero > 20) {
            throw new ArithmeticException("Factorial demasiado grande (máximo 20)");
        }
        long resultado = 1;
        for (int contador = 2; contador <= (int) numero; contador++) {
            resultado = resultado * contador;
        }
        return resultado;
    }
}