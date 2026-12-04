package br.edu.unirv.lineup

import br.edu.unirv.lineup.data.local.SantosRailDefaultData
import br.edu.unirv.lineup.data.model.RailRules
import br.edu.unirv.lineup.data.model.StatusChegada
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class OfflineRailDataTest {

    private val data = LocalDate.of(2026, 11, 4)

    @Test
    fun `dados offline da ferrovia sao consistentes`() {
        val ramais = SantosRailDefaultData.ramais()
        val locomotivas = SantosRailDefaultData.locomotivas().map { it.locomotiveCode }.toSet()
        val vagoes = SantosRailDefaultData.vagoes()
        assertEquals(7, ramais.size)
        assertEquals(7, ramais.map { it.code }.toSet().size)
        assertEquals(6, SantosRailDefaultData.eixosPatios().size)
        assertEquals(3, locomotivas.size)
        assertEquals(17, vagoes.size)
        assertEquals(vagoes.size, vagoes.map { it.wagonCode }.toSet().size)
        assertTrue(vagoes.all { it.locomotiveCode in locomotivas })
    }

    @Test
    fun `alocacoes offline respeitam a posicao sequencial`() {
        val alocacoes = SantosRailDefaultData.alocacoes()
        val vagoes = SantosRailDefaultData.vagoes().associateBy { it.wagonCode }
        assertEquals(7, alocacoes.size)
        alocacoes.forEach { a ->
            assertEquals(a.locomotiveCode, vagoes.getValue(a.wagonCode).locomotiveCode)
            assertNull(a.allocationId, RailRules.validarAlocacao(a, alocacoes))
        }
    }

    @Test
    fun `chegadas offline sao janelas validas de 4 horas`() {
        val chegadas = SantosRailDefaultData.chegadas(data, 9)
        assertEquals(6, chegadas.size)
        chegadas.forEach { assertNull(it.arrivalId, RailRules.validarChegada(it)) }
        assertEquals("LOC-9042 • Wabtec ES44ACi (RUMO-MT-0401)", chegadas.first().locomotiveCode)
        val situacoes = chegadas.map { RailRules.categoriaDeStatus(it.status) }
        assertEquals(
            listOf(
                StatusChegada.CONCLUIDA, StatusChegada.CONCLUIDA, StatusChegada.OCUPANDO,
                StatusChegada.APROXIMACAO, StatusChegada.PROGRAMADA, StatusChegada.PROGRAMADA
            ),
            situacoes
        )
    }

    @Test
    fun `estado local da pera tem no maximo um trem no anel por hora`() {
        val ramais = SantosRailDefaultData.ramais()
        for (hora in 0..23) {
            val estado = SantosRailDefaultData.estadoDaPera(data, hora, ramais)
            assertEquals(6, estado.dailySchedule.size)
            assertTrue(estado.dailySchedule.count { it.occupyingPera } <= 1)
            estado.occupyingTrain?.let { t ->
                val p = RailRules.progressoNoAnel(t.loopProgress)
                assertTrue(p != null && p > 0.0 && p < 1.0)
            }
        }
        val nove = SantosRailDefaultData.estadoDaPera(data, 9, ramais)
        assertEquals("RUMO-GO-0403", nove.occupyingTrain?.prefix)
        assertEquals(listOf("MRS-SP-0404"), nove.approachingTrains.map { it.prefix })
        assertEquals(7, nove.activeAmvBranches)
    }
}
