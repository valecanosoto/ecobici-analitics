# Análisis exploratorio de los viajes del sistema de bicicletas compartidas Ecobici (CDMX)

Programa en Java que lee un CSV de viajes de Ecobici CDMX (https://ecobici.cdmx.gob.mx/datos-abiertos/), conserva solo los viajes que cumplen los filtros elegidos y escribe el resultado en un CSV nuevo. Las filas que no se pueden procesar se registran en un log de errores. Se puede ejecutar de forma **secuencial** o **concurrente** y comparar el rendimiento de ambas versiones.
---

## 1. Requisitos

JDK 25 (con una versión anterior el proyecto no compila).

Para revisar la versión instalada:

```bash
java -version
javac -version
```

Ambos deben indicar `25`.

---

### Archivo de datos

El usuario debe contar con el archivo CSV de viajes y colocarlo en la carpeta `Datos/` dentro del proyecto ya que no se incluye en el proyecto debido a su peso. También puede descargarse [aquí](https://drive.google.com/file/d/1wWr96ZxhHzs3AX2GDvMuort47BWkQbSC/view?usp=sharing).


`Datos/muestra.csv` es la ruta que el programa usa por defecto. Para usar otro archivo, cámbiala desde el menú (opción 4) al ejecutar.

### Formato esperado del CSV

- Separado por comas, con encabezado en la primera línea.
- Debe tener estas columnas (el orden no importa, se buscan por nombre):

  `Genero_Usuario, Edad_Usuario, Bici, Ciclo_Estacion_Retiro, Fecha_Retiro, Hora_Retiro, Ciclo_Estacion_Arribo, Fecha_Arribo, Hora_Arribo`

| Campo | Formato | Ejemplo |
|---|---|---|
| Género | `M` o `F` | `F` |
| Edad, Bici | entero | `35`, `3310` |
| Fechas | `AAAA-MM-DD` | `2025-03-14` |
| Horas | `HH:MM:SS` | `09:10:00` |

Ejemplo de `muestra.csv`:

```csv
Genero_Usuario,Edad_Usuario,Bici,Ciclo_Estacion_Retiro,Fecha_Retiro,Hora_Retiro,Ciclo_Estacion_Arribo,Fecha_Arribo,Hora_Arribo
M,28,4521,271,2025-03-14,08:05:12,105,2025-03-14,08:21:40
F,35,3310,027,2025-03-14,09:10:00,064,2025-03-14,09:32:15
F,22,1187,105,2025-03-15,18:45:30,271,2025-03-15,19:02:01
M,41,2290,064,2025-03-16,07:15:00,027,2025-03-16,07:40:22
```

---

## 2. Estructura del proyecto

```
Código/SistemaEcobici/
├── Datos/                     ← CSV de entrada y archivos generados (no se sube a Git)
└── src/
    ├── App.java               ← punto de entrada: menú → elegir modo → procesar
    ├── interfaz/Menu.java     ← menú interactivo para armar la consulta
    ├── modelos/               ← Consulta, Viaje, Filtro, Columnas
    ├── filtros/               ← FiltroFecha, FiltroSexo, FiltroEdad
    ├── utilidades/            ← Validadores (género, edad, fecha, hora)
    ├── io/                    ← DivisorArchivo, GestorTemporal, EscritorSincronizado, LogErrores
    ├── procesamiento/         ← Procesador, ProcesadorSecuencial,
    │                            ManagerConcurrente, Worker
    └── metricas/              ← Metricas, Benchmark (experimento), Estadisticas
```

---

## 3. Compilar y ejecutar

### Desde un IDE:

1. **Abrir el proyecto:** *File → Open* → carpeta del repositorio.
2. **Configurar el módulo:** *File → Project Structure* (`Ctrl + Alt + Shift + S`):
   - **Project:** SDK = **25**, Language level = **25**.
   - **Modules → Sources:** la carpeta `Código/SistemaEcobici/src` debe estar marcada como **Sources** (en azul). Si no hay módulo, crea uno con *+ → New Module → Java*:
     - Name: `SistemaEcobici`
     - Location: `…/Código`
     - Sin *sample code*.
3. **Ejecutar:** abre `App.java` y presiona el triángulo verde junto a `main`.
4. **Directorio de trabajo:** en *Run → Edit Configurations… → App*, pon *Working directory* = `…/Código/SistemaEcobici`. Así se encuentra `Datos/muestra.csv`.

### Desde terminal (Windows, Linux y macOS)

Desde la carpeta `Código/SistemaEcobici`:

```bash
# Compilar: javac sigue las dependencias desde App.java y compila todo src/
javac -encoding UTF-8 -d bin -sourcepath src src/App.java

# Ejecutar
java -cp bin App
```

Los mismos comandos funcionan en PowerShell, CMD, Git Bash y en terminales de Linux y macOS. La carpeta `bin/` está en el `.gitignore`.

---

## 4. Uso

El programa tiene dos pasos:

**Paso 1: menú de filtros** (armar la consulta)

```
1. Agregar filtro por fecha
2. Agregar filtro por género
3. Agregar filtro por edad
4. Cambiar la ruta del CSV
5. Ver configuración actual
6. Quitar todos los filtros
7. Iniciar procesamiento
0. Salir
```

- Se pueden agregar varios filtros. Un viaje se conserva solo si cumple todos (se combinan con Y lógico).
- Sin filtros, se conservan todos los viajes válidos.
- Los rangos de fecha y edad incluyen los extremos del intervalo.

**Paso 2: modo de procesamiento** (aparece al elegir la opción 7)

```
1. Secuencial
2. Con hilos (Manager-Worker)
3. Ambos y comparar
4. Experimento de rendimiento (rendimiento.csv)
```

## 5. Archivos de salida

Todos los archivos se crean en una **subcarpeta nueva** llamada `Resultados_AAAAMMDD_HHmmss` (la marca es la fecha y hora de la ejecución), ubicada junto al CSV de entrada. Con la ruta por defecto, esa subcarpeta se crea dentro de `Código/SistemaEcobici/Datos/`. Al terminar, el programa muestra la ruta completa:

```
Resultados en C:\...\Datos\Resultados_20261206_153000\salida.csv y C:\...\Datos\Resultados_20261206_153000\errores.log
Resumen estadístico en C:\...\Datos\Resultados_20261206_153000\resumen_estadistico.csv
```

| Opción | Archivos generados |
|---|---|
| 1. Secuencial / 2. Con hilos | `salida.csv`, `errores.log`, `resumen_estadistico.csv` |
| 3. Ambos y comparar | `salida_secuencial.csv`, `errores_secuencial.log`, `resumen_estadistico_secuencial.csv`, `salida_hilos.csv`, `errores_hilos.log`, `resumen_estadistico_hilos.csv` |
| 4. Experimento | `rendimiento.csv`, `benchmark_salida.csv` y `benchmark_errores.log` |

Cada ejecución genera su propia carpeta, por lo que no se sobrescriben los resultados anteriores.

### Resumen estadístico

`resumen_estadistico.csv` resume los viajes que cumplieron los filtros, con una fila por dato en el formato `categoria,clave,valor`: total de viajes, porcentaje por género (`H` corresponde a `M` en el CSV original, `M` a `F` y `Otros` al resto), duración promedio, retiros por hora del día y retiros y arribos por estación (de mayor a menor). Ejemplo:

```csv
categoria,clave,valor
general,total_viajes,4
genero,porcentaje_H,50.00
duracion,promedio_minutos,20.15
retiros_por_hora,07,1
retiros_por_estacion,027,1
```
