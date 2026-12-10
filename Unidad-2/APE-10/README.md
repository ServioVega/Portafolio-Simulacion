# APE-10: Análisis y generación computacional de distribuciones de probabilidad

## 1. Descripción del proyecto

Simulador en Python que genera y analiza 9 distribuciones de probabilidad mediante el
método de **aceptación-rechazo**, calcula sus medidas estadísticas y grafica su
comportamiento para comparar los resultados experimentales con los teóricos.

- **Propósito:** analizar e implementar computacionalmente diferentes distribuciones de
  probabilidad mediante la generación de variables aleatorias, para su aplicación en el
  modelado y simulación de sistemas reales.
- **Problema resuelto:** generar variables aleatorias reproducibles (semilla fija 2026)
  de distribuciones continuas y discretas, medir la eficiencia real del método de
  aceptación-rechazo y validar la convergencia de media, varianza y desviación
  experimental frente a los valores teóricos con N = 10 000 muestras.
- Incluye una **interfaz gráfica Tkinter** para ejecutar la simulación, modificar la
  cantidad de muestras/semilla y visualizar la gráfica de cada distribución, además de un
  modo consola sin GUI.

## 2. Tecnologías utilizadas

| Tecnología | Uso en el proyecto |
|---|---|
| **Python 3.10+** | Lenguaje principal |
| **NumPy** | Generación vectorizada de candidatos y semillas (`SeedSequence`) |
| **SciPy** | Distribuciones teóricas (PDF/PMF, media, varianza) |
| **Matplotlib** | Histogramas, curvas PDF/PMF y guardado de PNG |
| **Pandas** | Tabla comparativa y exportación a CSV |
| **Tkinter** | Interfaz gráfica de escritorio |

## 3. Instalación

1. Requisitos previos (Ubuntu/Debian):

```bash
sudo apt update
sudo apt install -y git python3 python3-venv python3-pip python3-tk
```

2. Clonar el repositorio y entrar a la carpeta del código:

```bash
git clone https://github.com/ServioVega/Portafolio-Simulacion.git
cd Portafolio-Simulacion/Unidad-2/APE-10/Codigo/APE10_Simulacion
```

3. Crear y activar entorno virtual (recomendado):

```bash
# Crear entorno virtual si no existe
if [ ! -d "venv" ]; then
    python3 -m venv venv
fi

# Activar entorno
source venv/bin/activate
```

4. Instalar dependencias:

```bash
pip install --upgrade pip
pip install -r requirements.txt
```

## 4. Uso

### Con interfaz gráfica (Tkinter)

```bash
python main.py
```

Pulsar **Generar** y seleccionar una fila de la tabla para ver su gráfica. Desde la
ventana se puede cambiar la cantidad de muestras (por defecto `10000`) y la semilla
(por defecto `2026`).

### Sin interfaz gráfica (consola)

```bash
python main.py --sin-gui
```

En ambos modos el programa imprime la tabla comparativa en consola, guarda las 9 gráficas
PNG en `APE-10/img/` y exporta la tabla completa a
`APE-10/Reporte_Tecnico/tabla_comparativa.csv`.

## 5. Estructura del proyecto

```
APE-10/
├── README.md                          # Documentación principal
├── Reporte_Tecnico/                   # Reporte técnico y tabla comparativa
│   ├── Reporte_Tecnico_APE-10.pdf
│   └── tabla_comparativa.csv
├── img/                               # Gráficos generados (9 distribuciones)
│   ├── uniforme.png, beta.png, erlang.png, triangular.png,
│   ├── exponencial.png, gamma.png, poisson.png,
│   └── johnson_su.png, normal.png
└── Codigo/APE10_Simulacion/           # Implementación con arquitectura MVC
    ├── requirements.txt               # Dependencias de Python
    ├── main.py                        # Punto de entrada (GUI o --sin-gui)
    ├── Modelo/                        # Lógica de generación y cálculo
    │   ├── distribuciones.py          # 9 distribuciones + aceptación-rechazo
    │   └── estadisticas.py            # Medidas teóricas/experimentales y tasas
    ├── Vista/                         # Presentación
    │   ├── graficos.py                # Histogramas + PDF/PMF + medias
    │   ├── tabla_vista.py             # Exportación CSV y salida por consola
    │   └── interfaz.py                # Ventana interactiva Tkinter
    └── Controlador/                   # Coordinación MVC
        └── controlador.py             # Orquesta generación, cálculo y exportación
```

- **`Modelo/`**: define las distribuciones, genera candidatos por aceptación-rechazo y
  calcula las estadísticas.
- **`Vista/`**: dibuja las gráficas, muestra la tabla/ventana y exporta los resultados.
- **`Controlador/`**: valida parámetros, deriva semillas independientes y conecta
  Modelo y Vista.

## 6. Metodología de generación

Todas las distribuciones se generan mediante **aceptación-rechazo**: se propone un
candidato x ~ g(x) y un uniforme u ~ U(0, 1); se acepta x si u < f(x)/(M·g(x)). Para
Johnson SU se acepta una normal latente Z ~ N(0, 2²) y luego se transforma. Se usan
semillas independientes derivadas de la semilla base `2026` (`SeedSequence.spawn(9)`),
lotes vectorizados con NumPy y conteo exacto de intentos reales. La varianza
experimental usa divisor N (`ddof=0`).

## 7. Información adicional

### Distribuciones y parámetros

| Distribución | Parámetros | Aceptación teórica | Aceptación experimental (N = 10 000) |
|---|---|---:|---:|
| Uniforme | a=2, b=8 | 50,00 % | 49,97 % |
| Beta | α=2, β=3 | 56,25 % | 56,01 % |
| Erlang | k=3, θ=2 | 50,00 % | 50,40 % |
| Triangular | a=2, moda=5, b=10 | 50,00 % | 50,02 % |
| Exponencial | θ=3 | 50,00 % | 49,86 % |
| Gamma | k=2.5, θ=1.4 | 50,00 % | 50,33 % |
| Poisson | λ=4 | 50,00 % | 49,61 % |
| Johnson SU | a=-0.5, b=1.6, escala=2 | 50,00 % | 49,82 % |
| Normal | μ=10, σ=2 | 50,00 % | 50,17 % |

### Resultados principales

- Las medias y varianzas experimentales convergen a las teóricas con n = 10 000
  (p. ej., Normal: media experimental 10.0005 vs teórica 10.0000).
- La tasa de aceptación experimental coincide con la teórica en las 9 distribuciones,
  lo que evidencia que la eficiencia del método depende de qué tan bien la propuesta
  g(x) se ajuste a la distribución objetivo f(x).

### Capturas

Las gráficas generadas por el programa se guardan en la carpeta [`img/`](img/) (una por
distribución: histograma + PDF/PMF teórica + líneas de media teórica y experimental).

---
**Asignatura:** Simulación — Ciclo 5 · **Unidad:** U2 · **Práctica:** Nro. 10 ·
**Docente:** José O. Guamán Q. · **Fecha:** 03 – 04 de diciembre de 2026
