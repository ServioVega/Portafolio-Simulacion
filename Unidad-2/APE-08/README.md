# APE-08 · Generación de variables aleatorias mediante el método de Transformada Inversa

| | |
|---|---|
| **Asignatura** | Simulación |
| **Ciclo** | 5 |
| **Unidad** | U2 · Generación de números pseudoaleatorios y generación de variables aleatorias |
| **Práctica** | Nro. 08 |
| **Docente** | José O. Guamán Q. |
| **Fecha** | Jueves 19 y viernes 20 de noviembre de 2026 |

**Objetivo:** implementar el método de la Transformada Inversa para generar
variables aleatorias con distribuciones específicas. De él se desprenden los
objetivos específicos de la guía: generar variables uniformes y exponenciales,
implementar la Transformada Inversa (`X = Fₓ⁻¹(U)`) y comparar las muestras
obtenidas con las distribuciones teóricas.

---

## 1. Estructura del repositorio

```
APE-08/
├── README.md               → Este archivo
├── Reporte_Tecnico/        → Reporte técnico de la práctica
├── img/                    → Gráficas PNG (Algoritmos 1, 3 y 5)
├── Resultados/             → CSV de secuencias, estadísticas y comparaciones
└── Codigo/
    ├── APE8_Simulacion/            → Implementación en PYTHON (MVC)
    │   ├── main.py                 → Punto de entrada del programa
    │   ├── requirements.txt        → matplotlib (gráficas); resto, stdlib
    │   ├── Modelo/                 → lcg.py (generador) y transformada.py
    │   ├── Vista/                  → grafica.py e tabla.py (histogramas y consola)
    │   └── Controlador/            → controlador.py: experimentos y CSV
    └── APE8_Simulacion_Java/       → Implementación en JAVA (MVC)
        ├── Main.java               → Punto de entrada del programa
        ├── modelo/                 → LCG.java y Transformada.java
        ├── vista/                  → Grafica.java y Tabla.java
        ├── controlador/            → Controlador.java
        ├── compilar.sh             → Compila (javac -encoding UTF-8 ...)
        ├── ejecutar.sh             → Ejecuta (java -Dfile.encoding=UTF-8 Main)
        └── limpiar.sh              → Borra los archivos .class
```

**Cómo ejecutar** (probado en Linux desde la terminal o VS Code):

```bash
# ---- Python ----
cd Unidad-2/APE-08/Codigo/APE8_Simulacion
python3 main.py                     # ejecución completa (guía)
python3 main.py --semilla 67890     # cambia la semilla del experimento
python3 main.py --sin-graficas      # omite la generación de imágenes

# ---- Java ----
cd Unidad-2/APE-08/Codigo/APE8_Simulacion_Java
./compilar.sh                       # javac (requiere JDK 11+)
./ejecutar.sh                       # java
./limpiar.sh                        # borra los .class
```

Ambos programas escriben sus CSV en `Resultados/` y sus gráficas en `img/`
(mismos nombres de archivo: la segunda ejecución actualiza la imagen con la
misma información, porque ambos lenguajes producen la misma secuencia). Si se
ejecutan los dos con la misma semilla, cada uno detecta los CSV del otro y
**compara automáticamente las secuencias U y X y mezcla la tabla cruzada de
estadísticas por λ**.

---

## 2. Fundamento y correspondencia con la guía

El método de la Transformada Inversa genera variables aleatorias de cualquier
distribución cuya función de distribución acumulada (FDA) tenga inversa: se
genera una uniforme `U ∈ (0,1)` y se calcula `X = Fₓ⁻¹(U)`. Para la
exponencial de tasa λ, la FDA es `F(x) = 1 − e^(−λx)` y, despejando:

```
X = − ln(1 − U) / λ        Media teórica = 1/λ        Varianza teórica = 1/λ²
```

