"""Punto de inicio del programa APE-10 (arquitectura MVC)."""
from pathlib import Path
import sys

# Asegura imports relativos al paquete MVC sin importar desde donde se ejecute
sys.path.insert(0, str(Path(__file__).resolve().parent))

from Controlador.controlador import ejecutar
from Vista.interfaz import mostrar_ventana

if __name__ == '__main__':
    if '--sin-gui' in sys.argv:
        ejecutar()
    else:
        mostrar_ventana(ejecutar)
