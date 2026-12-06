"""Genera el mapa (HTML y KML) de las 10 estaciones con mas retiros y arribos.
Uso:  python generar_mapa.py [ruta_a_resumen_estadistico.csv]
"""
import csv, html, json, sys
from pathlib import Path

AQUI = Path(__file__).resolve().parent
RESUMEN = Path(sys.argv[1]) if len(sys.argv) > 1 else (
    AQUI.parent / "Código" / "SistemaEcobici" / "Datos" / "Resultados_2026" / "resumen_estadistico.csv")
TITULO = "Ecobici CDMX 2026 (ene-nov): 10 estaciones con más retiros y 10 con más arribos"

# Codigo: (nombre, latitud, longitud). Fuente: feed GBFS de Ecobici
# https://gbfs.mex.lyftbikes.com/gbfs/en/station_information.json (consultado el 5-dic-2026)
ESTACIONES = {
    "271-272": ("Jesús García - Carlos J. Meneses", 19.443684, -99.152465),
    "548": ("Dr. Mariano Azuela - José Antonio Alzate", 19.447029, -99.154311),
    "027": ("Reforma - Havre", 19.42916, -99.162703),
    "208": ("Hesíodo - Lamartine", 19.434182, -99.189835),
    "064": ("Sonora - Ámsterdam", 19.412967, -99.166925),
    "038": ("Cozumel - Puebla", 19.420862, -99.17145),
    "555": ("Ribera de San Cosme - Insurgentes Centro", 19.44022, -99.156168),
    "237-238": ("Andrés Bello - George Eliot", 19.426744, -99.193986),
    "194": ("Circuito Mahatma Gandhi - Reforma", 19.424282, -99.180334),
    "014": ("Reforma - Río de Plata", 19.42454, -99.173247),
    "043": ("Revillagigedo - Juárez", 19.435137, -99.146076),
    "266-267": ("Jesús García - Carlos J. Meneses", 19.444031, -99.152187),
}


def top10(categoria):
    """Devuelve {codigo: (lugar, viajes)} con las 10 estaciones de mas viajes."""
    with open(RESUMEN, encoding="utf-8-sig", newline="") as f:
        filas = [(r["clave"], int(r["valor"])) for r in csv.DictReader(f) if r["categoria"] == categoria]
    filas.sort(key=lambda x: x[1], reverse=True)
    return {c: (i, n) for i, (c, n) in enumerate(filas[:10], 1)}


retiros = top10("retiros_por_estacion")
arribos = top10("arribos_por_estacion")

faltan = (retiros.keys() | arribos.keys()) - ESTACIONES.keys()
if faltan:
    sys.exit("Faltan coordenadas en ESTACIONES para: " + ", ".join(sorted(faltan)))

datos = []
for c in list(retiros) + [c for c in arribos if c not in retiros]:
    nombre, lat, lon = ESTACIONES[c]
    r, a = retiros.get(c), arribos.get(c)
    tipo = "ambas" if r and a else "retiro" if r else "arribo"
    txt = []
    if r:
        txt.append(f"Retiro: #{r[0]} ({r[1]:,} viajes)")
    if a:
        txt.append(f"Arribo: #{a[0]} ({a[1]:,} viajes)")
    datos.append(dict(c=c, n=nombre, lat=lat, lon=lon, t=tipo, r=r, a=a, txt=txt))