Las uniformes provienen del LCG de la unidad (`X(n+1) = (a·X(n)+c) mod m`,
`U = X/m`), el mismo de los APE-05 a 07: `a = 1664525`, `c = 1013904223`,
`m = 2³²`, semilla `X(0) = 12345`, validado estadísticamente en el APE-06.
La guía define 5 algoritmos; su correspondencia con el código:

| Elemento de la guía | Python | Java |
|---|---|---|
| Algoritmo 1 · `Generar_Uniformes`: N = 10 000, media, varianza, histograma | `Controlador/controlador.py` + `Modelo/transformada.py · media()/varianza()` + `Vista/grafica.py · graficar_uniforme()` | `Controlador.java` + `Transformada.java` + `Grafica.java · graficarUniforme()` |
| Algoritmo 2 · `Transformada_Inversa`: λ = 0.5, `X = −LN(1−U)/λ`, verificar λ > 0, primeros 10 valores | `transformada.py · validar_lambda()/transformar_inversa()/generar_exponencial()` | `Transformada.java · validarLambda()/transformarInversa()/generarExponencial()` |
| Algoritmo 3 · `Comparar_Distribuciones`: histograma de X + densidad teórica `f(x) = λ·e^(−λx)` con título, ejes y leyenda | `grafica.py · graficar_exponencial()` | `Grafica.java · graficarExponencial()` |
| Algoritmo 4 · `Comparar_Estadisticas`: media/varianza experimentales vs 1/λ y 1/λ², errores porcentuales | `transformada.py · error_porcentual()` + `tabla.py · imprimir_estadisticas_x()` | `Transformada.java · errorPorcentual()` + `Tabla.java · imprimirEstadisticasX()` |
| Algoritmo 5 · `Comparar_Valores_Lambda`: λ = [0.5, 1.0, 2.0], histograma comparativo | `controlador.py · _experimento_lambda()` + `grafica.py · graficar_comparacion_lambda()` | bucle del `Controlador` + `Grafica.java · graficarComparacionLambda()` |

Detalle de implementación: la muestra principal (λ = 0.5) y la fila λ = 0.5 del
Algoritmo 5 se generan con un LCG **reinicio** con la misma semilla, de modo
que ambas usan la secuencia U(1…10 000) y sus resultados coinciden entre sí y
entre lenguajes. La varianza se calcula poblacional (división entre N), como
promedio de las desviaciones al cuadrado respecto de la media.

---

## 3. Resultados esperados

### 3.1 Verificación Python = Java (misma secuencia con los mismos parámetros)

Con la semilla 12345 ambos programas exportan sus primeros 1 000 valores U y
las correspondientes X; al ejecutar el segundo, compara valor a valor
(`Resultados/comparacion_secuencias.csv`, tolerancia 10⁻¹² para U y 10⁻⁹ para X):

```
Secuencias idénticas: SÍ ✔   (1000 de 1000 valores iguales)
Variables exponenciales X(i) idénticas: SÍ ✔ (1000 de 1000)
```

| i | U(i) | X(i) con λ = 0.5 | | i | U(i) | X(i) con λ = 0.5 |
|---|---|---|---|---|---|---|
| 1 | 0.0204026857 | 0.0412273912 | | 6 | 0.1124616691 | 0.2386071377 |
| 2 | 0.0165478482 | 0.0333725866 | | 7 | 0.4958894053 | 1.3699192019 |
| 3 | 0.5431557945 | 1.5668257064 | | 8 | 0.5483488443 | 1.5896903530 |
| 4 | 0.6349040561 | 2.0151901998 | | 9 | 0.5961001171 | 1.8131764926 |
| 5 | 0.9100295138 | 4.8165471862 | | 10 | 0.7834504161 | 3.0598714652 |

Las diferencias entre los CSV de ambos lenguajes son de ±1 en el décimo
quinto decimal del `u_i` (redondeo de `printf` entre CPython y la JVM); todos
los resultados estadísticos son **exactamente iguales** en los dos lenguajes,
porque el algoritmo y la aritmética son idénticos.

