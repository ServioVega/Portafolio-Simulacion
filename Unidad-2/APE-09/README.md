# APE-09 · Generación de variables aleatorias mediante el método de aceptación-rechazo de Von Neumann

| | |
|---|---|
| **Asignatura** | Simulación |
| **Ciclo** | 5 |
| **Unidad** | U2 · Generación de números pseudoaleatorios y generación de variables aleatorias |
| **Práctica** | Nro. 09 |
| **Docente** | José O. Guamán Q. |

**Objetivo:** implementar y analizar el método de aceptación-rechazo de Von
Neumann para generar variables aleatorias que sigan una distribución de
probabilidad objetivo, utilizando distribuciones propuestas y herramientas
computacionales. De él se desprenden los objetivos específicos de la guía:
comprender los fundamentos matemáticos del método, implementarlo en Python,
generar muestras a partir de una distribución objetivo, visualizar los
valores aceptados y rechazados, calcular e interpretar la eficiencia, y
analizar la influencia de la distribución propuesta.

**Nota de estructura:** a diferencia del APE-07 (que no requería Vista),
esta práctica **sí incluye Vista**, porque la guía pide mostrar «la gráfica
de la curva y el histograma»: `Vista/grafica.py` (matplotlib) y
`vista/Grafica.java` (Java2D) generan las imágenes en `img/`.

---

## 1. Estructura del repositorio

```
APE-09/
├── README.md               → Este archivo
├── Reporte_Tecnico/        → Reporte técnico de la práctica
├── img/                    → Gráficas de la curva, histogramas y eficiencia
├── Resultados/             → CSV de tablas, candidatos y comparaciones
└── Codigo/
    ├── APE9_Simulacion/            → Implementación en PYTHON (MVC)
    │   ├── main.py                 → Punto de entrada del programa
    │   ├── requirements.txt        → matplotlib
    │   ├── Modelo/                 → lcg.py (generador) y aceptacion_rechazo.py (Von Neumann)
    │   ├── Vista/                  → tabla.py (consola) y grafica.py (matplotlib)
    │   └── Controlador/            → controlador.py: experimentos, tablas y CSV
    └── APE9_Simulacion_Java/       → Implementación en JAVA (MVC)
        ├── Main.java               → Punto de entrada del programa
        ├── modelo/                 → LCG.java y AceptacionRechazo.java
        ├── vista/                  → Tabla.java (consola) y Grafica.java (Java2D)
        ├── controlador/            → Controlador.java
        ├── compilar.sh             → Compila (javac -encoding UTF-8 ...)
        ├── ejecutar.sh             → Ejecuta (java -Dfile.encoding=UTF-8 Main)
        └── limpiar.sh              → Borra los archivos .class
```

**Cómo ejecutar** (probado en Linux desde la terminal o VS Code):

```bash
# ---- Python ----
cd Unidad-2/APE-09/Codigo/APE9_Simulacion
python3 main.py                     # ejecución completa (guía)
python3 main.py --semilla 67890     # cambia la semilla del experimento
python3 main.py --sin-graficas      # no genera las imágenes PNG

# ---- Java ----
cd Unidad-2/APE-09/Codigo/APE9_Simulacion_Java
./compilar.sh                       # javac (requiere JDK 17+)
./ejecutar.sh                       # java
./limpiar.sh                        # borra los .class
```

Ambos programas escriben sus CSV en `Resultados/`. Si se ejecutan los dos con
la misma semilla, cada uno detecta los CSV del otro y **compara automáticamente
los primeros 1 000 candidatos (X, U) y mezcla las tablas de aceptación**.
Ambas versiones generan además las mismas gráficas en `img/` (mismos nombres);
prevalece la última ejecución (aquí quedaron las de matplotlib, que son las
que usa el reporte).

---

## 2. Fundamento y correspondencia con la guía

El método de aceptación-rechazo de Von Neumann genera muestras de una
distribución objetivo f(x) difícil de invertir, muestreando una distribución
propuesta g(x) fácil de generar (aquí la uniforme en [0, 1]) y aceptando cada
candidato con probabilidad f(X)/(M·g(X)):

