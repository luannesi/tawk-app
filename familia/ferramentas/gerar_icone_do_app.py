#!/usr/bin/env python3
"""Gera o ícone de abertura de um app da família (docs/adr/familia/0011).

Uso: python3 familia/ferramentas/gerar_icone_do_app.py klip app/src/main/res

Todos seguem a mesma regra: símbolo do Lucide, uma só cor, mesmo traço e mesmo tamanho, sobre fundo preto.
"""
import pathlib
import sys

FUNDO, TRACO, ESPESSURA = "#0B0B0B", "#D9D9D6", 1.9
SIMBOLOS = {
    "klip": ("bookmark", ["M17 3a2 2 0 0 1 2 2v15a1 1 0 0 1-1.496.868l-4.512-2.578a2 2 0 0 0-1.984 0l-4.512 2.578A1 1 0 0 1 5 20V5a2 2 0 0 1 2-2z"]),
    "nyte": ("moon", ["M20.985 12.486a9 9 0 1 1-9.473-9.472c.405-.022.617.46.402.803a6 6 0 0 0 8.268 8.268c.344-.215.825-.004.803.401"]),
    "lyst": ("list", ["M3 5h.01", "M3 12h.01", "M3 19h.01", "M8 5h13", "M8 12h13", "M8 19h13"]),
    "tawk": ("audio-lines", ["M2 10v3", "M6 6v11", "M10 3v18", "M14 8v7", "M18 5v13", "M22 10v3"]),
    "skan": ("scan", ["M3 7V5a2 2 0 0 1 2-2h2", "M17 3h2a2 2 0 0 1 2 2v2", "M21 17v2a2 2 0 0 1-2 2h-2", "M7 21H5a2 2 0 0 1-2-2v-2"]),
}


def vetor(caminhos, cor):
    """Símbolo de 24 em um quadro de 108, dentro da área que o Android nunca corta."""
    linhas = "\n".join(
        f'        <path android:pathData="{c}" android:strokeColor="{cor}" android:strokeWidth="{ESPESSURA}"\n'
        f'            android:strokeLineCap="round" android:strokeLineJoin="round" />' for c in caminhos)
    return f'''<?xml version="1.0" encoding="utf-8"?>
<!-- Gerado por familia/ferramentas/gerar_icone_do_app.py. -->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="108dp"
    android:height="108dp"
    android:viewportWidth="108"
    android:viewportHeight="108">
    <group android:translateX="36" android:translateY="36" android:scaleX="1.5" android:scaleY="1.5">
{linhas}
    </group>
</vector>
'''


def main():
    app, res = sys.argv[1], pathlib.Path(sys.argv[2])
    caminhos = SIMBOLOS[app][1]
    arquivos = {
        "drawable/ic_launcher_foreground.xml": vetor(caminhos, TRACO),
        "drawable/ic_launcher_monochrome.xml": vetor(caminhos, "#FFFFFFFF"),
        "mipmap-anydpi/ic_launcher.xml": '''<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@color/icon_bg" />
    <foreground android:drawable="@drawable/ic_launcher_foreground" />
    <monochrome android:drawable="@drawable/ic_launcher_monochrome" />
</adaptive-icon>
''',
    }
    for nome, texto in arquivos.items():
        destino = res / nome
        destino.parent.mkdir(parents=True, exist_ok=True)
        destino.write_text(texto, encoding="utf8")
    print(f"Ícone do {app} em {res}. A cor icon_bg deve ser {FUNDO}.")


if __name__ == "__main__":
    main()