### 3.2 Resultado esperado 1: muestra uniforme U(0,1)

Algoritmo 1 con N = 10 000: media experimental **0.498770** (teórica 0.5,
error 0.246 %) y varianza experimental **0.083012** (teórica 1/12 = 0.083333,
error 0.386 %). El histograma (`img/histograma_uniforme.png`) muestra las
frecuencias prácticamente planas en [0, 1), tal como exige la densidad
f(u) = 1. Generar estas uniformes tomó 0.0031 s en Python y 0.0006 s en Java.

### 3.3 Resultados esperados 2 y 3: muestra exponencial, histograma y densidad teórica

Algoritmos 2 y 3 con λ = 0.5: 10 000 variables exponenciales generadas con la
Transformada Inversa (0.0047 s en Python, 0.0009 s en Java), cuyos primeros
10 valores se muestran en la Tabla anterior. El histograma empírico
(`img/exponencial_histograma_teorica.png`) queda cubierto por la curva teórica
f(x) = 0.5·e^(−0.5·x): concentración fuerte cerca de cero y cola derecha
larga (máximo de la muestra: 19.02). El 63.39 % de la muestra quedó por
debajo de 2 (= 1/λ), frente al 63.21 % teórico (F(2) = 1 − e^(−1)).

### 3.4 Resultado esperado 4: tabla de medidas estadísticas (Algoritmo 4)

Media y varianza experimentales frente a las teóricas, con errores porcentuales
(semilla 12345; idéntico en Python y Java):

| Muestra | Media exp. | Media teórica | Error % | Varianza exp. | Varianza teórica | Error % |
|---|---|---|---|---|---|---|
| Exponencial λ = 0.5 | 1.985813 | 2.000000 | 0.709 | 3.953527 | 4.000000 | 1.162 |

### 3.5 Resultado esperado 5: tabla de Resultados Esperados (Algoritmo 5)

La tabla «Por calcular» de la guía, completada con las ejecuciones de ambos
programas (misma secuencia U para cada λ, N = 10 000):

| λ | Media teórica | Media experimental | Varianza teórica | Varianza experimental |
|---|---|---|---|---|
| 0.5 | 2.00 | 1.985813 | 4.00 | 3.953527 |
| 1.0 | 1.00 | 0.992906 | 1.00 | 0.988382 |
| 2.0 | 0.50 | 0.496453 | 0.25 | 0.247095 |

Los errores porcentuales respecto de los valores teóricos son **0.709 % en la
media y 1.162 % en la varianza para los tres valores de λ**. No es casualidad:
Xλ = −ln(1−U)/λ es la muestra con λ = 1 dividida entre λ, así que el error
*relativo* no depende de λ — solo del azar de la secuencia U(1…10 000). La
gráfica comparativa (`img/comparacion_lambda.png`) muestra los tres histogramas
con su densidad teórica: al aumentar λ la masa se concentra progresivamente
cerca de cero y la cola derecha se acorta.

---

## 4. Preguntas de control (guía, sección 7)

**1. ¿Por qué es necesario generar primero números aleatorios uniformes para
aplicar el método de la Transformada Inversa?**
Porque la Transformada Inversa parte de un teorema que exige exactamente eso:
si U ~ U(0,1) y F es una FDA, entonces X = F⁻¹(U) tiene distribución F. La
uniforme es la «materia prima» universal que produce cualquier generador
pseudoaleatorio (aquí, el LCG): la inversa de la FDA solo re-etiqueta cada
probabilidad U ∈ (0,1) por el cuantil x correspondiente. Sin una U uniforme
bien generada, la transformación hereda el sesgo: si U no cubriera (0,1) de
forma equiprobable, X seguiría una distribución distorsionada. Por eso la
unidad primero valida el generador (χ² y KS en el APE-06) y después lo usa
para transformar.

