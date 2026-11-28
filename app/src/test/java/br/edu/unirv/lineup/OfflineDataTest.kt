package br.edu.unirv.lineup

import br.edu.unirv.lineup.data.local.SantosPortDefaultData
import br.edu.unirv.lineup.data.local.TideCsvParser
import br.edu.unirv.lineup.data.model.LineupRules
import br.edu.unirv.lineup.data.model.TideTable
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class OfflineDataTest {

    @Test
    fun `dados offline tem 60 bercos com ids unicos`() {
        val bercos = SantosPortDefaultData.bercos()
        assertEquals(60, bercos.size)
        assertEquals(60, bercos.map { it.id }.toSet().size)
        assertEquals((1..60).toList(), bercos.map { it.displayOrder })
        assertEquals("Berço 01 — Berço 12A", bercos.first().name)
        assertEquals("OF-01", bercos.last().id)
    }

    @Test
    fun `atracacoes de exemplo offline respeitam colisao e mare baixa`() {
        val tabua = TideTable(measurements = lerMare())
        val baixa = tabua.diasMareBaixa()
        SantosPortDefaultData.bercos().forEach { b ->
            b.schedules.forEach { s ->
                assertNull(s.shipName, LineupRules.validarJanela(b, s.startDay, s.endDay, s.id, baixa))
            }
        }
    }

    @Test
    fun `mare agrupa 48 leituras por dia`() {
        val porDia = TideTable(measurements = lerMare()).leiturasPorDia()
        assertEquals(30, porDia.size)
        assertTrue(porDia.values.all { it.size == 48 })
        assertEquals("00:00", porDia.getValue(1).first().timeStr)
    }

    private fun lerMare() =
        TideCsvParser.parse(File("src/main/assets/tides/mare_novembro_2026.csv").readText())
}
