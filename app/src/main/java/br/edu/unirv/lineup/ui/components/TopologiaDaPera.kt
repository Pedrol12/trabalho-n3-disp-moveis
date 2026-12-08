package br.edu.unirv.lineup.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.edu.unirv.lineup.data.model.PeraHourlyState
import br.edu.unirv.lineup.data.model.RailRules
import br.edu.unirv.lineup.data.model.RailTerminalBranch
import br.edu.unirv.lineup.data.model.TrainHourlySnapshot
import br.edu.unirv.lineup.data.model.corDeHex
import br.edu.unirv.lineup.ui.theme.Paleta
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/** Cores dos dois eixos de descida da Serra (as mesmas do cronograma de trens). */
val CorEixoMrs = Color(0xFFE67E22)
val CorEixoRumo = Color(0xFF0284C7)

private const val VAGOES_DESENHADOS = 14
private const val ESPACO_VAGAO = 0.02 // fração do anel entre dois vagões desenhados
private const val COMPRIMENTO_ACESSO = 0.12 // trecho do anel equivalente ao acesso entre a triagem e a Pera

/** Geometria do diagrama (topológico, não geográfico), calculada a partir do tamanho do Canvas. */
private class GeometriaPera(largura: Float, altura: Float) {
    val cx = largura / 2f
    val inicioMrs = Offset(largura * 0.10f, altura * 0.12f)
    val inicioRumo = Offset(largura * 0.90f, altura * 0.12f)
    val juncao = Offset(cx, altura * 0.31f)
    val cy = altura * 0.665f
    val rx = largura * 0.28f // deixa espaço nas laterais para os rótulos das moegas
    val ry = altura * 0.245f

    /** Ponto fixo, dentro do anel e abaixo do centro, onde fica o rótulo da composição que ocupa a Pera. */
    val rotuloDoTrem = Offset(cx, cy + ry * 0.5f)

    /** Ponto de entrada (cheio) e de saída (vazio) do anel, dos dois lados do topo. */
    val entrada = pontoNoAnel(0.02)
    val saida = pontoNoAnel(0.98)

    private fun radianos(posicao: Double): Double = Math.toRadians(RailRules.anguloNoAnel(posicao))

    fun pontoNoAnel(posicao: Double): Offset {
        val a = radianos(posicao)
        return Offset(cx + (rx * cos(a)).toFloat(), cy - (ry * sin(a)).toFloat())
    }

    /** RN009: direção do movimento (anti-horário) num ponto do anel. */
    fun tangente(posicao: Double): Offset {
        val a = radianos(posicao)
        return normalizar(Offset((-rx * sin(a)).toFloat(), (-ry * cos(a)).toFloat()))
    }

    /** Direção do centro para fora do anel, usada para posicionar os rótulos das moegas. */
    fun paraFora(posicao: Double): Offset {
        val a = radianos(posicao)
        return Offset(cos(a).toFloat(), -sin(a).toFloat())
    }

    /** Vagão que ainda não entrou no anel fica sobre o acesso de entrada (vindo da triagem). */
    fun pontoNoAcesso(fracao: Double): Offset {
        val f = fracao.coerceIn(0.0, 1.0).toFloat()
        return Offset(entrada.x + (juncao.x - entrada.x) * f, entrada.y + (juncao.y - entrada.y) * f)
    }

    /** Composição em aproximação: sobre o eixo de origem, mais perto da triagem quanto menos horas faltam. */
    fun pontoDeAproximacao(trem: TrainHourlySnapshot, horaConsultada: Int): Offset {
        val inicio = if (trem.eixoMrs) inicioMrs else inicioRumo
        val faltam = (trem.arrivalHour - horaConsultada).coerceIn(1, 6)
        val f = 0.22f + 0.62f * ((faltam - 1) / 5f)
        return Offset(juncao.x + (inicio.x - juncao.x) * f, juncao.y + (inicio.y - juncao.y) * f)
    }
}

