#!/usr/bin/env python3
"""Gera AppIcons.kt a partir do Lucide (https://lucide.dev, licença ISC; veja third-party-licenses.md).

Uso:
    npm pack lucide-static && tar xzf lucide-static-*.tgz
    python3 familia/ferramentas/gerar-icones.py package/icons

Para usar um ícone novo, acrescente o nome em ICONES (nome do Lucide = quando usar) e gere de novo.
"""
import pathlib
import sys
import xml.etree.ElementTree as ET

ICONES = {
    # Navegação e ações comuns: o mesmo ícone para a mesma ação em todos os apps.
    "arrow-left": "voltar", "check": "selecionado ou concluído", "chevron-down": "expandir",
    "chevron-right": "abrir", "chevron-up": "recolher", "circle-question-mark": "ajuda", "copy": "copiar",
    "clipboard-paste": "colar", "download": "importar ou baixar", "ellipsis-vertical": "mais opções",
    "external-link": "abrir fora do app", "info": "informação", "link": "link", "list-filter": "filtrar",
    "list": "listas", "list-checks": "selecionar várias", "lock": "privacidade", "minus": "diminuir", "pencil": "editar", "plus": "adicionar",
    "refresh-cw": "sincronizar", "search": "buscar", "send": "enviar", "settings": "ajustes",
    "share-2": "compartilhar", "star": "favorito", "tag": "etiqueta", "trash-2": "excluir",
    "triangle-alert": "atenção", "undo-2": "desfazer", "x": "fechar ou remover", "folder": "pasta",
    "history": "recentes", "timer": "desligar sozinho", "tag": "etiquetas", "scan-text": "texto de uma imagem", "flag": "momento importante", "cloud": "nuvem", "arrow-up-down": "ordenar", "eraser": "limpar",
    # Conteúdo
    "image": "imagem", "text": "texto", "mic": "voz", "square": "parar", "sparkles": "IA",
    "calendar": "calendário", "users": "participantes", "file-text": "documento ou PDF",
    # Lyst: tipos de lista
    "croissant": "padaria", "flame": "churrasco", "gift": "presentes", "house": "casa",
    "paw-print": "animais", "pill": "farmácia", "shopping-cart": "mercado", "spray-can": "limpeza",
    # Nyte
    "moon": "noite e início", "clock": "agenda", "palette": "perfis", "layout-grid": "apps",
    "locate-fixed": "localização",
    # Skan
    "camera": "fotografar", "scan": "detectar bordas", "crop": "ajustar cantos", "rotate-cw": "girar",
    "printer": "imprimir", "zap": "luz ligada", "zap-off": "luz desligada", "images": "galeria",
    "layers": "vários itens", "contrast": "filtro",
}
NS = "{http://www.w3.org/2000/svg}"


def num(v):
    return f"{float(v):.3f}".rstrip("0").rstrip(".")


def caminho(e):
    """Converte cada forma do SVG em dados de caminho."""
    g = lambda k, d=0: float(e.get(k, d))
    t = e.tag.replace(NS, "")
    if t == "path":
        d = e.get("d")
        return "M0 0" + d if d[0] == "m" else d  # um "m" inicial é relativo à origem, não à forma anterior
    if t == "line":
        return f"M{num(g('x1'))} {num(g('y1'))}L{num(g('x2'))} {num(g('y2'))}"
    if t in ("circle", "ellipse"):
        rx, ry = (g("r"), g("r")) if t == "circle" else (g("rx"), g("ry"))
        x, y = g("cx"), g("cy")
        a = f"a{num(rx)} {num(ry)} 0 1 0"
        return f"M{num(x - rx)} {num(y)}{a} {num(2 * rx)} 0{a} {num(-2 * rx)} 0Z"
    if t == "rect":
        x, y, w, h = g("x"), g("y"), g("width"), g("height")
        r = g("rx", e.get("ry", 0))
        if not r:
            return f"M{num(x)} {num(y)}h{num(w)}v{num(h)}h{num(-w)}Z"
        a = f"a{num(r)} {num(r)} 0 0 1"
        return (f"M{num(x + r)} {num(y)}h{num(w - 2 * r)}{a} {num(r)} {num(r)}v{num(h - 2 * r)}{a} {num(-r)} {num(r)}"
                f"h{num(2 * r - w)}{a} {num(-r)} {num(-r)}v{num(2 * r - h)}{a} {num(r)} {num(-r)}Z")
    if t in ("polyline", "polygon"):
        p = e.get("points").replace(",", " ").split()
        return "M" + "L".join(f"{p[i]} {p[i + 1]}" for i in range(0, len(p), 2)) + ("Z" if t == "polygon" else "")
    raise SystemExit(f"forma não prevista: {t}")


def main():
    origem = pathlib.Path(sys.argv[1])
    destino = pathlib.Path(__file__).parent.parent / "src/main/kotlin/br/luan/familia/AppIcons.kt"
    linhas = []
    for nome, uso in sorted(ICONES.items()):
        formas = [caminho(e) for e in ET.parse(origem / f"{nome}.svg").getroot()]
        prop = "".join(p.capitalize() for p in nome.split("-"))
        linhas.append(f"    /** {uso[0].upper()}{uso[1:]}. */")
        linhas.append(f'    val {prop}: ImageVector by lazy {{ line("{" ".join(formas)}") }}')
    destino.write_text(CABECALHO + "\n\n".join("\n".join(linhas[i:i + 2]) for i in range(0, len(linhas), 2)) + RODAPE,
                       encoding="utf8")
    print(f"{len(ICONES)} ícones em {destino}")


CABECALHO = '''@file:Suppress("ktlint:standard:max-line-length")

package br.luan.familia

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/**
 * Únicos ícones de interface da família: Lucide em linha, traço 1,5 (docs/adr/family/0005).
 * Arquivo gerado por familia/ferramentas/gerar-icones.py. Não edite à mão.
 */
object AppIcons {
'''
RODAPE = '''

    private fun line(path: String): ImageVector =
        ImageVector
            .Builder(defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = addPathNodes(path),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ).build()
}
'''

if __name__ == "__main__":
    main()
