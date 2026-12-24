@file:Suppress("ktlint:standard:max-line-length")

package br.luan.familia

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/**
 * Únicos ícones de interface da família: Lucide em linha, traço 1,5 (docs/adr/familia/0005).
 * Arquivo gerado por familia/ferramentas/gerar-icones.py. Não edite à mão.
 */
object AppIcons {
    /** Voltar. */
    val ArrowLeft: ImageVector by lazy { line("M0 0m12 19-7-7 7-7 M19 12H5") }

    /** Ordenar. */
    val ArrowUpDown: ImageVector by lazy { line("M0 0m21 16-4 4-4-4 M17 20V4 M0 0m3 8 4-4 4 4 M7 4v16") }

    /** Calendário. */
    val Calendar: ImageVector by lazy {
        line("M8 2v3 M16 2v3 M5 3h14a2 2 0 0 1 2 2v14a2 2 0 0 1 -2 2h-14a2 2 0 0 1 -2 -2v-14a2 2 0 0 1 2 -2Z M3 9h18")
    }

    /** Fotografar. */
    val Camera: ImageVector by lazy {
        line(
            "M13.997 4a2 2 0 0 1 1.76 1.05l.486.9A2 2 0 0 0 18.003 7H20a2 2 0 0 1 2 2v9a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V9a2 2 0 0 1 2-2h1.997a2 2 0 0 0 1.759-1.048l.489-.904A2 2 0 0 1 10.004 4z M9 13a3 3 0 1 0 6 0a3 3 0 1 0 -6 0Z",
        )
    }

    /** Selecionado ou concluído. */
    val Check: ImageVector by lazy { line("M20 6 9 17l-5-5") }

    /** Expandir. */
    val ChevronDown: ImageVector by lazy { line("M0 0m6 9 6 6 6-6") }

    /** Abrir. */
    val ChevronRight: ImageVector by lazy { line("M0 0m9 18 6-6-6-6") }

    /** Recolher. */
    val ChevronUp: ImageVector by lazy { line("M0 0m18 15-6-6-6 6") }

    /** Ajuda. */
    val CircleQuestionMark: ImageVector by lazy {
        line("M2 12a10 10 0 1 0 20 0a10 10 0 1 0 -20 0Z M9 9.5a3 2.5 0 0 1 6 0c0 2-2 2-3 3.5 M12 17h.01")
    }

    /** Colar. */
    val ClipboardPaste: ImageVector by lazy {
        line(
            "M12 14h8 M16 4h2a2 2 0 0 1 2 2v2.37 M0 0m17 17 3-3-3-3 M8 4H6a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2v-.37 M9 2h6a1 1 0 0 1 1 1v2a1 1 0 0 1 -1 1h-6a1 1 0 0 1 -1 -1v-2a1 1 0 0 1 1 -1Z",
        )
    }

    /** Agenda. */
    val Clock: ImageVector by lazy { line("M2 12a10 10 0 1 0 20 0a10 10 0 1 0 -20 0Z M12 6v6l4 2") }

    /** Nuvem. */
    val Cloud: ImageVector by lazy { line("M17.5 19H9a7 7 0 1 1 6.71-9h1.79a4.5 4.5 0 1 1 0 9") }

    /** Filtro. */
    val Contrast: ImageVector by lazy { line("M2 12a10 10 0 1 0 20 0a10 10 0 1 0 -20 0Z M12 18a6 6 0 0 0 0-12z") }

    /** Copiar. */
    val Copy: ImageVector by lazy {
        line(
            "M10 8h10a2 2 0 0 1 2 2v10a2 2 0 0 1 -2 2h-10a2 2 0 0 1 -2 -2v-10a2 2 0 0 1 2 -2Z M4 16c-1.1 0-2-.9-2-2V4c0-1.1.9-2 2-2h10c1.1 0 2 .9 2 2",
        )
    }

    /** Padaria. */
    val Croissant: ImageVector by lazy {
        line(
            "M10.2 18H4.774a1.5 1.5 0 0 1-1.352-.97 11 11 0 0 1 .132-6.487 M18 10.2V4.774a1.5 1.5 0 0 0-.97-1.352 11 11 0 0 0-6.486.132 M18 5a4 3 0 0 1 4 3 2 2 0 0 1-2 2 10 10 0 0 0-5.139 1.42 M5 18a3 4 0 0 0 3 4 2 2 0 0 0 2-2 10 10 0 0 1 1.42-5.14 M8.709 2.554a10 10 0 0 0-6.155 6.155 1.5 1.5 0 0 0 .676 1.626l9.807 5.42a2 2 0 0 0 2.718-2.718l-5.42-9.807a1.5 1.5 0 0 0-1.626-.676",
        )
    }

