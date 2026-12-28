"""Generate the shared MihuraGate notice. Requires ReportLab."""
from pathlib import Path

from reportlab.lib.pagesizes import A4
from reportlab.pdfgen.canvas import Canvas

target = Path(__file__).resolve().parents[1] / "app/src/main/assets/burofax.pdf"
c = Canvas(str(target), pagesize=A4, invariant=True, lang="es-ES")
c.setTitle("MihuraGate · Reclamación colectiva")
c.setAuthor("Plataforma de Afectados por el Ya Casi Está")
ink, accent, grey = "#1C2023", "#8B342B", "#484F53"
left, body, right = 54, 162, 540
leading = 17


def baseline(row):
    return A4[1] - 58 - row * leading


def write(row, text, x=body, font="Times-Roman", size=13, color=ink,
          end=right, tracking=0, align_right=False):
    for i, line in enumerate(text.splitlines()):
        width = c.stringWidth(line, font, size) + tracking * (len(line) - 1)
        assert width <= end - x, (line, width)
        t = c.beginText(end - width if align_right else x, baseline(row + i))
        t.setFont(font, size)
        t.setCharSpace(tracking)
        t.setFillColor(color)
        t.textOut(line)
        t.setCharSpace(0)
        c.drawText(t)


def label(row, text):
    write(row, text, left, "Helvetica-Bold", 8, accent, body - 20, .7)


def rule(row, x=left, weight=.45):
    c.setLineWidth(weight)
    c.setStrokeColor(grey)
    c.line(x, baseline(row), right, baseline(row))


write(0, "MIHURAGATE", left, "Helvetica-Bold", 10, accent, tracking=1)
write(0, "Expediente 28/12 · 28 de diciembre de 2026",
      font="Helvetica", size=10, align_right=True)
rule(.75, weight=.8)
label(3, "BUROFAX")
write(3, "Reclamación colectiva", font="Times-Bold", size=34)
label(5, "REMITENTE")
write(5, "Plataforma de Afectados por el «Ya Casi Está»")
label(6.5, "DESTINATARIO")
write(6.5, "D. Mihura")
rule(7.5)

write(9.5, "Muy señor nuestro:")
write(11, "Uno de los firmantes le dijo ayer a su padre que no se instalara\n"
          "nada para abrir el billete de tren, que hoy salía su lector.")
write(13.5, "Esta mañana le ha mandado el enlace.")
write(15, "El padre ha llamado dos veces. De la segunda llamada se deja\n"
          "constancia literal a petición suya.")
write(17.5, "«Que lo de inocente ya lo he entendido. Que cómo abro\n"
            "el billete, que estoy en el andén».")
write(20, "Le rogamos que, en lo sucesivo, cuando le falte poco para sacar\n"
            "el lector, se aguante ese poco y lo saque.")

label(23, "LIQUIDACIÓN")
write(23, "Por afectado", font="Times-Bold")
for row, item, amount in [
    (24.5, "Por la expectativa frustrada", "28,00"),
    (26, "Por cabezón", "0,12"),
    (27.5, "Total", "28,12"),
]:
    total = row == 27.5
    write(row, item, font="Times-Bold" if total else "Times-Roman", end=440)
    write(row, amount + " €", font="Helvetica-Bold" if total else "Helvetica",
          size=12, align_right=True)
rule(26.5, body)
write(29.5, "Daremos la deuda por saldada en cuanto publique el lector.\n"
          "Si antes anuncia que va a publicarlo, serán otros 28,12 €.")
write(32, "Atentamente,")
write(33.5, "La Plataforma", font="Times-Italic")

rule(36)
label(37.5, "ENTREGA")
write(37.5, "Al no admitir su lector documentos ajenos a la aplicación,\n"
            "hemos tenido que modificar el código fuente para hacerle\n"
            "llegar este escrito.")
write(41, "El merge servirá de acuse de recibo.", font="Times-Italic")
rule(42.5)
write(43.5, "Burofax ficticio · Sin envío ni efectos legales", left, "Helvetica", 10, grey)
write(43.5, "1 / 1", font="Helvetica", size=10, color=grey, align_right=True)
c.save()