**2. ¿Qué relación existe entre la función de distribución acumulada y su
función inversa?**
Son funciones inversas una de la otra: F(x) = P(X ≤ x) asigna a cada valor x
su probabilidad acumulada, y F⁻¹(u) devuelve el cuantil x cuya probabilidad
acumulada es u, de modo que F⁻¹(F(x)) = x. Gráficamente son la reflexión de F
respecto de la recta y = x. En esta práctica se ve con total claridad:
F(x) = 1 − e^(−λx) y al despejar x se obtiene F⁻¹(u) = −ln(1−u)/λ, la fórmula
que implementa el programa. La uniforme juega el papel de «probabilidad u»:
dado u, la inversa devuelve el único valor x con P(X ≤ x) = u.

**3. ¿Por qué la distribución exponencial presenta una mayor concentración de
valores cerca de cero?**
Porque su densidad f(x) = λ·e^(−λx) es estrictamente decreciente y alcanza su
máximo en x = 0, donde f(0) = λ: los valores pequeños son los más probables y
la probabilidad cae exponencialmente al crecer x. En términos de la
Transformada Inversa, un rango pequeño de probabilidades u cercanas a 0 se
mapea en un rango amplio de valores x cercanos a 0. El modelo detrás es de
«tiempo de espera sin memoria»: lo más probable es que el evento ocurra pronto.
Los datos lo confirman: el 63.39 % de la muestra con λ = 0.5 quedó por debajo
de 2, y el histograma (`img/exponencial_histograma_teorica.png`) muestra la
masa concentrada en el primer tercio del dominio con una cola que se extiende
hasta 19.02.

**4. ¿Qué sucede con la media y la varianza cuando aumenta el parámetro λ?**
Ambas disminuyen: la media es 1/λ y la varianza 1/λ², así que duplicar λ
reduce la media a la mitad y la varianza a la cuarta parte. En la Tabla 3.5:
2.00 → 1.00 → 0.50 en la media y 4.00 → 1.00 → 0.25 en la varianza. La
interpretación es directa: una tasa λ mayor significa eventos más frecuentes,
por lo que el tiempo de espera promedio se acorta y, además, es menos variable
(la varianza decae aún más rápido). En el histograma comparativo se observa
cómo con λ = 2 la masa se apiña en x ∈ [0, 1] mientras que con λ = 0.5 la cola
llega a x > 12.

**5. ¿Por qué existen diferencias entre las medidas estadísticas
experimentales y las teóricas?**
Por el error de muestreo: las medidas experimentales se calculan sobre una
muestra finita de 10 000 valores que es solo una de las infinitas muestras
posibles; cada secuencia produce su propia media y varianza, que fluctúan
alrededor del valor teórico con un orden de magnitud cercano a 1/√N (≈ 1 %
para N = 10 000, coherente con los errores observados de 0.709 % y 1.162 %).
No es un error «del programa»: la evidencia es que Python y Java, con la misma
secuencia, produjeron exactamente las mismas medidas — la diferencia frente a
la teoría proviene del azar de la secuencia, no del lenguaje. Y como la
varianza es un promedio de cuadrados, es más sensible a los valores extremos
de la cola que la media; por eso su error (1.162 %) duplica al de la media
(0.709 %). Aumentar N reduce el error esperado como 1/√N, la misma ley de los
APE anteriores.

**6. ¿Qué ventajas ofrece el método de la Transformada Inversa frente a la
generación directa de variables aleatorias?**
Es **exacto** (no aproxima la distribución, la reproduce por construcción),
**eficiente** (una sola uniforme por variable y operaciones baratas — aquí un
logaritmo—), **reproducible y trazable**: la misma semilla genera la misma
secuencia de X en ambos lenguajes, lo que permitió la verificación cruzada
1 000/1 000; y si se registra la U de origen, todo el experimento es
auditable. Es además **general**: basta con que la FDA tenga inversa, y el
mismo esqueleto de código sirve para uniforme, exponencial, triangular u otra
cualquiera. Frente a «generación directa» (p. ej. un generador nativo de
exponenciales o métodos de rechazo), destaca por su transparencia didáctica:
la fórmula de la guía es exactamente la del código, y cada X(i) queda
determinada por su U(i).