    /** Ajustar cantos. */
    val Crop: ImageVector by lazy { line("M6 2v14a2 2 0 0 0 2 2h14 M18 22V8a2 2 0 0 0-2-2H2") }

    /** Importar ou baixar. */
    val Download: ImageVector by lazy { line("M12 15V3 M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4 M0 0m7 10 5 5 5-5") }

    /** Mais opções. */
    val EllipsisVertical: ImageVector by lazy {
        line("M11 12a1 1 0 1 0 2 0a1 1 0 1 0 -2 0Z M11 5a1 1 0 1 0 2 0a1 1 0 1 0 -2 0Z M11 19a1 1 0 1 0 2 0a1 1 0 1 0 -2 0Z")
    }

    /** Limpar. */
    val Eraser: ImageVector by lazy {
        line(
            "M21 21H8a2 2 0 0 1-1.42-.587l-3.994-3.999a2 2 0 0 1 0-2.828l10-10a2 2 0 0 1 2.829 0l5.999 6a2 2 0 0 1 0 2.828L12.834 21 M0 0m5.082 11.09 8.828 8.828",
        )
    }

    /** Abrir fora do app. */
    val ExternalLink: ImageVector by lazy { line("M15 3h6v6 M10 14 21 3 M18 13v6a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2h6") }

    /** Documento ou PDF. */
    val FileText: ImageVector by lazy {
        line(
            "M6 22a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h8a2.4 2.4 0 0 1 1.704.706l3.588 3.588A2.4 2.4 0 0 1 20 8v12a2 2 0 0 1-2 2z M14 2v5a1 1 0 0 0 1 1h5 M10 9H8 M16 13H8 M16 17H8",
        )
    }

    /** Momento importante. */
    val Flag: ImageVector by lazy {
        line(
            "M4 22V4a1 1 0 0 1 .4-.8A6 6 0 0 1 8 2c3 0 5 2 7.333 2q2 0 3.067-.8A1 1 0 0 1 20 4v10a1 1 0 0 1-.4.8A6 6 0 0 1 16 16c-3 0-5-2-8-2a6 6 0 0 0-4 1.528",
        )
    }

    /** Churrasco. */
    val Flame: ImageVector by lazy { line("M12 3q1 4 4 6.5t3 5.5a1 1 0 0 1-14 0 5 5 0 0 1 1-3 1 1 0 0 0 5 0c0-2-1.5-3-1.5-5q0-2 2.5-4") }

    /** Pasta. */
    val Folder: ImageVector by lazy {
        line("M20 20a2 2 0 0 0 2-2V8a2 2 0 0 0-2-2h-7.9a2 2 0 0 1-1.69-.9L9.6 3.9A2 2 0 0 0 7.93 3H4a2 2 0 0 0-2 2v13a2 2 0 0 0 2 2Z")
    }

    /** Presentes. */
    val Gift: ImageVector by lazy {
        line(
            "M12 7v14 M20 11v8a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2v-8 M7.5 7a1 1 0 0 1 0-5A4.8 8 0 0 1 12 7a4.8 8 0 0 1 4.5-5 1 1 0 0 1 0 5 M4 7h16a1 1 0 0 1 1 1v2a1 1 0 0 1 -1 1h-16a1 1 0 0 1 -1 -1v-2a1 1 0 0 1 1 -1Z",
        )
    }

    /** Recentes. */
    val History: ImageVector by lazy { line("M3 12a9 9 0 1 0 9-9 9.75 9.75 0 0 0-6.74 2.74L3 8 M3 3v5h5 M12 7v5l4 2") }

    /** Casa. */
    val House: ImageVector by lazy {
        line(
            "M15 21v-8a1 1 0 0 0-1-1h-4a1 1 0 0 0-1 1v8 M3 10a2 2 0 0 1 .709-1.528l7-6a2 2 0 0 1 2.582 0l7 6A2 2 0 0 1 21 10v9a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z",
        )
    }

