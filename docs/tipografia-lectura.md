# Leer documentos técnicos en Android a partir de John Kane

Al abrir una tabla en una pantalla grande interesa ver más columnas. Al abrir un artículo en esa misma pantalla, rara vez interesa que cada línea tenga el doble de palabras. Conviene dar al texto y a las figuras dos límites de ancho distintos.

Esta guía se aplica a la **vista de lectura** cuando el documento se recompone a partir de texto e imágenes, por ejemplo desde Markdown. La página del PDF conserva su composición y sirve para cotejar una cita, una fórmula o el orden de las columnas.

## Por qué John Kane

La verdad es que siempre me ha gustado su [*Manual de tipografía*](https://editorialgg.com/manual-de-tipografia-libro-1997.html) (2.ª ed., Gustavo Gili, 2012), porque es el resultado de los años de enseñanza del oficio: práctico, intuitivo y muy efectivo. Una de sus aportaciones más útiles en mi opinión es que te enseña a mirar los blancos de la página, a tenerlos en cuenta y aprovecharlos para estructurar la información optimizando lo que tu cerebro percibe sin tener que procesar deliberadamente cada elemento.

Esta guía toma de Kane los criterios para elegir y combinar tipos, ajustar la medida y el interlineado, y ordenar la página mediante el espacio. **La adaptación a Android es mía.** Los tamaños en *sp*, la disposición de la consulta de IA y los ejercicios de la comparativa son propuestas para probar esos principios en una pantalla que cambia de tamaño.

## El mismo pasaje, en dos composiciones

![En A la prosa y la tabla comparten ancho. En B el párrafo se acorta, el subtítulo se acerca al texto que presenta y la tabla conserva todo el ancho.](comparativa.png)

Para probarlo, descarga [la comparativa](comparativa.html) y abre el archivo HTML en un navegador. Funciona sin conexión. Ambas versiones son ejemplos construidos con un fragmento de la [misma muestra](muestra-lectura.md). Ninguna reproduce la interfaz de MihuraPDF.

1. Selecciona **Solo ancho de línea**. Lee el primer párrafo en A y B. Fíjate en el recorrido que haces para encontrar el comienzo del renglón siguiente. Observa si acortar la línea compensa tener que desplazarte más para leer el artículo.
2. Prueba **Solo títulos**. Sin leer el texto, decide a qué párrafo pertenece «Cómo se calculó la diferencia». El tamaño y el peso del subtítulo se mantienen. Solo cambia el blanco que tiene encima y debajo.
3. En **Solo tabla**, localiza la sonda que perdió ocho centésimas. Recorre la fila hasta el nombre de la posición y vuelve a la cifra. Comprueba qué te ayuda a seguirla y si algún filete sobra.

En la captura de escritorio, con Source Serif 4 a 17 px, la mediana pasa de 79,5 a 54 caracteres por línea. Se cuentan los dos primeros párrafos, excluidos sus últimos renglones. El resultado depende del ancho y de la fuente. El navegador usa píxeles CSS y las medidas de la guía para Android se expresan en *sp* y *dp*. No hay una conversión directa entre ambos ensayos.

## 1. Empezar por un párrafo

Coge un párrafo largo de un artículo que estés leyendo y deja los títulos para después. Yo ajustaría tres cosas, por este orden.

- **Ancho.** Kane propone entre 35 y 65 caracteres por línea, espacios incluidos. En una tableta empezaría por 55–65. En el móvil, si caben menos, respeta el tamaño de letra que haya elegido el lector.
- **Interlineado.** Prueba 16/22 y 16/24 *sp* sin cambiar el ancho. Si te pierdes al volver al margen izquierdo, acorta primero el renglón. Si ves franjas blancas entre las líneas, cierra un poco el interlineado.
- **Blancos.** Alinea a la izquierda y prueba a dejar media línea entre párrafos. Si prefieres la sangría, quita ese espacio.

Un truco para apreciar el **color tipográfico**. Entrecierra los ojos hasta que dejes de leer. Enseguida verás dónde se amontonan las negritas o se abren huecos entre palabras.

## 2. Dejar sitio a la tabla y a la consulta

Si en 480 dp ya te caben unas 60 letras y espacios, ¿para qué estirar el párrafo hasta los 760 dp que tienes libres? Céntralo y deja que la tabla aproveche los 760. Al cambiar de fuente o de tamaño, vuelve a medir.

![Con la consulta abierta, ambas columnas tienen la misma medida. El resaltado identifica la cita.](consulta.png)

Con la consulta abierta, las dos versiones se quedan en 50 caracteres por línea. Ahora se aprecia especialmente bien el interlineado.

- Guarda el bloque y la posición del carácter que estabas leyendo. Al cerrar el panel, devuelve la frase a la misma altura. El porcentaje de desplazamiento deja de ser fiable en cuanto cambia el ancho.
- Resalta la cita sin cambiar su peso ni su tamaño. Si la respuesta se alarga, que se desplace solo la conversación.

## 3. Dar aire a los títulos

Antes de subir el cuerpo de un subtítulo, acércalo al párrafo que presenta. Prueba **Solo títulos** en la comparativa.

| Elemento | Cuerpo/interlineado en *sp* | Primer ajuste |
| --- | ---: | --- |
| Título | 26/32 | Reservarlo para el comienzo del artículo |
| Sección | 21/28 | Línea y media de blanco antes y media después |
| Subsección | 16/24 | Negrita, al mismo cuerpo que el texto |
| Texto | 16/24 | Redonda, con cursiva para el énfasis |
| Nota | 14/20 | Si ocupa varios párrafos, probar el cuerpo del texto |

## 4. Cambiar de familia

![Source Serif 4 e IBM Plex Sans a 17 px en una columna de 476 px.](familias.png)

En **Solo familia**, fíjate en dónde acaba el primer renglón. Con el mismo cuerpo, ancho e interlineado, la mediana pasa de **54 caracteres con Source Serif 4 a 60 con IBM Plex Sans**.

Deja fija una columna y cambia la otra. Con Literata, compara la altura de la *e* y el hueco de la *a* en «temperatura». Con Atkinson Hyperlegible Next, baja el cuerpo y mira si distingues bien las letras de «inicial». La tabla mantiene IBM Plex Sans como referencia.

## 5. Al pasar del PDF a Markdown

| Elemento | Qué comprobaría |
| --- | --- |
| Dos columnas | Que el final de la primera enlace con el principio de la segunda sin colar la cabecera de página. |
| Tabla | Cifras tabulares alineadas por la coma decimal. Si hay que desplazar la tabla, dejar visible el identificador de fila. |
| Figura | Que el pie quede más cerca de su imagen que del párrafo siguiente. |
| Nota | Que al volver de la nota sigas en la línea donde la abriste. |
| Fórmula o código | Conservar signos, índices y espacios. Si no cabe, desplazar solo ese bloque. |

Si hay dudas con una cifra o una fórmula, viene bien poder cotejar el recorte original sin perder el sitio.

## 6. Una prueba rápida

Abre la [muestra](muestra-lectura.md) y cambia una sola cosa por vez.

- [ ] Prueba con 360 y 840 dp de ancho. Amplía la letra al 200 % si el dispositivo lo permite. ¿Se corta algo?
- [ ] Busca las dos diferencias negativas. ¿Puedes seguir la fila de A2 (−0,08 °C) y la de B1 (−0,03 °C) sin confundirte?
- [ ] Selecciona una frase, abre la consulta y vuelve. ¿Has tenido que buscar la frase?

En Android, usa *sp* para el cuerpo y el interlineado y *dp* para los márgenes. Desde Android 14 [el escalado puede ser no lineal](https://developer.android.com/about/versions/14/features#non-linear-font-scaling). Revisa también el [contraste del texto](https://www.w3.org/WAI/WCAG22/Understanding/contrast-minimum.html) en modo claro, oscuro y sobre los resaltados.
