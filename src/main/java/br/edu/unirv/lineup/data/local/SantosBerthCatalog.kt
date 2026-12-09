package br.edu.unirv.lineup.data.local

import br.edu.unirv.lineup.data.model.Berth
import br.edu.unirv.lineup.data.model.CargoCategory

/**
 * RF005: catálogo offline dos 60 berços portuários, com os mesmos ids, nomes, setores, calado,
 * categoria e ordem do LineupBackend (DataInitializerService.seedAll60BerthsAndVessels).
 * Gerado por laço sobre os grupos abaixo (14+10+9+8+5+4+3+3+2+1+1 = 60).
 */
object SantosBerthCatalog {

    private class Grupo(
        val prefixo: String,
        val setor: String,
        val calado: String,
        val categoria: CargoCategory,
        val nomes: List<String>
    )

    private val grupos = listOf(
        Grupo(
            "SV", "Corredor de Exportação / Macuco / Guarujá", "14.2m", CargoCategory.SOLID_VEG,
            listOf(
                "Berço 12A", "Berço 19", "Berço 20", "Berço 21", "Berço 38 (Corredor de Exportação)",
                "Berço 38A (Corredor de Exportação)", "Berço 39 (Corredor de Exportação)",
                "Berço 39A (Corredor de Exportação)", "TGG (Terminal de Granéis do Guarujá)",
                "TEAG (Terminal de Exportação de Açúcar)", "TEG (Terminal Exportador do Guarujá)",
                "TERMAG (Berço Externo)", "TES (Terminal Exportador de Santos)", "Cutrale (Ponta da Praia)"
            )
        ),
        Grupo(
            "CT", "Alamoa / Margem Esquerda / Conceiçãozinha", "15.0m", CargoCategory.CONTAINERS,
            listOf(
                "BTP 1 (Brasil Terminal Portuário)", "BTP 2 (Brasil Terminal Portuário)", "BTP 3 (Brasil Terminal Portuário)",
                "Santos Brasil (Tecon 1)", "Santos Brasil (Tecon 2)", "Santos Brasil (Tecon 3)", "Santos Brasil (Tecon 4)",
                "DP World Santos 1", "DP World Santos 2", "Ecoporto Santos (Valongo)"
            )
        ),
        Grupo(
            "CL", "Paquetá / Outeirinhos / Macuco", "13.8m", CargoCategory.PULP,
            listOf(
                "Berço 31 (Suzano / Paquetá)", "Berço 32 (Eldorado Brasil)", "Berço 33 (Bracell T33)",
                "Berço 34 (Fibria / Suzano)", "Berço 35 (Macuco Celulose)", "Berço 36 (Terminal Macuco)",
                "Berço 14 (Outeirinhos Celulose)", "Berço 15 (Outeirinhos Sul)", "DP World Celulose (Conceiçãozinha)"
            )
        ),
        Grupo(
            "LQ", "Ilha Barnabé / Alamoa", "13.2m", CargoCategory.LIQUID_CHEM,
            listOf(
                "Ilha Barnabé — Berço 1", "Ilha Barnabé — Berço 2", "Ilha Barnabé — Berço 3", "Ilha Barnabé — Berço 4 (Bocaina)",
                "Alemoa Líquidos — Berço 1", "Alemoa Líquidos — Berço 2", "Alemoa GLP / Transpetro", "Saboo Líquidos Químicos"
            )
        ),
        Grupo(
            "SD", "Ponta da Praia / TIPLAM Cubatão / Saboó", "14.0m", CargoCategory.STEEL,
            listOf(
                "TIPLAM / Usiminas — Berço Siderúrgico 1", "TIPLAM / Usiminas — Berço Siderúrgico 2",
                "Cubatão Siderurgia — Berço 3", "Saboo Siderúrgico — Berço 22", "Saboo Siderúrgico — Berço 23"
            )
        ),
        Grupo(
            "MN", "Outeirinhos / TIPLAM / Conceiçãozinha", "13.5m", CargoCategory.MINERAL,
            listOf(
                "Outeirinhos Fertilizantes — Berço 16", "Outeirinhos Minerais — Berço 17",
                "TIPLAM Fertilizantes — Berço 1", "Conceiçãozinha Sal & Enxofre — Berço 29"
            )
        ),
        Grupo(
            "SC", "Paquetá / Macuco", "13.0m", CargoCategory.CITRUS,
            listOf("Berço 29A — Citrosuco", "Berço 30 — Cutrale Sucos Cítricos", "Berço 32A — Louis Dreyfus Citrus")
        ),
        Grupo(
            "MP", "Cais do Saboó / Paquetá", "13.0m", CargoCategory.MULTIPURPOSE,
            listOf(
                "Berço Público Multipropósito 25 (Saboó)", "Berço Público Multipropósito 26 (Saboó)",
                "Berço Público Multipropósito 27 (Paquetá)"
            )
        ),
        Grupo(
            "VC", "Margem Esquerda (Guarujá)", "13.5m", CargoCategory.VEHICLES,
            listOf(
                "TEV 1 (Terminal de Exportação de Veículos - Margem Esquerda)",
                "TEV 2 (Terminal Ro-Ro Santos Brasil)"
            )
        ),
        Grupo(
            "PS", "Outeirinhos — Concais", "12.5m", CargoCategory.PASSENGERS,
            listOf("Concais (Terminal Marítimo de Passageiros Giusfredo Santini)")
        ),
        Grupo(
            "OF", "Valongo / Outeirinhos Offshore", "13.5m", CargoCategory.OFFSHORE,
            listOf("Base de Apoio Logístico Offshore (Pré-Sal Bacia de Santos)")
        )
    )

    /** Os 60 berços, sem atracações, na ordem do backend. */
    fun bercos(): List<Berth> {
        val resultado = ArrayList<Berth>(60)
        for (g in grupos) {
            g.nomes.forEachIndexed { i, nome ->
                val ordem = resultado.size + 1
                resultado.add(
                    Berth(
                        id = "%s-%02d".format(g.prefixo, i + 1),
                        name = "Berço %02d — %s".format(ordem, nome),
                        sectorName = g.setor,
                        maxDraft = g.calado,
                        category = g.categoria,
                        displayOrder = ordem
                    )
                )
            }
        }
        return resultado
    }
}
