"""Modelo/distribuciones.py: definicion de distribuciones y generacion por aceptacion-rechazo."""
import numpy as np
from scipy import stats

# Nombre, distribucion teorica, parametros y probabilidad de aceptacion esperada.
DISTRIBUCIONES = [
    ('Uniforme', stats.uniform(loc=2, scale=6), 'a=2, b=8', .5),
    ('Beta', stats.beta(2, 3), 'alfa=2, beta=3', 9/16),
    ('Erlang', stats.erlang(3, scale=2), 'k=3, theta=2', .5),
    ('Triangular', stats.triang(3/8, loc=2, scale=8), 'a=2, moda=5, b=10', .5),
    ('Exponencial', stats.expon(scale=3), 'theta=3', .5),
    ('Gamma', stats.gamma(2.5, scale=1.4), 'k=2.5, theta=1.4', .5),
    ('Poisson', stats.poisson(4), 'lambda=4', .5),
    ('Johnson SU', stats.johnsonsu(-.5, 1.6, scale=2), 'a=-0.5, b=1.6, escala=2', .5),
    ('Normal', stats.norm(10, 2), 'media=10, sigma=2', .5),
]


def proponer(nombre, azar, cantidad):
    """Genera candidatos y su probabilidad de aceptacion f(x)/(M*g(x))."""
    if nombre == 'Uniforme':
        x = azar.uniform(-1, 11, cantidad)
        return x, (x >= 2) & (x <= 8)
    if nombre == 'Beta':
        x = azar.uniform(0, 1, cantidad)
        return x, stats.beta.pdf(x, 2, 3) / (16/9)
    if nombre in ('Erlang', 'Gamma'):
        forma, escala = (3., 2.) if nombre == 'Erlang' else (2.5, 1.4)
        escala_propuesta = escala * 2 ** (1/forma)
        x = azar.gamma(forma, escala_propuesta, cantidad)
        return x, np.exp(-x * (1/escala - 1/escala_propuesta))
    if nombre == 'Triangular':
        x = azar.uniform(2, 10, cantidad)
        return x, 4 * stats.triang.pdf(x, 3/8, loc=2, scale=8)
    if nombre == 'Exponencial':
        x = azar.exponential(6, cantidad)
        return x, np.exp(-x/6)
    if nombre == 'Poisson':
        tasa_propuesta = 4. + np.log(2)
        x = azar.poisson(tasa_propuesta, cantidad)
        return x, np.power(4./tasa_propuesta, x)
    if nombre == 'Johnson SU':
        z = azar.normal(0, 2, cantidad)
        return 2*np.sinh((z+.5)/1.6), np.exp(-3*z*z/8)
    if nombre == 'Normal':
        x = azar.normal(10, 4, cantidad)
        return x, np.exp(-3*((x-10)/2)**2/8)
    raise ValueError('Distribución desconocida')


def generar_muestras(nombre, cantidad, azar, tasa):
    """Acepta candidatos hasta completar la muestra; cuenta los intentos reales."""
    muestras = []
    intentos = 0
    while len(muestras) < cantidad:
        faltan = cantidad - len(muestras)
        # Generamos candidatos por grupos para acelerar la ejecucion.
        grupo = min(100_000, max(128, int(faltan/tasa*1.15)))
        candidatos, probabilidad = proponer(nombre, azar, grupo)
        aceptados = azar.random(grupo) < np.clip(probabilidad, 0, 1)
        # Posiciones de los candidatos aceptados.
        posiciones = np.flatnonzero(aceptados)
        muestras.extend(candidatos[posiciones[:faltan]])
        # Si completamos la muestra, contamos solo hasta el ultimo exito.
        intentos += int(posiciones[faltan-1])+1 if len(posiciones) >= faltan else grupo
    return np.array(muestras), intentos