```
f(x) = 2x, 0 ≤ x ≤ 1            → distribución objetivo (actividad principal)
g(x) = 1, 0 ≤ x ≤ 1             → distribución propuesta (uniforme)
M = max f(x)/g(x) = 2            → constante de aceptación
R = f(X)/(M·g(X)) = X           → razón de aceptación del candidato X
U ≤ R (equivalente a U ≤ X)     → criterio: si se cumple, X se acepta
E = (NA/NG)·100                 → eficiencia del algoritmo
ET = (1/M)·100 = 50 %           → eficiencia teórica
```

La geometría del método explica el criterio: si se generan puntos (X, M·U)
uniformes en el rectángulo [0,1]×[0,M], los que caen bajo la curva f(x)
corresponden a candidatos aceptados, y la fracción de área bajo la curva es
exactamente 1/M = 50 %. Como cada candidato consume un par de números
pseudoaleatorios (X y U), N candidatos → **2N números del LCG**.

| Elemento de la guía | Python | Java |
|---|---|---|
| Generador pseudoaleatorio LCG: `X(n+1) = (a·X(n)+c) mod m`, `U = X/m` | `Modelo/lcg.py` | `modelo/LCG.java` |
| Algoritmo ACEPTACION_RECHAZO (pasos 5.1–5.6) | `Modelo/aceptacion_rechazo.py · generar()` | `modelo/AceptacionRechazo.java · generar()` |
| Distribución objetivo `f(x)=2x`, propuesta `g(x)=1`, `M=2` | `aceptacion_rechazo.py · f_principal() / g()` | `AceptacionRechazo.java · fPrincipal() / g()` |
| Actividad complementaria `f(x)=3x²`, `M=3`, `U ≤ X²` | `f_complementaria()` | `fComplementaria()` |
| Eficiencia `E = (NA/NG)·100` frente a `ET = 50 %` | `Controlador/controlador.py` | `controlador/Controlador.java` |
| Gráfica de la curva y el histograma | `Vista/grafica.py` | `vista/Grafica.java` |
| Tamaños de muestra: 1 000, 5 000, 10 000 candidatos | `controlador.py · NIVEL_N` | `Controlador.java · NIVEL_N` |
| Implementación cruzada y tabla comparativa | lee los CSV de Java | lee los CSV de Python |

Parámetros del LCG (los mismos del APE-05 al APE-07, clásicos de *Numerical
Recipes*): `a = 1664525`, `c = 1013904223`, `m = 2³² = 4 294 967 296`, semilla
`X(0) = 12345`. Con los mismos parámetros ambos lenguajes producen la misma
secuencia, y por tanto exactamente los mismos candidatos y decisiones de
aceptación.

---

## 3. Resultados esperados

### 3.1 Verificación Python = Java (mismos candidatos con los mismos parámetros)

Con la semilla 12345 ambos programas exportan sus primeros 1 000 candidatos
(X, U, R, aceptado); al ejecutar el segundo, compara valor a valor
(`Resultados/comparacion_secuencias.csv`):

```
Candidatos idénticos: SÍ ✔   (1000 de 1000 candidatos iguales)
```

| i | X(i) Python | X(i) Java | U(i) Python | U(i) Java |
|---|---|---|---|---|
| 1 | 0.0204026857 | 0.0204026857 | 0.0165478482 | 0.0165478482 |
| 2 | 0.5431557945 | 0.5431557945 | 0.6349040561 | 0.6349040561 |
| 3 | 0.9100295138 | 0.9100295138 | 0.1124616691 | 0.1124616691 |
| 6 | 0.0398543174 | 0.0398543174 | 0.7438012224 | 0.7438012224 |
| 10 | 0.4061253010 | 0.4061253010 | 0.9527641565 | 0.9527641565 |

Cumple el patrón de las prácticas anteriores: con el mismo LCG y la misma
semilla, ambos lenguajes realizan **exactamente el mismo experimento**, de
modo que NA, NR y la eficiencia son idénticos en Python y Java para cada N.