    /** Imagem. */
    val Image: ImageVector by lazy {
        line(
            "M5 3h14a2 2 0 0 1 2 2v14a2 2 0 0 1 -2 2h-14a2 2 0 0 1 -2 -2v-14a2 2 0 0 1 2 -2Z M7 9a2 2 0 1 0 4 0a2 2 0 1 0 -4 0Z M0 0m21 15-3.086-3.086a2 2 0 0 0-2.828 0L6 21",
        )
    }

    /** Galeria. */
    val Images: ImageVector by lazy {
        line(
            "M0 0m22 11-1.296-1.296a2.4 2.4 0 0 0-3.408 0L11 16 M4 8a2 2 0 0 0-2 2v10a2 2 0 0 0 2 2h10a2 2 0 0 0 2-2 M12 7a1 1 0 1 0 2 0a1 1 0 1 0 -2 0Z M10 2h10a2 2 0 0 1 2 2v10a2 2 0 0 1 -2 2h-10a2 2 0 0 1 -2 -2v-10a2 2 0 0 1 2 -2Z",
        )
    }

    /** Informação. */
    val Info: ImageVector by lazy { line("M2 12a10 10 0 1 0 20 0a10 10 0 1 0 -20 0Z M12 16v-4 M12 8h.01") }

    /** Vários itens. */
    val Layers: ImageVector by lazy {
        line(
            "M12.83 2.18a2 2 0 0 0-1.66 0L2.6 6.08a1 1 0 0 0 0 1.83l8.58 3.91a2 2 0 0 0 1.66 0l8.58-3.9a1 1 0 0 0 0-1.83z M2 12a1 1 0 0 0 .58.91l8.6 3.91a2 2 0 0 0 1.65 0l8.58-3.9A1 1 0 0 0 22 12 M2 17a1 1 0 0 0 .58.91l8.6 3.91a2 2 0 0 0 1.65 0l8.58-3.9A1 1 0 0 0 22 17",
        )
    }

    /** Apps. */
    val LayoutGrid: ImageVector by lazy {
        line(
            "M4 3h5a1 1 0 0 1 1 1v5a1 1 0 0 1 -1 1h-5a1 1 0 0 1 -1 -1v-5a1 1 0 0 1 1 -1Z M15 3h5a1 1 0 0 1 1 1v5a1 1 0 0 1 -1 1h-5a1 1 0 0 1 -1 -1v-5a1 1 0 0 1 1 -1Z M15 14h5a1 1 0 0 1 1 1v5a1 1 0 0 1 -1 1h-5a1 1 0 0 1 -1 -1v-5a1 1 0 0 1 1 -1Z M4 14h5a1 1 0 0 1 1 1v5a1 1 0 0 1 -1 1h-5a1 1 0 0 1 -1 -1v-5a1 1 0 0 1 1 -1Z",
        )
    }

    /** Link. */
    val Link: ImageVector by lazy {
        line(
            "M0 0m11 6 1.5-1.5a5 5 0 0 1 8.415 3.51A5 5 0 0 1 19.5 11.5L18 13 M0 0m13 18-1.5 1.5a5 5 0 0 1-8.415-3.51A5 5 0 0 1 4.5 12.5L6 11 M0 0m9 15 6-6",
        )
    }

    /** Listas. */
    val List: ImageVector by lazy { line("M3 5h.01 M3 12h.01 M3 19h.01 M8 5h13 M8 12h13 M8 19h13") }

    /** Selecionar várias. */
    val ListChecks: ImageVector by lazy { line("M13 5h8 M13 12h8 M13 19h8 M0 0m3 17 2 2 4-4 M0 0m3 7 2 2 4-4") }

    /** Filtrar. */
    val ListFilter: ImageVector by lazy { line("M2 5h20 M6 12h12 M9 19h6") }

    /** Localização. */
    val LocateFixed: ImageVector by lazy {
        line("M2 12L5 12 M19 12L22 12 M12 2L12 5 M12 19L12 22 M5 12a7 7 0 1 0 14 0a7 7 0 1 0 -14 0Z M9 12a3 3 0 1 0 6 0a3 3 0 1 0 -6 0Z")
    }