private fun normalizar(v: Offset): Offset {
    val n = sqrt(v.x * v.x + v.y * v.y).coerceAtLeast(0.001f)
    return Offset(v.x / n, v.y / n)
}

private fun posicaoDaMoega(r: RailTerminalBranch): Double = RailRules.posicaoNoAnel(r.loopAnglePosition)

/**
 * RF010: Canvas topológico da Pera de Outeirinhos. Desenha os dois eixos de descida da Serra (MRS Cremalheira
 * e Rumo Mairinque), a triagem, o anel de via única com setas no sentido anti-horário (RN009), as moegas com a
 * chave AMV ativa ou desligada, a composição que ocupa o anel (vagões cheios ou vazios) e as que estão em
 * aproximação. Toque seleciona uma moega ou um trem; arrastar para os lados avança ou volta a hora.
 */
@Composable
fun TopologiaDaPera(
    estado: PeraHourlyState?,
    ramais: List<RailTerminalBranch>,
    hora: Int,
    moegaSelecionada: String?,
    tremSelecionado: String?,
    aoTocarMoega: (String?) -> Unit,
    aoTocarTrem: (String?) -> Unit,
    aoMudarHora: (Int) -> Unit,
    modifier: Modifier = Modifier,
    mrsInterditado: Boolean = false,
    rumoInterditado: Boolean = false
) {
    val medidor = rememberTextMeasurer()
    val ramaisAtuais by rememberUpdatedState(ramais)
    val estadoAtual by rememberUpdatedState(estado)
    val horaAtual by rememberUpdatedState(hora)
    val aoTocarMoegaAtual by rememberUpdatedState(aoTocarMoega)
    val aoTocarTremAtual by rememberUpdatedState(aoTocarTrem)
    val aoMudarHoraAtual by rememberUpdatedState(aoMudarHora)

    val corVia = MaterialTheme.colorScheme.secondary
    val corTexto = MaterialTheme.colorScheme.onSurface
    val corSuave = MaterialTheme.colorScheme.onSurfaceVariant
    val corFundo = MaterialTheme.colorScheme.surface
    val corSelecao = MaterialTheme.colorScheme.primary

    Canvas(
        modifier
            .fillMaxWidth()
            .aspectRatio(0.88f)
            .pointerInput(Unit) {
                detectTapGestures { toque ->
                    val g = GeometriaPera(size.width.toFloat(), size.height.toFloat())
                    val alcance = 24.dp.toPx()
                    val moega = ramaisAtuais
                        .minByOrNull { (g.pontoNoAnel(posicaoDaMoega(it)) - toque).getDistance() }
                        ?.takeIf { (g.pontoNoAnel(posicaoDaMoega(it)) - toque).getDistance() <= alcance }
                    val trem = if (moega == null) tremNoPonto(g, estadoAtual, toque, alcance) else null
                    aoTocarMoegaAtual(moega?.code)
                    aoTocarTremAtual(trem?.prefix)
                }
            }
            .pointerInput(Unit) {
                var horaInicial = 0
                var acumulado = 0f
                detectHorizontalDragGestures(
                    onDragStart = {
                        horaInicial = horaAtual
                        acumulado = 0f
                    },
                    onHorizontalDrag = { mudanca, deslocamento ->
                        mudanca.consume()
                        acumulado += deslocamento
                        val nova = RailRules.horaValida(horaInicial + (acumulado / 32.dp.toPx()).toInt())
                        if (nova != horaAtual) aoMudarHoraAtual(nova)
                    }
                )
            }
    ) {
        val g = GeometriaPera(size.width, size.height)
        val espessura = 5.dp.toPx()
        val pequeno = TextStyle(fontSize = 9.sp, color = corSuave)
        val rotulo = TextStyle(fontSize = 10.sp, color = corTexto, fontWeight = FontWeight.SemiBold)
        val noEscuro = TextStyle(fontSize = 9.sp, color = Color.White, fontWeight = FontWeight.SemiBold)

        // Eixos de descida da Serra até a triagem
        drawLine(CorEixoMrs, g.inicioMrs, g.juncao, strokeWidth = espessura, cap = StrokeCap.Round)
        drawLine(CorEixoRumo, g.inicioRumo, g.juncao, strokeWidth = espessura, cap = StrokeCap.Round)
        setaNaReta(g.inicioMrs, g.juncao, CorEixoMrs, fracao = 0.12f)
        setaNaReta(g.inicioRumo, g.juncao, CorEixoRumo, fracao = 0.12f)
        texto(medidor, "Eixo 1: MRS", Offset(4.dp.toPx(), 2.dp.toPx()), rotulo.copy(color = CorEixoMrs), 0f, 0f)
        texto(medidor, "Cremalheira (SP/MG)", Offset(4.dp.toPx(), 16.dp.toPx()), pequeno, 0f, 0f)
        texto(medidor, "Eixo 2: Rumo", Offset(size.width - 4.dp.toPx(), 2.dp.toPx()), rotulo.copy(color = CorEixoRumo), 1f, 0f)
        texto(medidor, "Mairinque (MT/GO)", Offset(size.width - 4.dp.toPx(), 16.dp.toPx()), pequeno, 1f, 0f)

        if (mrsInterditado) {
            drawLine(Color.Red, g.inicioMrs, g.juncao, strokeWidth = espessura * 1.6f, cap = StrokeCap.Round)
            texto(medidor, "INTERDITADO", Offset(4.dp.toPx(), 30.dp.toPx()), rotulo.copy(color = Color.Red), 0f, 0f)
        }
        if (rumoInterditado) {
            drawLine(Color.Red, g.inicioRumo, g.juncao, strokeWidth = espessura * 1.6f, cap = StrokeCap.Round)
            texto(medidor, "INTERDITADO", Offset(size.width - 4.dp.toPx(), 30.dp.toPx()), rotulo.copy(color = Color.Red), 1f, 0f)
        }

        // Acesso à Pera (pescoço): entra cheio pela esquerda e retorna vazio pela direita
        drawLine(corVia, g.juncao, g.entrada, strokeWidth = espessura * 0.8f, cap = StrokeCap.Round)
        drawLine(corVia, g.saida, g.juncao, strokeWidth = espessura * 0.8f, cap = StrokeCap.Round)
        setaNaReta(g.juncao, g.entrada, corTexto)
        setaNaReta(g.saida, g.juncao, corTexto)
        val rotuloEntrada = Offset(g.juncao.x + (g.entrada.x - g.juncao.x) * 0.4f, g.juncao.y + (g.entrada.y - g.juncao.y) * 0.4f)
        val rotuloSaida = Offset(g.juncao.x + (g.saida.x - g.juncao.x) * 0.4f, g.juncao.y + (g.saida.y - g.juncao.y) * 0.4f)
        texto(medidor, "Entrada (cheio) ↓", Offset(rotuloEntrada.x - 10.dp.toPx(), rotuloEntrada.y), pequeno, 1f, 0.5f)
        texto(medidor, "↑ Retorno (vazio)", Offset(rotuloSaida.x + 10.dp.toPx(), rotuloSaida.y), pequeno, 0f, 0.5f)

        // Anel de via única com o sentido anti-horário (RN009)
        drawOval(
            corVia,
            topLeft = Offset(g.cx - g.rx, g.cy - g.ry),
            size = Size(g.rx * 2f, g.ry * 2f),
            style = Stroke(espessura)
        )
        listOf(0.125, 0.375, 0.625, 0.875).forEach { p -> setaNoAnel(g, p, corTexto) }

        // Triagem FIPS (junção dos eixos)
        texto(medidor, "FIPS Triagem", g.juncao, noEscuro, 0.5f, 0.5f, fundo = Paleta.Marinho)

        // Moegas e chaves AMV
        ramais.forEach { r ->
            val p = posicaoDaMoega(r)
            val pos = g.pontoNoAnel(p)
            val cor = if (r.switchActive) Paleta.Online else Paleta.Offline
            drawCircle(Color.White, 8.dp.toPx(), pos)
            drawCircle(cor, 6.dp.toPx(), pos)
            if (r.code == moegaSelecionada) drawCircle(corSelecao, 11.dp.toPx(), pos, style = Stroke(2.5.dp.toPx()))
            val fora = g.paraFora(p)
            val ancora = Offset(pos.x + fora.x * 14.dp.toPx(), pos.y + fora.y * 14.dp.toPx())
            texto(
                medidor, RailRules.codigoCurto(r.code), ancora,
                rotulo.copy(fontSize = 9.sp, color = if (r.switchActive) corTexto else Paleta.Offline),
                alinhamentoX = if (fora.x < -0.35f) 1f else if (fora.x > 0.35f) 0f else 0.5f,
                alinhamentoY = if (fora.y < -0.35f) 1f else if (fora.y > 0.35f) 0f else 0.5f
            )
        }

        // Centro do anel: hora consultada
        texto(medidor, RailRules.formatarHora(hora), Offset(g.cx, g.cy - 6.dp.toPx()), rotulo.copy(fontSize = 16.sp), 0.5f, 0.5f)
        texto(medidor, "Pera de Outeirinhos", Offset(g.cx, g.cy + 12.dp.toPx()), pequeno, 0.5f, 0.5f)

        // Composições em aproximação, sobre o eixo de origem
        val horaDoEstado = estado?.queryHour ?: hora
        estado?.approachingTrains.orEmpty().forEach { t ->
            val pos = g.pontoDeAproximacao(t, horaDoEstado)
            val cor = corDeHex(t.trainColorHex, if (t.eixoMrs) CorEixoMrs else CorEixoRumo)
            drawRoundRect(
                cor, Offset(pos.x - 13.dp.toPx(), pos.y - 6.dp.toPx()), Size(26.dp.toPx(), 12.dp.toPx()),
                CornerRadius(3.dp.toPx())
            )
            if (t.prefix == tremSelecionado) {
                drawRoundRect(
                    corSelecao, Offset(pos.x - 16.dp.toPx(), pos.y - 9.dp.toPx()), Size(32.dp.toPx(), 18.dp.toPx()),
                    CornerRadius(5.dp.toPx()), style = Stroke(2.dp.toPx())
                )
            }
            // Rótulo do lado de fora do eixo (esquerda para a MRS, direita para a Rumo), longe da triagem.
            val faltam = (t.arrivalHour - horaDoEstado).coerceAtLeast(1)
            val deslocamentoX = if (t.eixoMrs) -16.dp.toPx() else 16.dp.toPx()
            texto(
                medidor, "${t.prefix} • ${faltam}h", Offset(pos.x + deslocamentoX, pos.y + 8.dp.toPx()),
                pequeno.copy(color = corTexto), alinhamentoX = if (t.eixoMrs) 1f else 0f, alinhamentoY = 0f
            )
        }

        // Composição que ocupa o anel: locomotiva na frente e vagões atrás (cheios ou vazios)
        estado?.occupyingTrain?.let { t ->
            val p = RailRules.progressoNoAnel(t.loopProgress) ?: return@let
            val cor = corDeHex(t.trainColorHex, if (t.eixoMrs) CorEixoMrs else CorEixoRumo)
            val raioVagao = 4.5.dp.toPx()
            val cabeca = g.pontoNoAnel(p)
            // Linha de chamada da locomotiva até o rótulo fixo dentro do anel (não cobre os vagões nem a hora).
            drawLine(cor, cabeca, g.rotuloDoTrem, strokeWidth = 1.5.dp.toPx())
            for (k in VAGOES_DESENHADOS downTo 1) {
                val pk = p - k * ESPACO_VAGAO
                val pos = if (pk >= 0.0) g.pontoNoAnel(pk) else g.pontoNoAcesso(-pk / COMPRIMENTO_ACESSO)
                if (t.loaded) {
                    drawCircle(cor, raioVagao, pos)
                } else {
                    drawCircle(corFundo, raioVagao, pos)
                    drawCircle(cor, raioVagao, pos, style = Stroke(1.6.dp.toPx()))
                }
            }
            drawCircle(Color.White, 9.dp.toPx(), cabeca)
            drawCircle(cor, 7.dp.toPx(), cabeca)
            if (t.prefix == tremSelecionado) drawCircle(corSelecao, 12.dp.toPx(), cabeca, style = Stroke(2.5.dp.toPx()))
            texto(
                medidor, "${t.prefix} (${if (t.loaded) "cheio" else "vazio"})", g.rotuloDoTrem, noEscuro, 0.5f, 0.5f,
                fundo = Paleta.Marinho
            )
        }
    }
}