### 3.2 Tabla de Resultados Esperados: aceptación-rechazo con f(x) = 2x

Tabla solicitada en la guía (semilla 12345; idéntica en ambos lenguajes,
`Resultados/tabla_aceptacion_python_java.csv`):

| N (candidatos) | Aceptados | Rechazados | Eficiencia E (%) | ET (%) | E−ET |
|---|---|---|---|---|---|
| 1 000 | 511 | 489 | 51.10 | 50.00 | +1.10 |
| 5 000 | 2 468 | 2 532 | 49.36 | 50.00 | −0.64 |
| 10 000 | 4 943 | 5 057 | 49.43 | 50.00 | −0.57 |

Las tres eficiencias experimentales quedaron en torno al 50 % teórico, con
desviaciones de +1.10, −0.64 y −0.57 puntos porcentuales. La desviación
estándar teórica de E es σ(N) = √((1/M)(1−1/M)/N)·100 = 50/√N puntos
porcentuales: 1.58 (N = 10³), 0.71 (N = 5·10³) y 0.50 (N = 10⁴). Las
desviaciones observadas equivalen a 0.70σ, 0.91σ y 1.14σ —todas dentro del
rango esperado de ±2σ— y se reducen conforme crece N, confirmando que
NA/NG → 1/M = 50 % (ley de los grandes números).

### 3.3 Gráfica de la curva y de los histogramas

La guía pide «la gráfica de la curva y el histograma»; se generaron en `img/`:

| Archivo | Contenido |
|---|---|
| `curva_aceptados_rechazados.png` | Curva f(x) = 2x con los 1 000 candidatos: aceptados (azul, bajo la curva) y rechazados (rojo, sobre la curva), con la envolvente M·g(x) = 2 |
| `histograma_N1000.png` | Histograma (densidad) de los 511 valores aceptados con N = 1 000 frente a la curva teórica f(x) = 2x |
| `histograma_N5000.png` | Ídem con los 2 468 aceptados de N = 5 000 |
| `histograma_N10000.png` | Ídem con los 4 943 aceptados de N = 10 000 |
| `eficiencia_por_N.png` | Eficiencia experimental de cada N frente a la línea teórica ET = 50 % |

La forma triangular creciente del histograma replica la densidad objetivo
f(x) = 2x: hay más valores aceptados cerca de x = 1 (donde f es mayor y el
criterio U ≤ X se cumple más a menudo) que cerca de x = 0. La aproximación a
la curva teórica mejora con N: la media muestral de los aceptados pasó de
0.6614 (N = 1 000) a 0.6650 (N = 10 000), convergiendo a la media teórica
E[X] = ∫x·2x dx = 2/3 ≈ 0.6667.

### 3.4 Actividad complementaria: f(x) = 3x² (M = 3, U ≤ X²)

Segunda distribución de la guía, con los mismos N (`tabla_complementaria_python_java.csv`):

| N (candidatos) | Aceptados | Rechazados | Eficiencia E (%) | ET (%) | E−ET |
|---|---|---|---|---|---|
| 1 000 | 343 | 657 | 34.30 | 33.33 | +0.97 |
| 5 000 | 1 691 | 3 309 | 33.82 | 33.33 | +0.49 |
| 10 000 | 3 330 | 6 670 | 33.30 | 33.33 | −0.03 |

La eficiencia convergió al 33.33 % teórico (1/M = 1/3) y la desviación con
N = 10 000 fue de solo −0.03 puntos. Al subir M de 2 a 3 la eficiencia cayó de
≈50 % a ≈33 %: la constante M mide cuánto «sobra» de la envolvente M·g(x)
respecto de f(x), y cada punto de más de M se paga con candidatos rechazados.
Las gráficas están en `complementaria_curva.png` y
`complementaria_histograma.png`; la media de los aceptados (0.7465 con
N = 10 000) reproduce la media teórica E[X] = 3/4 = 0.75.

### 3.5 Experimento adicional: eficiencia según la semilla (misma N)