    /** Privacidade. */
    val Lock: ImageVector by lazy {
        line("M5 11h14a2 2 0 0 1 2 2v7a2 2 0 0 1 -2 2h-14a2 2 0 0 1 -2 -2v-7a2 2 0 0 1 2 -2Z M7 11V7a5 5 0 0 1 10 0v4")
    }

    /** Voz. */
    val Mic: ImageVector by lazy {
        line("M12 19v3 M19 10v2a7 7 0 0 1-14 0v-2 M12 2h0a3 3 0 0 1 3 3v7a3 3 0 0 1 -3 3h0a3 3 0 0 1 -3 -3v-7a3 3 0 0 1 3 -3Z")
    }

    /** Diminuir. */
    val Minus: ImageVector by lazy { line("M5 12h14") }

    /** Noite e início. */
    val Moon: ImageVector by lazy {
        line("M20.985 12.486a9 9 0 1 1-9.473-9.472c.405-.022.617.46.402.803a6 6 0 0 0 8.268 8.268c.344-.215.825-.004.803.401")
    }

    /** Perfis. */
    val Palette: ImageVector by lazy {
        line(
            "M12 22a1 1 0 0 1 0-20 10 9 0 0 1 10 9 5 5 0 0 1-5 5h-2.25a1.75 1.75 0 0 0-1.4 2.8l.3.4a1.75 1.75 0 0 1-1.4 2.8z M13 6.5a0.5 0.5 0 1 0 1 0a0.5 0.5 0 1 0 -1 0Z M17 10.5a0.5 0.5 0 1 0 1 0a0.5 0.5 0 1 0 -1 0Z M6 12.5a0.5 0.5 0 1 0 1 0a0.5 0.5 0 1 0 -1 0Z M8 7.5a0.5 0.5 0 1 0 1 0a0.5 0.5 0 1 0 -1 0Z",
        )
    }

    /** Animais. */
    val PawPrint: ImageVector by lazy {
        line(
            "M9 4a2 2 0 1 0 4 0a2 2 0 1 0 -4 0Z M16 8a2 2 0 1 0 4 0a2 2 0 1 0 -4 0Z M18 16a2 2 0 1 0 4 0a2 2 0 1 0 -4 0Z M9 10a5 5 0 0 1 5 5v3.5a3.5 3.5 0 0 1-6.84 1.045q-.64-2.065-2.7-2.705A3.5 3.5 0 0 1 5.5 10Z",
        )
    }

    /** Editar. */
    val Pencil: ImageVector by lazy {
        line(
            "M21.174 6.812a1 1 0 0 0-3.986-3.987L3.842 16.174a2 2 0 0 0-.5.83l-1.321 4.352a.5.5 0 0 0 .623.622l4.353-1.32a2 2 0 0 0 .83-.497z M0 0m15 5 4 4",
        )
    }

    /** Farmácia. */
    val Pill: ImageVector by lazy { line("M0 0m10.5 20.5 10-10a4.95 4.95 0 1 0-7-7l-10 10a4.95 4.95 0 1 0 7 7 M0 0m8.5 8.5 7 7") }

    /** Adicionar. */
    val Plus: ImageVector by lazy { line("M5 12h14 M12 5v14") }

    /** Imprimir. */
    val Printer: ImageVector by lazy {
        line(
            "M6 18H4a2 2 0 0 1-2-2v-5a2 2 0 0 1 2-2h16a2 2 0 0 1 2 2v5a2 2 0 0 1-2 2h-2 M6 9V3a1 1 0 0 1 1-1h10a1 1 0 0 1 1 1v6 M7 14h10a1 1 0 0 1 1 1v6a1 1 0 0 1 -1 1h-10a1 1 0 0 1 -1 -1v-6a1 1 0 0 1 1 -1Z",
        )
    }

    /** Sincronizar. */
    val RefreshCw: ImageVector by lazy {
        line("M3 12a9 9 0 0 1 9-9 9.75 9.75 0 0 1 6.74 2.74L21 8 M21 3v5h-5 M21 12a9 9 0 0 1-9 9 9.75 9.75 0 0 1-6.74-2.74L3 16 M8 16H3v5")
    }

    /** Girar. */
    val RotateCw: ImageVector by lazy { line("M21 12a9 9 0 1 1-9-9c2.52 0 4.93 1 6.74 2.74L21 8 M21 3v5h-5") }

