# 🧮 Calculadora en Java (Básica y Científica)

Proyecto desarrollado en **Java** utilizando **Java Swing** para la interfaz gráfica y **JUnit 5** para pruebas unitarias, organizado bajo principios de **Programación Orientada a Objetos (POO)** en Apache NetBeans.

## ✨ Características

* **Calculadora Básica:** operaciones fundamentales (suma, resta, multiplicación, división) y cálculos adicionales como descuentos.
* **Calculadora Científica:**
  * Operaciones básicas con validación de división entre cero.
  * Potencia, cuadrado, raíz cuadrada, inverso (`1/x`), módulo, porcentaje, valor absoluto y cambio de signo.
  * Interfaz gráfica dedicada (`VentanaCalculadoraCientifica`) y punto de entrada independiente (`MainCalculadoraCientifica`).
* **Pruebas Unitarias:** casos de prueba con JUnit para validar el comportamiento de las calculadoras.

## 🛠️ Tecnologías y Herramientas

* **Lenguaje:** Java (JDK 26)
* **Interfaz gráfica:** Java Swing
* **Pruebas:** JUnit 5
* **IDE:** Apache NetBeans
* **Control de versiones:** Git y GitHub

## 📂 Estructura del Proyecto

```text
Calculadora/
├── src/
│   ├── misclases/
│   │   ├── CalculadoraBasica.java
│   │   ├── CalculadoraCientifica.java
│   │   ├── CalculadoraDescuento.java
│   │   ├── VentanaCalculadoraCientifica.java
│   │   └── VentanaPrincipal.java
│   └── principal/
│       ├── Main.java
│       ├── MainCalculadora.java
│       └── MainCalculadoraCientifica.java
└── test/
    └── misclases/
        ├── CalculadoraBasicaTest.java
        ├── CalculadoraCientificaTest.java
        └── CalculadoraDescuentoTest.java

```

## 🚀 Cómo ejecutar el proyecto

1. Clona el repositorio:
   ```bash
   git clone [https://github.com/angelcaldasdev/Calculadora.git](https://github.com/angelcaldasdev/Calculadora.git)
   ```
2. Abre el proyecto en **Apache NetBeans**.
3. Ejecuta la clase principal deseada (`MainCalculadoraCientifica.java` para la calculadora científica o `Main.java` / `VentanaPrincipal.java`) con **Shift + F6** o **Run Project**.

## 🌱 Flujo de ramas

* `main`: rama principal y estable del proyecto.
* `calculadora-basica`: implementación de la calculadora básica.
* `feature/calculadora-cientifica`: desarrollo de la calculadora científica, su interfaz gráfica y pruebas unitarias.

## 👨‍💻 Autor

**Angel Caldas** — Estudiante de Ingeniería de Sistemas Computacionales  
GitHub: [@angelcaldasdev](https://github.com/angelcaldasdev)