Para evidenciar el carácter aleatorio de cada ejecución se repitió el
experimento principal con N = 5 000 y cinco semillas (`*_eficiencia_por_semilla.csv`;
idéntico en ambos lenguajes):

| Semilla | Aceptados | Eficiencia E (%) | (E−ET)/σ |
|---|---|---|---|
| 12345 | 2 468 | 49.36 | −0.91 |
| 67890 | 2 500 | 50.00 | +0.00 |
| 246810 | 2 494 | 49.88 | −0.17 |
| 13579 | 2 470 | 49.40 | −0.85 |
| 999983 | 2 441 | 48.82 | −1.67 |

Con el mismo N la eficiencia varió entre 48.82 % y 50.00 % (σ = 0.71 puntos
porcentuales; todas dentro de ±2σ). Igual que en el APE-07: aumentar N mejora
la aproximación *esperada*, pero cada ejecución concreta fluctúa alrededor de
ET, y una corrida «con suerte» (semilla 67890, E = 50.00 %) puede clavar el
valor teórico por puro azar.

---

## 4. Análisis de resultados

**¿Coincidió la eficiencia experimental con la teórica del 50 %?** Sí, dentro
de lo esperable: E = 51.10 %, 49.36 % y 49.43 % para N = 1 000, 5 000 y
10 000, con desviaciones |E−ET| ≤ 1.14σ. La teoría dice que NA sigue una
Binomial(N, 1/M): con M = 2 la proporción aceptada converge a 1/2 y su
dispersión decrece como 1/√N (σ = 1.58 → 0.71 → 0.50 puntos porcentuales).
Ningún resultado quedó fuera de ±2σ, y el experimento por semillas mostró la
misma fluctuación con N fijo.

**¿Qué produce el aumento de N?** Más candidatos aceptados (511 → 2 468 →
4 943) y un histograma cada vez más pegado a la curva f(x) = 2x, pero NO una
eficiencia sistemáticamente «mejor»: E no tiende a superar el 50 %, tiende a
*acercarse* a él. N mejora la calidad de la muestra generada (la media
muestral convergió de 0.6614 a 0.6650 frente a 2/3), no la tasa de aceptación,
que está fijada por M.

**¿Por qué se rechazan candidatos?** Porque el método compra simplicidad con
rechazos: muestrea el rectángulo [0,1]×[0,M] (área M = 2) pero solo conserva
el área bajo f(x) (área 1). Todo candidato cuyo U cae en la franja entre
f(x) y M·g(x) se descarta; esa franja vale M−1 = 1, exactamente el 50 % del
rectángulo. En la actividad complementaria la franja vale 2 (M−1 = 2 de 3),
y por eso se rechazó el ≈66.7 % de los candidatos.

---

## 5. Conclusiones

1. Se implementó el algoritmo de aceptación-rechazo de Von Neumann de la guía
   en los dos lenguajes con la misma arquitectura MVC y el mismo LCG: ambas
   versiones produjeron **los mismos 1 000 de 1 000 candidatos (X, U) y
   exactamente los mismos aceptados, rechazados y eficiencias en los tres
   tamaños de muestra** de las dos actividades (principal y complementaria).
2. La eficiencia experimental validó la teoría: con f(x) = 2x y M = 2 se
   obtuvo E = 51.10 %, 49.36 % y 49.43 % (frente a ET = 50 %), y con
   f(x) = 3x² y M = 3 se obtuvo 34.30 %, 33.82 % y 33.30 % (frente a
   ET = 33.33 %); todas las desviaciones quedaron dentro de ±1.2σ de su
   Binomial(N, 1/M) correspondiente.
3. La relación M ↔ eficiencia quedó verificada experimentalmente: al pasar
   de M = 2 a M = 3 la fracción aceptada cayó de ≈1/2 a ≈1/3. La constante M
   es el precio del método: mide el área sobrante de la envolvente M·g(x) y
   cada unidad adicional de M se traduce en más trabajo de generación por
   muestra aceptada (con M = 3 se generan ≈3 candidatos por valor útil).