    /** Detectar bordas. */
    val Scan: ImageVector by lazy {
        line(
            "M3 7V5a2 2 0 0 1 2-2h2 M17 3h2a2 2 0 0 1 2 2v2 M21 17v2a2 2 0 0 1-2 2h-2 M7 21H5a2 2 0 0 1-2-2v-2",
        )
    }

    /** Texto de uma imagem. */
    val ScanText: ImageVector by lazy {
        line("M3 7V5a2 2 0 0 1 2-2h2 M17 3h2a2 2 0 0 1 2 2v2 M21 17v2a2 2 0 0 1-2 2h-2 M7 21H5a2 2 0 0 1-2-2v-2 M7 8h8 M7 12h10 M7 16h6")
    }

    /** Buscar. */
    val Search: ImageVector by lazy { line("M0 0m21 21-4.34-4.34 M3 11a8 8 0 1 0 16 0a8 8 0 1 0 -16 0Z") }

    /** Enviar. */
    val Send: ImageVector by lazy {
        line(
            "M10.03 15.76a3 3 0 0 0-1.8-1.8l-5.71-2.08a1 1 0 0 1 .1-1.8l17-7a1 1 0 0 1 1.3 1.3l-7 17a1 1 0 0 1-1.86-.04z M20.7 3.3 9.34 14.66",
        )
    }

    /** Ajustes. */
    val Settings: ImageVector by lazy {
        line(
            "M9.671 4.136a2.34 2.34 0 0 1 4.659 0 2.34 2.34 0 0 0 3.319 1.915 2.34 2.34 0 0 1 2.33 4.033 2.34 2.34 0 0 0 0 3.831 2.34 2.34 0 0 1-2.33 4.033 2.34 2.34 0 0 0-3.319 1.915 2.34 2.34 0 0 1-4.659 0 2.34 2.34 0 0 0-3.32-1.915 2.34 2.34 0 0 1-2.33-4.033 2.34 2.34 0 0 0 0-3.831A2.34 2.34 0 0 1 6.35 6.051a2.34 2.34 0 0 0 3.319-1.915 M9 12a3 3 0 1 0 6 0a3 3 0 1 0 -6 0Z",
        )
    }

    /** Compartilhar. */
    val Share2: ImageVector by lazy {
        line(
            "M15 5a3 3 0 1 0 6 0a3 3 0 1 0 -6 0Z M3 12a3 3 0 1 0 6 0a3 3 0 1 0 -6 0Z M15 19a3 3 0 1 0 6 0a3 3 0 1 0 -6 0Z M8.59 13.51L15.42 17.49 M15.41 6.51L8.59 10.49",
        )
    }

    /** Mercado. */
    val ShoppingCart: ImageVector by lazy {
        line(
            "M0 0m2.05 2.05 1.099-.028a1 1 0 0 1 1.008.815l2.69 14.347A1 1 0 0 0 7.83 18H18 M4.563 5h16.435a1 1 0 0 1 .981 1.204l-1.026 6.226A2 2 0 0 1 18.962 14H6.25 M16 20a2 2 0 1 0 4 0a2 2 0 1 0 -4 0Z M6 20a2 2 0 1 0 4 0a2 2 0 1 0 -4 0Z",
        )
    }

    /** IA. */
    val Sparkles: ImageVector by lazy {
        line(
            "M11.017 2.814a1 1 0 0 1 1.966 0l1.051 5.558a2 2 0 0 0 1.594 1.594l5.558 1.051a1 1 0 0 1 0 1.966l-5.558 1.051a2 2 0 0 0-1.594 1.594l-1.051 5.558a1 1 0 0 1-1.966 0l-1.051-5.558a2 2 0 0 0-1.594-1.594l-5.558-1.051a1 1 0 0 1 0-1.966l5.558-1.051a2 2 0 0 0 1.594-1.594z M20 2v4 M22 4h-4 M2 20a2 2 0 1 0 4 0a2 2 0 1 0 -4 0Z",
        )
    }

    /** Limpeza. */
    val SprayCan: ImageVector by lazy {
        line(
            "M0 0m12 19 8-3 M14 6h-2 M18 8.172V5a1 1 0 0 0-1-1h-2a1 1 0 0 0-1 1v3.172 M0 0m20 11-8 3 M20 20a2 2 0 0 1-2 2h-4a2 2 0 0 1-2-2v-9a3 3 0 0 1 3-3h2a3 3 0 0 1 3 3z M4 10h.01 M4 2h.01 M4 6h.01 M8 4h.01 M8 8h.01",
        )
    }