**7. ¿En qué situaciones reales podría utilizarse una distribución exponencial
para modelar tiempos de espera?**
En cualquier proceso donde los eventos ocurran de forma independiente a tasa
constante: tiempo entre llegadas de clientes a un cajero o a un call center,
llegada de paquetes a un enrutador o de peticiones a un servidor web
(los tiempos entre llegadas del modelo de colas M/M/1 del APE-03 son
exponenciales), tiempo entre fallos de un componente electrónico (fiabilidad
y mantenibilidad), llegada de pacientes a urgencias, tiempo entre transacciones
bancarias y entre pedidos en una plataforma de comercio electrónico. En todos
ellos λ es la tasa promedio de eventos por unidad de tiempo y 1/λ el tiempo
medio entre eventos, exactamente la relación media = 1/λ que la tabla de la
guía permite verificar experimentalmente.

---

## 5. Conclusiones

1. Se implementó la Transformada Inversa de la guía en los dos lenguajes con
   la misma arquitectura MVC y el mismo LCG: ambos produjeron **la misma
   secuencia (1 000 de 1 000 valores U idénticos) y las mismas 1 000 variables
   exponenciales X**, y exactamente las mismas estadísticas, cumpliendo los
   cinco resultados esperados de la guía.
2. Las muestras se ajustan a la teoría: la uniforme dio media 0.498770
   (error 0.246 %) y varianza 0.083012 (error 0.386 %); la exponencial λ = 0.5
   dio media 1.985813 (error 0.709 %) y varianza 3.953527 (error 1.162 %), y
   el histograma empírico quedó cubierto por la densidad teórica.
3. La tabla «Por calcular» de la guía quedó completada para λ = 0.5, 1.0 y
   2.0, evidenciando que media = 1/λ y varianza = 1/λ² decrecen al aumentar la
   tasa; el error porcentual resultó idéntico (0.709 % y 1.162 %) para los
   tres λ, porque la Transformada Inversa solo escala la muestra con λ = 1.
4. El 63.39 % de la muestra cayó por debajo de 1/λ = 2 (teórico 63.21 %),
   confirmando la concentración cerca de cero que caracteriza al proceso de
   Poisson cuyo tiempo entre eventos modela la exponencial.
5. Java volvió a ser el más rápido en la generación y transformación
   (≈ 5× en ambos pasos para N = 10 000), aunque para este tamaño la diferencia
   total es de milisegundos; la ventaja decisiva de ambos programas es la
   reproducibilidad total entre lenguajes.

---

## 6. Archivos generados (Resultados/ e img/)

| Archivo | Contenido |
|---|---|
| `python_secuencia.csv` / `java_secuencia.csv` | Primeros 1 000 valores U(i) de cada lenguaje |
| `python_exponencial.csv` / `java_exponencial.csv` | Primeros 1 000 valores X(i) con su U de origen (λ = 0.5) |
| `comparacion_secuencias.csv` | Comparación valor a valor Python vs Java (U y X) |
| `python_estadisticas.csv` / `java_estadisticas.csv` | Media y varianza (exp. vs teórica) de la uniforme y de la exponencial |
| `estadisticas_python_java.csv` | Tabla cruzada de estadísticas por lenguaje |
| `python_tabla_lambda.csv` / `java_tabla_lambda.csv` | Tabla de Resultados Esperados por λ (media y varianza con errores %) |
| `tabla_lambda_python_java.csv` | Tabla cruzada por λ de ambos lenguajes |
| `img/histograma_uniforme.png` | Histograma de la muestra U(0,1) con densidad y media teóricas |
| `img/exponencial_histograma_teorica.png` | Histograma de X con la densidad teórica f(x) = λ·e^(−λx) |
| `img/comparacion_lambda.png` | Histogramas y densidades para λ = 0.5, 1.0 y 2.0 |
