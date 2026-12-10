"""Vista/interfaz.py: interfaz grafica Tkinter para ejecutar y explorar la simulacion."""
from Vista.graficos import crear_grafica


def mostrar_ventana(ejecutar):
    import tkinter as tk
    from tkinter import ttk, messagebox
    from matplotlib.backends.backend_tkagg import FigureCanvasTkAgg

    ventana = tk.Tk()
    ventana.title('Práctica 10 - Distribuciones de probabilidad')
    ventana.geometry('1000x750')
    resultados = []
    panel = ttk.Frame(ventana)
    panel.pack(fill='x', padx=12, pady=10)
    ttk.Label(panel, text='Muestras:').pack(side='left')
    cantidad = ttk.Entry(panel, width=10)
    cantidad.insert(0, '10000')
    cantidad.pack(side='left', padx=5)
    ttk.Label(panel, text='Semilla:').pack(side='left')
    semilla = ttk.Entry(panel, width=10)
    semilla.insert(0, '2026')
    semilla.pack(side='left', padx=5)
    columnas = ('Distribución', 'Media T', 'Media E', 'Varianza T', 'Varianza E', 'Aceptación %')
    tabla = ttk.Treeview(ventana, columns=columnas, show='headings', height=9)
    for columna in columnas:
        tabla.heading(columna, text=columna)
        tabla.column(columna, width=140, anchor='center')
    tabla.pack(fill='x', padx=12)
    grafica = ttk.Frame(ventana)
    grafica.pack(fill='both', expand=True)
    estado = ttk.Label(ventana, text='Genera las muestras y selecciona una distribución.')
    estado.pack(pady=5)

    def mostrar(evento=None):
        if not tabla.selection():
            return
        for elemento in grafica.winfo_children():
            elemento.destroy()
        datos = resultados[int(tabla.selection()[0])]
        lienzo = FigureCanvasTkAgg(crear_grafica(*datos), master=grafica)
        lienzo.draw()
        lienzo.get_tk_widget().pack(fill='both', expand=True)

    def generar():
        try:
            nuevos = ejecutar(int(cantidad.get()), int(semilla.get()))
            resultados[:] = nuevos
            for elemento in tabla.get_children():
                tabla.delete(elemento)
            for indice, (_, _, _, fila) in enumerate(resultados):
                claves = ['Media teórica', 'Media experimental', 'Varianza teórica',
                          'Varianza experimental', 'Aceptación experimental (%)']
                tabla.insert('', 'end', iid=str(indice), values=[fila['Distribución']] +
                             [f'{fila[clave]:.4f}' for clave in claves])
            tabla.selection_set('0')
            mostrar()
            estado.config(text='CSV guardado en Reporte_Tecnico/ y nueve gráficas en img/.')
        except (ValueError, OSError) as error:
            messagebox.showerror('Error', str(error))

    ttk.Button(panel, text='Generar', command=generar).pack(side='left', padx=10)
    tabla.bind('<<TreeviewSelect>>', mostrar)
    ventana.mainloop()