    /** Parar. */
    val Square: ImageVector by lazy { line("M5 3h14a2 2 0 0 1 2 2v14a2 2 0 0 1 -2 2h-14a2 2 0 0 1 -2 -2v-14a2 2 0 0 1 2 -2Z") }

    /** Favorito. */
    val Star: ImageVector by lazy {
        line(
            "M11.525 2.295a.53.53 0 0 1 .95 0l2.31 4.679a2.12 2.12 0 0 0 1.595 1.16l5.166.756a.53.53 0 0 1 .294.904l-3.736 3.638a2.12 2.12 0 0 0-.611 1.878l.882 5.14a.53.53 0 0 1-.771.56l-4.618-2.428a2.12 2.12 0 0 0-1.973 0L6.396 21.01a.53.53 0 0 1-.77-.56l.881-5.139a2.12 2.12 0 0 0-.611-1.879L2.16 9.795a.53.53 0 0 1 .294-.906l5.165-.755a2.12 2.12 0 0 0 1.597-1.16z",
        )
    }

    /** Etiquetas. */
    val Tag: ImageVector by lazy {
        line(
            "M12.586 2.586A2 2 0 0 0 11.172 2H4a2 2 0 0 0-2 2v7.172a2 2 0 0 0 .586 1.414l8.704 8.704a2.426 2.426 0 0 0 3.42 0l6.58-6.58a2.426 2.426 0 0 0 0-3.42z M7 7.5a0.5 0.5 0 1 0 1 0a0.5 0.5 0 1 0 -1 0Z",
        )
    }

    /** Texto. */
    val Text: ImageVector by lazy { line("M21 5H3 M15 12H3 M17 19H3") }

    /** Desligar sozinho. */
    val Timer: ImageVector by lazy { line("M10 2L14 2 M12 14L15 11 M4 14a8 8 0 1 0 16 0a8 8 0 1 0 -16 0Z") }

    /** Excluir. */
    val Trash2: ImageVector by lazy {
        line("M10 11v6 M14 11v6 M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6 M3 6h18 M8 6V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2")
    }

    /** Atenção. */
    val TriangleAlert: ImageVector by lazy {
        line("M0 0m21.73 18-8-14a2 2 0 0 0-3.48 0l-8 14A2 2 0 0 0 4 21h16a2 2 0 0 0 1.73-3 M12 9v4 M12 17h.01")
    }

    /** Desfazer. */
    val Undo2: ImageVector by lazy { line("M9 14 4 9l5-5 M4 9h10.5a5.5 5.5 0 0 1 5.5 5.5 5.5 5.5 0 0 1-5.5 5.5H11") }

    /** Participantes. */
    val Users: ImageVector by lazy {
        line(
            "M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2 M16 3.128a4 4 0 0 1 0 7.744 M22 21v-2a4 4 0 0 0-3-3.87 M5 7a4 4 0 1 0 8 0a4 4 0 1 0 -8 0Z",
        )
    }

    /** Fechar ou remover. */
    val X: ImageVector by lazy { line("M18 6 6 18 M0 0m6 6 12 12") }

    /** Luz ligada. */
    val Zap: ImageVector by lazy {
        line(
            "M15.914 4a1.5 1.5 0 0 0-2.474-1.561l-9 9A1.5 1.5 0 0 0 5.5 14h4.002a.5.5 0 0 1 .471.666L8.086 20a1.5 1.5 0 0 0 2.475 1.56l9-9A1.5 1.5 0 0 0 18.5 10h-3.997a.5.5 0 0 1-.472-.667z",
        )
    }

    /** Luz desligada. */
    val ZapOff: ImageVector by lazy {
        line(
            "M10.768 5.111 13.44 2.44a1.5 1.5 0 0 1 2.474 1.561l-1.633 4.625 M0 0m18.889 13.232.672-.672A1.5 1.5 0 0 0 18.5 10h-2.844 M0 0m2 2 20 20 M0 0m7.94 7.94-3.5 3.499A1.5 1.5 0 0 0 5.5 14h4.002a.5.5 0 0 1 .471.666L8.086 20a1.5 1.5 0 0 0 2.475 1.56l5.5-5.5",
        )
    }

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