4. La precisión de la muestra generada mejora con N: el histograma de los
   aceptados reprodujo la forma de f(x) y su media convergió de 0.6614 a
   0.6650 (teórica 2/3), y de 0.7404 a 0.7465 (teórica 3/4) en la
   complementaria. La eficiencia, en cambio, no «mejora» con N: fluctúa
   alrededor de 1/M con dispersión 1/√N.
5. El método es correcto porque el generador lo es: el LCG validado con
   χ² y KS en el APE-06 produce candidatos uniformes, requisito para que la
   fracción aceptada converja a 1/M y la muestra a f(x); con la semilla 67890
   y N = 5 000 la eficiencia fue exactamente 50.00 %, dentro del rango normal
   de fluctuación.

---

## 6. Preguntas de control

**1. ¿Cuál es el fundamento matemático del método de aceptación-rechazo de
Von Neumann?**
Es un teorema de muestreo indirecto: si f(x) ≤ M·g(x) para todo x y X ~ g,
entonces el candidato X aceptado bajo el criterio «U ≤ f(X)/(M·g(X))» con
U ~ U(0,1) se distribuye exactamente según f(x). La prueba es un cálculo
condicional: P(X ∈ dx y acepte) = g(x)dx·f(x)/(M·g(x)) = f(x)dx/M; como la
probabilidad total de aceptar un candidato es ∫f(x)dx/M = 1/M, al dividir, la
densidad del aceptado es f(x). Geométricamente: se lanzan puntos (X, M·U)
uniformes sobre el rectángulo bajo M·g(x) y se conservan los que caen bajo
f(x); la fracción conservada es 1/M.

**2. ¿Por qué es necesario utilizar una constante M para aplicar este método?**
Porque el criterio exige una probabilidad: U debe compararse contra algo en
[0, 1]. La razón f(X)/g(X) no es una probabilidad (aquí vale 2X, que llega a
2), así que se normaliza con M ≥ max f(x)/g(x), y el criterio se convierte en
U ≤ f(X)/(M·g(X)) ∈ [0, 1]. Esa misma M define la envolvente M·g(x) ≥ f(x)
que garantiza que ningún candidato tenga probabilidad de aceptación mayor que
1, y de paso fija la eficiencia teórica 1/M. Si M se elige menor que el
máximo, el método falla: los candidatos con f(X)/g(X) > M tendrían «probabilidad»
> 1 y la muestra resultante queda sesgada hacia las zonas donde f/g es grande.

**3. ¿Qué representa la variable aleatoria uniforme U en el algoritmo?**
Es el «sorteo de la decisión»: dado el candidato X, U decide si se acepta o
no, con probabilidad de aceptar exactamente R = f(X)/(M·g(X)). Proyectada
sobre la gráfica, M·U es la altura del punto de prueba dentro del rectángulo
[0,1]×[0,M]: si cae bajo la curva f(X), el candidato se acepta. U es
independiente de X (consume el siguiente número del generador), y esa
independencia es la que hace válido el teorema del método. En esta práctica
R = 2X/2 = X, de ahí el criterio simplificado de la guía, U ≤ X.

**4. ¿Por qué algunos candidatos generados son rechazados?**
Por diseño del método: la propuesta uniforme g(x) = 1 genera candidatos en
todo [0, 1], pero la objetivo f(x) = 2x concentra su masa hacia x = 1. Para
un candidato X, la probabilidad de aceptarlo es f(X)/M = X: cercano a x = 0 se
acepta casi nunca (X ≈ 0.02 → 2 % de probabilidades) y cercano a x = 1 casi
siempre. En promedio se acepta la mitad (integral de f/(M·g) = 1/M = 50 %);
el resto cae en la franja entre la curva f(x) y la envolvente M·g(x) = 2 y se
descarta. Rechazar es el mecanismo que «reescribe» la distribución uniforme
hacia la triangular f(x) = 2x.