/** Composição sob o toque: a que ocupa o anel (pela locomotiva) ou uma das que estão em aproximação. */
private fun tremNoPonto(g: GeometriaPera, estado: PeraHourlyState?, ponto: Offset, alcance: Float): TrainHourlySnapshot? {
    if (estado == null) return null
    estado.occupyingTrain?.let { t ->
        val p = RailRules.progressoNoAnel(t.loopProgress)
        if (p != null && (g.pontoNoAnel(p) - ponto).getDistance() <= alcance) return t
    }
    return estado.approachingTrains.firstOrNull { (g.pontoDeAproximacao(it, estado.queryHour) - ponto).getDistance() <= alcance }
}

/** Seta num trecho reto, apontando de [de] para [ate], na [fracao] do caminho (0.5 = meio). */
private fun DrawScope.setaNaReta(de: Offset, ate: Offset, cor: Color, fracao: Float = 0.5f) {
    val ponto = Offset(de.x + (ate.x - de.x) * fracao, de.y + (ate.y - de.y) * fracao)
    seta(ponto, normalizar(Offset(ate.x - de.x, ate.y - de.y)), cor)
}

private fun DrawScope.setaNoAnel(g: GeometriaPera, posicao: Double, cor: Color) {
    seta(g.pontoNoAnel(posicao), g.tangente(posicao), cor)
}

