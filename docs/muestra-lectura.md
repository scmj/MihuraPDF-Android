# Variación de la temperatura en una cámara de ensayo

*Muestra tipográfica con datos ficticios.*

## Un mismo promedio para dos comportamientos distintos

Durante la primera hora del ensayo se registró la temperatura del aire en cuatro puntos de la cámara. Dos sondas se colocaron junto a la puerta y las otras dos, en la pared del fondo. La distancia al suelo era la misma en los cuatro casos. Cada vez que se abría la puerta para retirar una bandeja, las dos sondas más próximas acusaban el cambio antes que las del fondo.

Al resumir los datos por horas se perdía un detalle. En la sonda situada junto a la bisagra, la temperatura subía deprisa y tardaba en volver al valor de partida. En el extremo opuesto, la subida apenas se distinguía de la oscilación habitual del aparato. Las medias de ambos registros diferían en menos de una décima de grado.

### Cómo se calculó la diferencia

Para cada sonda se tomó como referencia la última lectura anterior a la apertura. La tabla recoge el cambio observado cinco minutos después de cerrar la puerta. El signo indica si en ese momento la temperatura seguía por encima del valor de referencia o había caído por debajo de él. [Nota 1](#nota-1)

**Tabla 1.** Temperaturas antes de abrir la puerta y cinco minutos después del cierre.

| Sonda | Posición | Inicial (°C) | Final (°C) | ΔT (°C) |
| :--- | :--- | ---: | ---: | ---: |
| A1 | Puerta, bisagra | 19,80 | 20,16 | +0,36 |
| A2 | Puerta, tirador | 19,91 | 19,83 | −0,08 |
| B1 | Fondo, izquierda | 20,04 | 20,01 | −0,03 |
| B2 | Fondo, derecha | 19,96 | 20,00 | +0,04 |

Las dos sondas de la puerta dan resultados de signo contrario. Si se hubiera instalado una sola junto al tirador, la lectura de los cinco minutos habría bastado para dar por terminada la recuperación térmica de la cámara.

### Registro de incidencias

1. La bandeja del segundo estante rozó el marco de la puerta. Hubo que volver a introducirla antes de poder sacarla.
2. El operador anotó «cierre incompleto» y repitió la medición. La repetición se guardó aparte con el identificador `camara_02/serie_014/puerta_bisagra/repeticion_0002.csv`.

### Nota 1

Se usó la hora de cierre registrada por el sensor de la puerta. El reloj del operador adelantaba 12 s. En los cálculos se conservaron los valores sin redondear.

[Volver al cálculo de la diferencia](#cómo-se-calculó-la-diferencia)
