package br.edu.unirv.lineup

import br.edu.unirv.lineup.data.model.LocomotiveArrival
import br.edu.unirv.lineup.data.model.RailRules
import br.edu.unirv.lineup.data.model.StatusChegada
import br.edu.unirv.lineup.data.model.TrainHourlySnapshot
import br.edu.unirv.lineup.data.model.WagonAllocation
import br.edu.unirv.lineup.data.model.WagonRequest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class RailRulesTest {

    private val alocacoes = listOf(
        WagonAllocation("ALC-001", "LOC-1", "Posição #001", "HPT-1"),
        WagonAllocation("ALC-002", "LOC-1", "Posição #002", "HPT-2"),
        WagonAllocation("ALC-003", "LOC-2", "Posição #001", "FHT-1")
    )

    private fun chegada(
        inicio: String = "08:00",
        fim: String = "12:00",
        data: String = "04/11/2026",
        resumo: String = "140 vagões • 14000 t"
    ) = LocomotiveArrival(
        arrivalId = "ARR-101", locomotiveCode = "LOC-8815", dateFormatted = data, startTime = inicio,
        endTime = fim, product = "Milho", wagonSummary = resumo, destinationTerminal = "Moega T39"
    )

    // ---- RN011: hora consultada na Pera ----

    @Test
    fun horaDaPeraFicaEntre0e23() {
        assertEquals(0, RailRules.horaValida(-3))
        assertEquals(23, RailRules.horaValida(30))
        assertEquals("09:00", RailRules.formatarHora(9))
    }

    // ---- RN009: anel em sentido anti-horário a partir da entrada no topo ----

    @Test
    fun anelComecaNoTopoESegueAntiHorario() {
        assertEquals(90.0, RailRules.anguloNoAnel(0.0), 0.001)
        assertEquals(180.0, RailRules.anguloNoAnel(0.25), 0.001) // esquerda
        assertEquals(270.0, RailRules.anguloNoAnel(0.5), 0.001) // base
    }

    @Test
    fun posicaoNoAnelAceitaFracaoOuGraus() {
        assertEquals(0.5, RailRules.posicaoNoAnel(0.5), 0.0001)
        assertEquals(0.5, RailRules.posicaoNoAnel(180.0), 0.0001)
        assertEquals(0.0, RailRules.posicaoNoAnel(-1.0), 0.0001)
        assertNull(RailRules.progressoNoAnel(-1.0))
        assertEquals(0.4, RailRules.progressoNoAnel(40.0)!!, 0.0001)
    }

    @Test
    fun situacaoDoTremNaHora() {
        val trem = TrainHourlySnapshot(prefix = "RUMO-MT-0401", arrivalHour = 0, departureHour = 4)
        assertEquals(StatusChegada.CONCLUIDA, RailRules.situacaoDoTrem(trem, 9))
        assertEquals(StatusChegada.PROGRAMADA, RailRules.situacaoDoTrem(trem.copy(arrivalHour = 20, departureHour = 24), 9))
        assertEquals(StatusChegada.OCUPANDO, RailRules.situacaoDoTrem(trem.copy(occupyingPera = true), 2))
        assertEquals("RAMAL-01", RailRules.codigoCurto("RAMAL-01 (AMV-12)"))
    }

    // ---- RN013: modelo e potência da locomotiva ----

    @Test
    fun separaEMontaModeloEPotencia() {
        val (modelo, hp) = RailRules.separarModeloPotencia("Wabtec ES44ACi • 4.500 HP")
        assertEquals("Wabtec ES44ACi", modelo)
        assertEquals(4500, hp)
        assertEquals("Stadler He 4/4 • 6.700 HP", RailRules.montarModeloPotencia("Stadler He 4/4", 6700))
        assertNull(RailRules.potenciaFormatada("GE AC44i"))
    }

    // ---- RN010 e RN014: vagões ----

    @Test
    fun limiteDe140VagoesPorComposicao() {
        assertFalse(RailRules.atingiuLimiteDeVagoes(139))
        assertTrue(RailRules.atingiuLimiteDeVagoes(140))
    }

    @Test
    fun hopperVoltaComFertilizanteInvertendoOrigemEDestino() {
        assertTrue(RailRules.ehHopper("HPT-9042-001", "105,0 ton (Hopper HPT)"))
        assertTrue(RailRules.ehHopper("XYZ-1", "102,0 ton (Hopper Reverso)"))
        assertFalse(RailRules.ehHopper("FBC-7710-003", "105,0 ton (Fechado FBC)"))
        val retorno = RailRules.redirecionarParaRetorno(
            WagonRequest("HPT-1", "Soja", "105,0 ton", "Rondonópolis (MT)", "Moega T39", "LOC-1")
        )
        assertEquals(RailRules.PRODUTO_RETORNO, retorno.product)
        assertEquals("Moega T39", retorno.originTerminal)
        assertEquals("Rondonópolis (MT)", retorno.destinationTerminal)
    }

    @Test
    fun pesoEmToneladasDaCapacidade() {
        assertEquals("105,0 t", RailRules.pesoEmToneladas("105,0 ton (Hopper HPT)"))
        assertEquals("98,5 t", RailRules.pesoEmToneladas("98,5 ton (Graneleiro FHT)"))
    }

    // ---- RN012: posição sequencial nas alocações ----

    @Test
    fun posicaoSequencialPorLocomotiva() {
        assertEquals("Posição #007", RailRules.rotuloPosicao(7))
        assertEquals(3, RailRules.numeroDaPosicao("Posição #003"))
        assertEquals(3, RailRules.proximaPosicao(alocacoes, "LOC-1"))
        assertEquals(1, RailRules.proximaPosicao(alocacoes, "LOC-9"))
        assertEquals(listOf("ALC-001", "ALC-002", "ALC-003"), RailRules.ordenarAlocacoes(alocacoes.reversed()).map { it.allocationId })
    }

    @Test
    fun alocacaoRecusaPosicaoOcupadaVagaoRepetidoEForaDoLimite() {
        val nova = WagonAllocation("", "LOC-1", "Posição #003", "HPT-3")
        assertNull(RailRules.validarAlocacao(nova, alocacoes))
        assertNotNull(RailRules.validarAlocacao(nova.copy(positionOrder = "Posição #002"), alocacoes))
        assertNotNull(RailRules.validarAlocacao(nova.copy(wagonCode = "FHT-1"), alocacoes))
        assertNotNull(RailRules.validarAlocacao(nova.copy(positionOrder = "Posição #141"), alocacoes))
        // editar a própria alocação mantendo a posição é permitido
        assertNull(RailRules.validarAlocacao(alocacoes[1].copy(product = "Milho"), alocacoes))
    }

    // ---- RF016: janelas de chegada ----

    @Test
    fun statusDasChegadasViramQuatroSituacoes() {
        assertEquals(StatusChegada.CONCLUIDA, RailRules.categoriaDeStatus("Concluída / Escoada"))
        assertEquals(StatusChegada.OCUPANDO, RailRules.categoriaDeStatus("Ocupando a Pera (Em Operação)"))
        assertEquals(StatusChegada.APROXIMACAO, RailRules.categoriaDeStatus("Em Aproximação (Descendo a Serra)"))
        assertEquals(StatusChegada.PROGRAMADA, RailRules.categoriaDeStatus("Programada"))
    }

    @Test
    fun validaDataHorarioEVagoesDaChegada() {
        assertNull(RailRules.validarChegada(chegada()))
        assertNull(RailRules.validarChegada(chegada(inicio = "20:00", fim = "23:59")))
        assertNotNull(RailRules.validarChegada(chegada(inicio = "12:00", fim = "08:00")))
        assertNotNull(RailRules.validarChegada(chegada(data = "31/02/2026")))
        assertNotNull(RailRules.validarChegada(chegada(resumo = "141 vagões • 14100 t")))
        assertEquals(LocalDate.of(2026, 11, 4), RailRules.lerData("04/11/2026"))
        assertEquals(LocalDate.of(2026, 11, 4), RailRules.lerData("2026-11-04"))
    }

    @Test
    fun resumoDeVagoesIdaEVolta() {
        assertEquals("136 vagões • 13600 t", RailRules.montarResumoVagoes(136, 13600))
        assertEquals(136 to 13600, RailRules.lerResumoVagoes("136 vagões • 13600 t"))
        assertEquals(140 to 14000, RailRules.lerResumoVagoes("140 vagões HPT • 14.000 t"))
    }

    @Test
    fun cenarioDaPeraVemDaDataMaisFrequenteDasChegadas() {
        val lista = listOf(chegada(), chegada(), chegada(data = "05/11/2026"))
        assertEquals(LocalDate.of(2026, 11, 4), RailRules.dataDoCenario(lista))
        assertNull(RailRules.dataDoCenario(emptyList()))
    }

    @Test
    fun proximoIdNaoColideComExcluidos() {
        assertEquals("ALC-004", RailRules.proximoId("ALC-", listOf("ALC-001", "ALC-003"), 0, 3))
        assertEquals("ARR-101", RailRules.proximoId("ARR-", emptyList(), 100, 3))
        assertEquals("ARR-107", RailRules.proximoId("ARR-", listOf("ARR-101", "ARR-106"), 100, 3))
    }
}