private fun DrawScope.seta(ponto: Offset, direcao: Offset, cor: Color) {
    val c = 7.dp.toPx()
    val l = 4.5.dp.toPx()
    val n = Offset(-direcao.y, direcao.x)
    val caminho = Path().apply {
        moveTo(ponto.x + direcao.x * c, ponto.y + direcao.y * c)
        lineTo(ponto.x - direcao.x * l + n.x * l, ponto.y - direcao.y * l + n.y * l)
        lineTo(ponto.x - direcao.x * l - n.x * l, ponto.y - direcao.y * l - n.y * l)
        close()
    }
    drawPath(caminho, cor)
}

/**
 * Escreve [texto] ancorado em [ancora]: alinhamento 0 começa na âncora, 0.5 centraliza e 1 termina nela.
 * O texto nunca sai da área do Canvas. Com [fundo], desenha uma etiqueta arredondada atrás.
 */
private fun DrawScope.texto(
    medidor: TextMeasurer,
    texto: String,
    ancora: Offset,
    estilo: TextStyle,
    alinhamentoX: Float,
    alinhamentoY: Float,
    fundo: Color? = null
) {
    val layout = medidor.measure(texto, estilo)
    val w = layout.size.width.toFloat()
    val h = layout.size.height.toFloat()
    val margem = if (fundo != null) 5.dp.toPx() else 0f
    val x = (ancora.x - w * alinhamentoX).coerceIn(margem, (size.width - w - margem).coerceAtLeast(margem))
    val y = (ancora.y - h * alinhamentoY).coerceIn(margem, (size.height - h - margem).coerceAtLeast(margem))
    if (fundo != null) {
        drawRoundRect(
            fundo, Offset(x - margem, y - margem / 2f), Size(w + margem * 2f, h + margem),
            CornerRadius(margem)
        )
    }
    drawText(layout, topLeft = Offset(x, y))
}
