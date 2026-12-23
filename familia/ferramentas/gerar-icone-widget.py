#!/usr/bin/env python3
"""Gera o desenho de um widget de um toque (docs/adr/familia/0013).

Uso: python3 familia/ferramentas/gerar-icone-widget.py package/icons/camera.svg app/src/main/res/drawable/widget_scan.xml

Símbolo do Lucide em linha, uma só cor, sobre o fundo preto de todos os ícones da família.
"""
import pathlib
import sys
import xml.etree.ElementTree as ET


def caminho(e):
    a, tag = {k: v for k, v in e.attrib.items()}, e.tag.split("}")[-1]
    n = lambda k: float(a.get(k, 0))
    if tag == "path":
        return a["d"]
    if tag == "line":
        return f"M{a['x1']} {a['y1']}L{a['x2']} {a['y2']}"
    if tag == "circle":
        r = n("r")
        return f"M{n('cx') - r:g} {n('cy'):g}a{r:g} {r:g} 0 1 0 {2 * r:g} 0a{r:g} {r:g} 0 1 0 {-2 * r:g} 0Z"
    if tag == "rect":
        x, y, l, h, r = n("x"), n("y"), n("width"), n("height"), n("rx")
        return (f"M{x + r:g} {y:g}h{l - 2 * r:g}a{r:g} {r:g} 0 0 1 {r:g} {r:g}v{h - 2 * r:g}a{r:g} {r:g} 0 0 1 {-r:g} {r:g}"
                f"h{-(l - 2 * r):g}a{r:g} {r:g} 0 0 1 {-r:g} {-r:g}v{-(h - 2 * r):g}a{r:g} {r:g} 0 0 1 {r:g} {-r:g}Z")
    raise SystemExit(f"forma sem suporte: {tag}")


origem, destino = map(pathlib.Path, sys.argv[1:3])
linhas = "\n".join(f'''        <path
            android:pathData="{caminho(e)}"
            android:strokeColor="#D9D9D6"
            android:strokeWidth="1.9"
            android:strokeLineCap="round"
            android:strokeLineJoin="round" />''' for e in ET.parse(origem).getroot())
destino.parent.mkdir(parents=True, exist_ok=True)
destino.write_text(f'''<?xml version="1.0" encoding="utf-8"?>
<!-- {origem.stem} do Lucide. Gerado por familia/ferramentas/gerar-icone-widget.py. -->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="100dp"
    android:height="100dp"
    android:viewportWidth="100"
    android:viewportHeight="100">
    <path
        android:fillColor="#0B0B0B"
        android:pathData="M22 0h56a22 22 0 0 1 22 22v56a22 22 0 0 1-22 22h-56a22 22 0 0 1-22-22v-56a22 22 0 0 1 22-22Z" />
    <group android:scaleX="2.083" android:scaleY="2.083" android:translateX="25" android:translateY="25">
{linhas}
    </group>
</vector>
''')
print(destino)