PLANTILLA = r'''<!DOCTYPE html><html lang="es"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<title>Mapa Ecobici 2026</title>
<link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.9.4/leaflet.min.css">
<script src="https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.9.4/leaflet.min.js"></script>
<style>body{margin:0;font-family:Arial,sans-serif;display:flex;flex-direction:column;height:100vh}h1{font-size:17px;margin:10px}#c{flex:1;display:flex;min-height:0}#m{flex:1}#p{width:330px;overflow:auto;padding:0 12px;font-size:12px}li{margin:3px 0}.k{display:inline-block;width:11px;height:11px;border-radius:50%;margin:0 4px 0 10px}@media(max-width:700px){#c{flex-direction:column}#p{width:auto;height:40%}}</style></head><body>
<h1>__T__</h1><div><span class="k" style="background:#7b2d8e"></span>Top 10 en ambas<span class="k" style="background:#1565c0"></span>Solo retiro<span class="k" style="background:#e65100"></span>Solo arribo &nbsp;(etiqueta: R = lugar en retiros, A = lugar en arribos)</div>
<div id="c"><div id="m"></div><div id="p"><h3>Retiros</h3><ol id="lr"></ol><h3>Arribos</h3><ol id="la"></ol></div></div>
<script>
const D=__D__;
const col={ambas:"#7b2d8e",retiro:"#1565c0",arribo:"#e65100"};
const map=L.map("m");
const esri=n=>L.tileLayer("https://server.arcgisonline.com/ArcGIS/rest/services/"+n+"/MapServer/tile/{z}/{y}/{x}",{attribution:"Tiles &copy; Esri",maxZoom:19});
const calles=esri("World_Street_Map").addTo(map);
L.control.layers({"Calles":calles,"Gris":esri("Canvas/World_Light_Gray_Base"),"Satélite":esri("World_Imagery")}).addTo(map);
const mk={};
D.forEach(s=>{const et=[s.r?"R"+s.r[0]:"",s.a?"A"+s.a[0]:""].filter(Boolean).join(" ");
mk[s.c]=L.circleMarker([s.lat,s.lon],{radius:10,color:"#fff",weight:2,fillColor:col[s.t],fillOpacity:.95}).addTo(map)
.bindPopup("<b>"+s.c+" "+s.n+"</b><br>"+s.txt.join("<br>"))
.bindTooltip(et,{permanent:true,direction:s.c=="266-267"?"right":s.c=="271-272"?"left":"top"});});
map.fitBounds(D.map(s=>[s.lat,s.lon]),{padding:[40,40]});
[["r","lr"],["a","la"]].forEach(([k,id])=>D.filter(s=>s[k]).sort((x,y)=>x[k][0]-y[k][0]).forEach(s=>{const li=document.createElement("li");li.innerHTML="<a href='#'>"+s.c+" "+s.n+"</a>: "+s[k][1].toLocaleString("es-MX");li.onclick=e=>{e.preventDefault();map.setView([s.lat,s.lon],16);mk[s.c].openPopup()};document.getElementById(id).appendChild(li)}));
</script></body></html>'''

pagina = PLANTILLA.replace("__T__", TITULO).replace("__D__", json.dumps(datos, ensure_ascii=False))
(AQUI / "mapa_ecobici_2026.html").write_text(pagina, encoding="utf-8")

# KML para Google My Maps (colores en formato aabbggrr; coordenadas longitud,latitud)
colores = {"ambas": "ff8e2d7b", "retiro": "ffc06515", "arribo": "ff0051e6"}
kml = ['<?xml version="1.0" encoding="UTF-8"?>',
       '<kml xmlns="http://www.opengis.net/kml/2.2"><Document>', f"<name>{TITULO}</name>"]
for tipo, color in colores.items():
    kml.append(f'<Style id="{tipo}"><IconStyle><color>{color}</color><Icon>'
               '<href>http://maps.google.com/mapfiles/kml/paddle/wht-blank.png</href></Icon></IconStyle></Style>')
for d in datos:
    kml.append(f'<Placemark><name>{d["c"]} {html.escape(d["n"])}</name>'
               f'<description>{" | ".join(d["txt"])}</description><styleUrl>#{d["t"]}</styleUrl>'
               f'<Point><coordinates>{d["lon"]},{d["lat"]},0</coordinates></Point></Placemark>')
kml.append("</Document></kml>")
(AQUI / "estaciones_top_2026.kml").write_text("\n".join(kml), encoding="utf-8")
print(f"Listo: {len(datos)} estaciones")