**5. ¿Qué relación existe entre la constante M y la eficiencia del algoritmo?**
Son inversas: ET = 1/M. El área del rectángulo de muestreo es M y el área
útil bajo f(x) es 1 (f es densidad), así que la fracción esperada de
aceptados es 1/M: con M = 2 se acepta el 50 % y con M = 3 el 33.33 %, que es
lo que midieron los experimentos (49.43 % y 33.30 % con N = 10 000). Además,
generar n valores aceptados cuesta en promedio M·n candidatos (2n números del
LCG cada uno). M es la «cinta métrica» del desperdicio: cuanto más parecida
es la envolvente a la objetivo (M → 1), más eficiente es el método.

**6. ¿Qué consecuencias tiene seleccionar una distribución propuesta muy
diferente de la distribución objetivo?**
Sube el costo y puede sesgar el resultado. El costo: si g cubre f muy por
encima (M grande), la eficiencia 1/M se hunde —por ejemplo, si para f(x) = 2x
se usara una propuesta que obligara a M = 10, solo se aceptaría el 10 % y se
generarían 10 candidatos por valor útil (20 números del generador por muestra).
El sesgo: si g asigna densidad (casi) nula donde f tiene masa, el método no
puede generar esos valores (la muestra nunca visita esa zona), o si M se
calcula mal por debajo del máximo real, se aceptan «demasiado fácil» las zonas
donde f/g excede a M y la muestra queda distorsionada. La regla práctica: g
debe ser fácil de muestrear y con forma lo más parecida posible a f (M cercano
a 1), como exige el requisito f(x) ≤ M·g(x) ∀x.

**7. ¿Qué sucede con la precisión de los resultados cuando se incrementa
el número de muestras?**
Mejora la calidad de la muestra generada, no la eficiencia. Por la ley de los
grandes números, el histograma de los aceptados se pega cada vez más a f(x) y
la eficiencia empírica converge a ET = 1/M con dispersión σ = √((1/M)(1−1/M)/N)
que decrece como 1/√N: aquí pasó de ±1.58 puntos porcentuales (N = 1 000) a
±0.50 (N = 10 000). El costo crece lineal con N (más candidatos generados),
así que duplicar la precisión de la muestra exige cuadruplicar N. La
contrapartida práctica es idéntica a la del APE-07: N mejora el promedio
esperado, no cada corrida individual.

**8. ¿En qué situaciones resulta conveniente utilizar aceptación-rechazo en
lugar del método de la transformada inversa?**
Cuando la transformada inversa no está disponible o es caro calcularla: (a)
densidades sin forma cerrada invertible (la CDF de una normal o una gamma no
se puede invertir con funciones elementales); (b) objetivos definidos a
trozos o solo proporcionales a una densidad conocida (el criterio solo usa
f/g, no requiere que f esté normalizada); (c) distribuciones multivariadas,
donde no existe una inversa práctica pero sí propuestas fáciles de muestrear;
(d) cuando se quiere reutilizar un generador uniforme certificado (el LCG
validado en el APE-06) sin implementar inversas numéricas. A cambio, cuesta
rechazos (eficiencia 1/M) y exige conocer M. En esta práctica la inversa de
f(x) = 2x es trivial (F(x) = x² → X = √u, cuatro líneas), pero se usó
aceptación-rechazo porque el objetivo era dominar el método que sí servirá
cuando la inversa no exista.

---

## 7. Archivos generados (Resultados/)

| Archivo | Contenido |
|---|---|
| `python_tabla_aceptacion.csv` / `java_tabla_aceptacion.csv` | N, aceptados, rechazados y eficiencia de f(x) = 2x |
| `tabla_aceptacion_python_java.csv` | Tabla cruzada mezclada con ET = 50 % |
| `python_tabla_complementaria.csv` / `java_tabla_complementaria.csv` | Ídem para f(x) = 3x² |
| `tabla_complementaria_python_java.csv` | Tabla cruzada complementaria con ET = 33.33 % |
| `python_candidatos.csv` / `java_candidatos.csv` | Primeros 1 000 candidatos: i, X, U, R, ¿aceptado? |
| `comparacion_secuencias.csv` | Comparación valor a valor de los candidatos Python vs Java |
| `python_eficiencia_por_semilla.csv` / `java_eficiencia_por_semilla.csv` | Experimento con 5 semillas (N = 5 000) |
