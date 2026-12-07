package org.example.service;

import org.example.domain.highway.*;
import org.example.domain.port.*;
import org.example.domain.rail.*;
import org.example.repository.highway.*;
import org.example.repository.port.*;
import org.example.repository.rail.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.time.LocalDate;
import java.util.*;

@Component
public class DataInitializerService implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializerService.class);

    private final PortService portService;
    private final BerthRepository berthRepository;
    private final RegisteredVesselRepository vesselRepository;
    private final PortCargoCatalogRepository portCargoCatalogRepository;
    private final TideTableRepository tideTableRepository;

    private final RailService railService;
    private final RailTerminalBranchRepository railBranchRepository;
    private final RailAxisYardRepository railAxisYardRepository;
    private final LocomotiveRepository locomotiveRepository;
    private final WagonAllocationRepository wagonAllocationRepository;
    private final LocomotiveArrivalRepository locomotiveArrivalRepository;

    private final HighwaySectorRepository highwaySectorRepository;
    private final HighwayCargoRepository highwayCargoRepository;
    private final RegisteredTruckRepository registeredTruckRepository;
    private final HighwayLineRepository highwayLineRepository;

    public DataInitializerService(
        PortService portService,
        BerthRepository berthRepository,
        RegisteredVesselRepository vesselRepository,
        PortCargoCatalogRepository portCargoCatalogRepository,
        TideTableRepository tideTableRepository,
        RailService railService,
        RailTerminalBranchRepository railBranchRepository,
        RailAxisYardRepository railAxisYardRepository,
        LocomotiveRepository locomotiveRepository,
        WagonAllocationRepository wagonAllocationRepository,
        LocomotiveArrivalRepository locomotiveArrivalRepository,
        HighwaySectorRepository highwaySectorRepository,
        HighwayCargoRepository highwayCargoRepository,
        RegisteredTruckRepository registeredTruckRepository,
        HighwayLineRepository highwayLineRepository
    ) {
        this.portService = portService;
        this.berthRepository = berthRepository;
        this.vesselRepository = vesselRepository;
        this.portCargoCatalogRepository = portCargoCatalogRepository;
        this.tideTableRepository = tideTableRepository;
        this.railService = railService;
        this.railBranchRepository = railBranchRepository;
        this.railAxisYardRepository = railAxisYardRepository;
        this.locomotiveRepository = locomotiveRepository;
        this.wagonAllocationRepository = wagonAllocationRepository;
        this.locomotiveArrivalRepository = locomotiveArrivalRepository;
        this.highwaySectorRepository = highwaySectorRepository;
        this.highwayCargoRepository = highwayCargoRepository;
        this.registeredTruckRepository = registeredTruckRepository;
        this.highwayLineRepository = highwayLineRepository;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        if (berthRepository.count() > 0) {
            log.info("Banco de dados já inicializado.");
            return;
        }
        log.info("Inicializando dados do Gêmeo Digital do Porto de Santos (Portos, Ferrovia & Rodovia)...");

        TideTableEntity activeTide = seedTideTables();
        seedPortCargoCatalog();
        seedAll60BerthsAndVessels(activeTide);
        seedRailNetworkData();
        seedHighwayData();

        log.info("Dados inicializados com sucesso: {} berços, {} tábuas de marés, {} linhas rodoviárias.",
            berthRepository.count(), tideTableRepository.count(), highwayLineRepository.count());
    }

    private TideTableEntity seedTideTables() throws Exception {
        TideTableEntity nov = loadResourceTide("Novembro / 2026 (30 Dias)", "Novembro / 2026", "/tides/mare_novembro_2026.csv", true);
        loadResourceTide("Setembro / 2026 (30 Dias)", "Setembro / 2026", "/tides/mare_setembro_2026.csv", false);
        loadResourceTide("Junho / 2026 (30 Dias)", "Junho / 2026", "/tides/mare_junho_2026.csv", false);
        return nov;
    }

    private TideTableEntity loadResourceTide(String key, String label, String resourcePath, boolean active) throws Exception {
        try (InputStream is = getClass().getResourceAsStream(resourcePath)) {
            if (is == null) {
                throw new IllegalStateException("Recurso CSV de marés não encontrado: " + resourcePath);
            }
            return portService.parseAndSaveTideCsv(key, label, resourcePath, is, active);
        }
    }

    private void seedPortCargoCatalog() {
        List<PortCargoCatalogEntity> items = List.of(
            new PortCargoCatalogEntity("CRG-01", "Soja em Grãos (Exportação)", "⬆ Carga", CargoCategory.SOLID_VEG, "36.000 t/dia"),
            new PortCargoCatalogEntity("CRG-02", "Milho Granel Exportação", "⬆ Carga", CargoCategory.SOLID_VEG, "34.000 t/dia"),
            new PortCargoCatalogEntity("CRG-03", "Açúcar VHP / Cristal", "⬆ Carga", CargoCategory.SOLID_VEG, "28.000 t/dia"),
            new PortCargoCatalogEntity("CRG-04", "Trigo & Malte Importado", "⬇ Descarga", CargoCategory.SOLID_VEG, "18.500 t/dia"),
            new PortCargoCatalogEntity("CRG-05", "Cloreto de Potássio / MAP (Fertilizante)", "⬇ Descarga", CargoCategory.MINERAL, "16.000 t/dia"),
            new PortCargoCatalogEntity("CRG-06", "Enxofre & Sal Marinho Granel", "⬇ Descarga", CargoCategory.MINERAL, "15.000 t/dia"),
            new PortCargoCatalogEntity("CRG-07", "Contêineres Full / Reefer (TEUs)", "⬇⬆ Descarga & Carga", CargoCategory.CONTAINERS, "2.800 mov/dia"),
            new PortCargoCatalogEntity("CRG-08", "Celulose Fibra Curta (Fardos)", "⬆ Carga", CargoCategory.PULP, "22.000 t/dia"),
            new PortCargoCatalogEntity("CRG-09", "Diesel S10 / Gasolina / GLP / Químicos", "⬇⬆ Descarga & Carga", CargoCategory.LIQUID_CHEM, "24.000 t/dia"),
            new PortCargoCatalogEntity("CRG-10", "Suco de Laranja Concentrado (FCOJ)", "⬆ Carga", CargoCategory.CITRUS, "19.000 t/dia"),
            new PortCargoCatalogEntity("CRG-11", "Bobinas, Chapas e Produtos Siderúrgicos", "⬇⬆ Descarga & Carga", CargoCategory.STEEL, "12.500 t/dia"),
            new PortCargoCatalogEntity("CRG-12", "Veículos Automotores & Máquinas (Ro-Ro)", "⬇⬆ Descarga & Carga", CargoCategory.VEHICLES, "1.800 unid/dia"),
            new PortCargoCatalogEntity("CRG-13", "Carga de Projeto & Multicargas Geral", "⬇⬆ Descarga & Carga", CargoCategory.MULTIPURPOSE, "8.500 t/dia"),
            new PortCargoCatalogEntity("CRG-14", "Bagagem & Suprimento Cruzeiros (CONCAIS)", "⬇⬆ Descarga & Carga", CargoCategory.PASSENGERS, "4.500 pax/dia"),
            new PortCargoCatalogEntity("CRG-15", "Tubos Flexíveis & Suprimento Offshore", "⬇⬆ Descarga & Carga", CargoCategory.OFFSHORE, "6.000 t/dia")
        );
        portCargoCatalogRepository.saveAll(items);
    }

    private void seedAll60BerthsAndVessels(TideTableEntity initialTideTable) {
        Set<Integer> lowTideDays = initialTideTable.computeLowTideDays();
        List<BerthEntity> berths = new ArrayList<>(60);
        Random rng = new Random(20261104L);

        // 1. Granéis sólidos vegetais (14 berços)
        String[] vegCodes = {
            "Berço 12A", "Berço 19", "Berço 20", "Berço 21", "Berço 38 (Corredor de Exportação)",
            "Berço 38A (Corredor de Exportação)", "Berço 39 (Corredor de Exportação)",
            "Berço 39A (Corredor de Exportação)", "TGG (Terminal de Granéis do Guarujá)",
            "TEAG (Terminal de Exportação de Açúcar)", "TEG (Terminal Exportador do Guarujá)",
            "TERMAG (Berço Externo)", "TES (Terminal Exportador de Santos)", "Cutrale (Ponta da Praia)"
        };
        String[] vegUnload = {"Trigo Importação", "Malte de Cevada", "Milho Granel", "Fertilizante Agrícola", "Nenhum (Lastro)"};
        String[] vegLoad = {"Soja em Grãos", "Milho Exportação", "Farelo de Soja", "Açúcar VHP", "Soja Transgênica"};
        String[] vegShips = {
            "MV Atlantic Star", "MV Ocean Pioneer", "MV Nordic Trader", "MV Brasil Express",
            "MV Star Gran", "MV Bulk Santos", "MV Panamax Ceres", "MV Golden Grain",
            "MV Pacific Harvest", "MV Southern Cross", "MV Agro Pride", "MV Pampa Bulk"
        };

        for (int i = 0; i < 14; i++) {
            int order = berths.size() + 1;
            String id = String.format("SV-%02d", i + 1);
            String name = String.format("Berço %02d — %s", order, vegCodes[i]);
            BerthEntity b = new BerthEntity(id, name, "Corredor de Exportação / Macuco / Guarujá", "14.2m", CargoCategory.SOLID_VEG, order);

            if (i == 0) {
                addIfValid(b, new ShipScheduleEntity("MV Atlantic Star", "Trigo Importação", "Soja em Grãos", 68500, 2.0, 10.0, "#e74c3c", "Operando"), lowTideDays);
                addIfValid(b, new ShipScheduleEntity("MV Ocean Pioneer", "Malte de Cevada", "Milho Exportação", 52000, 17.0, 19.0, "#e74c3c", "Prioridade"), lowTideDays);
                addIfValid(b, new ShipScheduleEntity("MV Nordic Trader", "Fertilizante Agrícola", "Farelo de Soja", 49000, 20.0, 22.0, "#e67e22", "Programado"), lowTideDays);
                addIfValid(b, new ShipScheduleEntity("MV Brasil Express", "Trigo Argentino", "Açúcar VHP", 61000, 25.0, 29.0, "#2ecc71", "Confirmado"), lowTideDays);
            } else {
                populateMockShips(b, rng, vegShips, vegUnload, vegLoad, 45000, 75000, lowTideDays);
            }
            berths.add(b);
        }

        // 2. Contêineres (10 berços)
        String[] contCodes = {
            "BTP 1 (Brasil Terminal Portuário)", "BTP 2 (Brasil Terminal Portuário)", "BTP 3 (Brasil Terminal Portuário)",
            "Santos Brasil (Tecon 1)", "Santos Brasil (Tecon 2)", "Santos Brasil (Tecon 3)", "Santos Brasil (Tecon 4)",
            "DP World Santos 1", "DP World Santos 2", "Ecoporto Santos (Valongo)"
        };
        String[] contUnload = {"Contêineres Importação (Eletrônicos/Autopeças)", "Contêineres Químicos & Insumos", "Contêineres Vazios Reposição", "Contêineres Maquinário Industrial"};
        String[] contLoad = {"Contêineres Reefer (Carnes/Frutas)", "Contêineres Café & Algodão (TEU)", "Contêineres Manufaturados Export", "Cabotagem Manaus/Suape (TEU)"};
        String[] contShips = {
            "MSC Valparaíso", "Maersk Santos", "CMA CGM Amazonas", "Hapag-Lloyd Rio",
            "ONE Iguaçu", "Evergreen Express", "COSCO Shipping Brazil", "ZIM Atlântico",
            "Log-In Polaris", "Mercosul Suape"
        };

        for (int i = 0; i < 10; i++) {
            int order = berths.size() + 1;
            String id = String.format("CT-%02d", i + 1);
            String name = String.format("Berço %02d — %s", order, contCodes[i]);
            BerthEntity b = new BerthEntity(id, name, "Alamoa / Margem Esquerda / Conceiçãozinha", "15.0m", CargoCategory.CONTAINERS, order);
            populateMockShips(b, rng, contShips, contUnload, contLoad, 55000, 110000, lowTideDays);
            berths.add(b);
        }

        // 3. Celulose (9 berços)
        String[] pulpCodes = {
            "Berço 31 (Suzano / Paquetá)", "Berço 32 (Eldorado Brasil)", "Berço 33 (Bracell T33)",
            "Berço 34 (Fibria / Suzano)", "Berço 35 (Macuco Celulose)", "Berço 36 (Terminal Macuco)",
            "Berço 14 (Outeirinhos Celulose)", "Berço 15 (Outeirinhos Sul)", "DP World Celulose (Conceiçãozinha)"
        };
        String[] pulpUnload = {"Insumos Químicos de Branqueamento", "Bobinas de Papel Imprensa", "Equipamentos Florestais", "Nenhum (Lastro)"};
        String[] pulpLoad = {"Celulose Fibra Curta (Eucalipto)", "Celulose Fibra Longa", "Fardos de Celulose Exportação", "Papel Kraftliner Bobinas"};
        String[] pulpShips = {
            "MV Emerald Sea", "MV Saga Wind", "MV Star Lygra", "MV Grieg Bergen",
            "MV Pulp Carrier I", "MV Suzano Horizon", "MV Klabin Spirit", "MV Saga Fram"
        };

        for (int i = 0; i < 9; i++) {
            int order = berths.size() + 1;
            String id = String.format("CL-%02d", i + 1);
            String name = String.format("Berço %02d — %s", order, pulpCodes[i]);
            BerthEntity b = new BerthEntity(id, name, "Paquetá / Outeirinhos / Macuco", "13.8m", CargoCategory.PULP, order);
            populateMockShips(b, rng, pulpShips, pulpUnload, pulpLoad, 38000, 65000, lowTideDays);
            berths.add(b);
        }

        // 4. Líquidos Químicos/Combustíveis (8 berços)
        String[] liqCodes = {
            "Ilha Barnabé — Berço 1", "Ilha Barnabé — Berço 2", "Ilha Barnabé — Berço 3", "Ilha Barnabé — Berço 4 (Bocaina)",
            "Alemoa Líquidos — Berço 1", "Alemoa Líquidos — Berço 2", "Alemoa GLP / Transpetro", "Saboo Líquidos Químicos"
        };
        String[] liqUnload = {"Óleo Diesel S10 Importado", "Soda Cáustica Líquida", "Metanol & Solventes", "GLP (Gás Liquefeito)", "Nafta Petroquímica"};
        String[] liqLoad = {"Etanol Anidro Exportação", "Óleo Combustível Marítimo (Bunker)", "Biodiesel B100", "Óleo Vegetal Refinado"};
        String[] liqShips = {
            "MT Chemical Pioneer", "MT Stolt Santos", "MT Bow Triumph", "MT Transpetro Atlântico",
            "MT Flumar Brasil", "MT Odfjell Spirit", "MT Petro Tanker", "MT Alamoa Star"
        };

        for (int i = 0; i < 8; i++) {
            int order = berths.size() + 1;
            String id = String.format("LQ-%02d", i + 1);
            String name = String.format("Berço %02d — %s", order, liqCodes[i]);
            BerthEntity b = new BerthEntity(id, name, "Ilha Barnabé / Alamoa", "13.2m", CargoCategory.LIQUID_CHEM, order);
            populateMockShips(b, rng, liqShips, liqUnload, liqLoad, 25000, 52000, lowTideDays);
            berths.add(b);
        }

        // 5. Produtos siderúrgicos (5 berços)
        String[] steelCodes = {
            "TIPLAM / Usiminas — Berço Siderúrgico 1", "TIPLAM / Usiminas — Berço Siderúrgico 2",
            "Cubatão Siderurgia — Berço 3", "Saboo Siderúrgico — Berço 22", "Saboo Siderúrgico — Berço 23"
        };
        String[] steelUnload = {"Carvão Metalúrgico (Coque)", "Trilhos Ferroviários Importados", "Chapas Grossas de Aço", "Sucata Metálica"};
        String[] steelLoad = {"Bobinas de Aço Laminado", "Placas de Aço Exportação", "Vergalhões e Perfis Estruturais", "Fio-Máquina Siderúrgico"};
        String[] steelShips = {
            "MV Steel Navigator", "MV Usiminas Pride", "MV Gerdau Spirit", "MV Iron Voyager", "MV Atlantic Forge"
        };

        for (int i = 0; i < 5; i++) {
            int order = berths.size() + 1;
            String id = String.format("SD-%02d", i + 1);
            String name = String.format("Berço %02d — %s", order, steelCodes[i]);
            BerthEntity b = new BerthEntity(id, name, "Ponta da Praia / TIPLAM Cubatão / Saboó", "14.0m", CargoCategory.STEEL, order);
            populateMockShips(b, rng, steelShips, steelUnload, steelLoad, 32000, 58000, lowTideDays);
            berths.add(b);
        }

        // 6. Granéis minerais (4 berços)
        String[] minCodes = {
            "Outeirinhos Fertilizantes — Berço 16", "Outeirinhos Minerais — Berço 17",
            "TIPLAM Fertilizantes — Berço 1", "Conceiçãozinha Sal & Enxofre — Berço 29"
        };
        String[] minUnload = {"Cloreto de Potássio (Fertilizante KCl)", "Ureia Granulada", "Enxofre a Granel", "Sal Marinho Industrial", "Fosfato (MAP/DAP)"};
        String[] minLoad = {"Minério de Bauxita", "Calcário Agrícola", "Gesso Agrícola", "Nenhum (Saída em Lastro)"};
        String[] minShips = {
            "MV Golden Horizon", "MV Mineral Express", "MV Potash Star", "MV Sulfur Queen", "MV Salt Carrier"
        };

        for (int i = 0; i < 4; i++) {
            int order = berths.size() + 1;
            String id = String.format("MN-%02d", i + 1);
            String name = String.format("Berço %02d — %s", order, minCodes[i]);
            BerthEntity b = new BerthEntity(id, name, "Outeirinhos / TIPLAM / Conceiçãozinha", "13.5m", CargoCategory.MINERAL, order);
            populateMockShips(b, rng, minShips, minUnload, minLoad, 35000, 62000, lowTideDays);
            berths.add(b);
        }

        // 7. Sucos cítricos (3 berços)
        String[] citrusCodes = {
            "Berço 29A — Citrosuco", "Berço 30 — Cutrale Sucos Cítricos", "Berço 32A — Louis Dreyfus Citrus"
        };
        String[] citrusUnload = {"Tambores Assépticos Vazios", "Insumos de Refrigeração", "Nenhum (Lastro)"};
        String[] citrusLoad = {"Suco de Laranja Concentrado (FCOJ)", "Suco Cítrico NFC Refrigerado", "Óleo Essencial Cítrico & D-Limoneno"};
        String[] citrusShips = {
            "MV Orange Sun", "MV Citrus Blossom", "MV Carlos Fischer", "MV Ouro Verde"
        };

        for (int i = 0; i < 3; i++) {
            int order = berths.size() + 1;
            String id = String.format("SC-%02d", i + 1);
            String name = String.format("Berço %02d — %s", order, citrusCodes[i]);
            BerthEntity b = new BerthEntity(id, name, "Paquetá / Macuco", "13.0m", CargoCategory.CITRUS, order);
            populateMockShips(b, rng, citrusShips, citrusUnload, citrusLoad, 28000, 44000, lowTideDays);
            berths.add(b);
        }

        // 8. Multipropósito (3 berços)
        String[] multiCodes = {
            "Berço Público Multipropósito 25 (Saboó)", "Berço Público Multipropósito 26 (Saboó)", "Berço Público Multipropósito 27 (Paquetá)"
        };
        String[] multiUnload = {"Transformadores & Turbinas Eólicas", "Equipamentos Industriais Pesados", "Bobinas e Cabos Submarinos"};
        String[] multiLoad = {"Carga Geral Solta & Projeto", "Big Bags de Açúcar/Café", "Tubos e Estruturas Metálicas"};
        String[] multiShips = {
            "MV Sun Coast", "MV Multi Trader", "MV Santos Explorer", "MV Global Carrier"
        };

        for (int i = 0; i < 3; i++) {
            int order = berths.size() + 1;
            String id = String.format("MP-%02d", i + 1);
            String name = String.format("Berço %02d — %s", order, multiCodes[i]);
            BerthEntity b = new BerthEntity(id, name, "Cais do Saboó / Paquetá", "13.0m", CargoCategory.MULTIPURPOSE, order);
            populateMockShips(b, rng, multiShips, multiUnload, multiLoad, 20000, 46000, lowTideDays);
            berths.add(b);
        }

        // 9. Veículos (2 berços)
        String[] vehCodes = {
            "TEV 1 (Terminal de Exportação de Veículos - Margem Esquerda)",
            "TEV 2 (Terminal Ro-Ro Santos Brasil)"
        };
        String[] vehUnload = {"Veículos Elétricos/Híbridos Importados", "Caminhões & Escavadeiras Importadas"};
        String[] vehLoad = {"Automóveis Exportação (Ro-Ro)", "Tratores, Colheitadeiras & Ônibus"};
        String[] vehShips = {
            "MV Höegh Target", "MV Wallenius Wilhelmsen", "MV Glovis Crown", "MV Grande Brasile"
        };

        for (int i = 0; i < 2; i++) {
            int order = berths.size() + 1;
            String id = String.format("VC-%02d", i + 1);
            String name = String.format("Berço %02d — %s", order, vehCodes[i]);
            BerthEntity b = new BerthEntity(id, name, "Margem Esquerda (Guarujá)", "13.5m", CargoCategory.VEHICLES, order);
            populateMockShips(b, rng, vehShips, vehUnload, vehLoad, 18000, 35000, lowTideDays);
            berths.add(b);
        }

        // 10. Passageiros (1 berço)
        int passOrder = berths.size() + 1;
        BerthEntity passBerth = new BerthEntity(
            "PS-01",
            String.format("Berço %02d — Concais (Terminal Marítimo de Passageiros Giusfredo Santini)", passOrder),
            "Outeirinhos — Concais",
            "12.5m",
            CargoCategory.PASSENGERS,
            passOrder
        );
        addIfValid(passBerth, new ShipScheduleEntity("MSC Grandiosa", "Desembarque Passageiros (4.900 pax)", "Embarque Cruzeiro Sul (5.200 pax)", 181000, 3.0, 6.0, "#2ecc71", "Confirmado"), lowTideDays);
        addIfValid(passBerth, new ShipScheduleEntity("Costa Diadema", "Desembarque Turistas (4.200 pax)", "Embarque Roteiro Nordeste (4.500 pax)", 132500, 7.0, 10.0, "#e67e22", "Programado"), lowTideDays);
        addIfValid(passBerth, new ShipScheduleEntity("MSC Seaview", "Desembarque Passageiros (4.800 pax)", "Embarque Cruzeiro Prata (5.000 pax)", 153500, 18.0, 21.0, "#2ecc71", "Confirmado"), lowTideDays);
        berths.add(passBerth);

        // 11. Carga offshore (1 berço)
        int offOrder = berths.size() + 1;
        BerthEntity offshoreBerth = new BerthEntity(
            "OF-01",
            String.format("Berço %02d — Base de Apoio Logístico Offshore (Pré-Sal Bacia de Santos)", offOrder),
            "Valongo / Outeirinhos Offshore",
            "13.5m",
            CargoCategory.OFFSHORE,
            offOrder
        );
        addIfValid(offshoreBerth, new ShipScheduleEntity("PLSV Skandi Santos", "Bobinas Vazias & Equip. Subsea", "Dutos Flexíveis & Umbilicais Offshore", 24000, 2.0, 8.0, "#e74c3c", "Operando"), lowTideDays);
        addIfValid(offshoreBerth, new ShipScheduleEntity("PSV Bram Offshore", "Contentores Retorno de Plataforma", "Suprimento de Plataformas & Diesel (Pré-Sal)", 14500, 17.0, 21.0, "#2ecc71", "Confirmado"), lowTideDays);
        addIfValid(offshoreBerth, new ShipScheduleEntity("AHTS Far Scout", "Amarras & Âncoras de Manutenção", "Árvores de Natal Molhadas (ANM)", 19000, 25.0, 29.0, "#e67e22", "Programado"), lowTideDays);
        berths.add(offshoreBerth);

        berthRepository.saveAll(berths);

        // Popula catálogo de navios a partir das atracações geradas
        Set<String> seenNames = new LinkedHashSet<>();
        int imoSeq = 9810100;
        List<RegisteredVesselEntity> vessels = new ArrayList<>();
        for (BerthEntity b : berths) {
            for (ShipScheduleEntity s : b.getSchedules()) {
                if (seenNames.add(s.getShipName())) {
                    vessels.add(new RegisteredVesselEntity(
                        "IMO-" + (imoSeq++),
                        s.getShipName(),
                        inferVesselClass(b.getCategory()),
                        b.getMaxDraft(),
                        s.getTonnage(),
                        s.getUnloadingProduct(),
                        s.getLoadingProduct()
                    ));
                }
            }
        }
        vesselRepository.saveAll(vessels);
    }

    private void addIfValid(BerthEntity berth, ShipScheduleEntity ship, Set<Integer> lowTideDays) {
        if (berth.isValidPeriod(ship.getStartDay(), ship.getEndDay(), null, lowTideDays)) {
            berth.addScheduleInternal(ship);
        } else {
            double[] slot = berth.findFirstAvailableSlot(ship.getDurationDays(), lowTideDays);
            if (slot != null) {
                ship.setStartDay(slot[0]);
                ship.setEndDay(slot[1]);
                berth.addScheduleInternal(ship);
            }
        }
    }

    private void populateMockShips(
        BerthEntity berth,
        Random rng,
        String[] shipNames,
        String[] unloadProducts,
        String[] loadProducts,
        int minTons,
        int maxTons,
        Set<Integer> lowTideDays
    ) {
        String[] colors = {"#e74c3c", "#2ecc71", "#e67e22"};
        String[] statuses = {"Prioridade", "Confirmado", "Programado"};

        int targetShips = 2 + rng.nextInt(2);
        int currentDay = 1 + rng.nextInt(3);
        int placed = 0;

        while (placed < targetShips && currentDay <= 28) {
            int duration = 2 + rng.nextInt(4);
            int endDay = Math.min(29, currentDay + duration);

            if (berth.isValidPeriod(currentDay, endDay, null, lowTideDays)) {
                String sName = shipNames[(Math.abs(berth.getId().hashCode()) + placed * 3) % shipNames.length] + " " + (10 + rng.nextInt(89));
                String unloadProd = unloadProducts[rng.nextInt(unloadProducts.length)];
                String loadProd = loadProducts[rng.nextInt(loadProducts.length)];
                int tons = minTons + rng.nextInt(Math.max(1, maxTons - minTons));
                int cIdx = rng.nextInt(colors.length);

                berth.addScheduleInternal(new ShipScheduleEntity(
                    sName, unloadProd, loadProd, tons, currentDay, endDay, colors[cIdx], statuses[cIdx]
                ));
                placed++;
                currentDay = endDay + 1 + rng.nextInt(3);
            } else {
                currentDay++;
            }
        }
    }

    private String inferVesselClass(CargoCategory cat) {
        return switch (cat) {
            case SOLID_VEG -> "Panamax Graneleiro (Bulk Carrier)";
            case CONTAINERS -> "Post-Panamax Porta-Contêineres";
            case PULP -> "Handymax Especializado Celulose";
            case LIQUID_CHEM -> "MR2 / Suezmax Navio-Tanque";
            case STEEL -> "Supramax Siderúrgico";
            case MINERAL -> "Kamsarmax Graneleiro Mineral";
            case CITRUS -> "Reefer Tanker Suco Cítrico";
            case MULTIPURPOSE -> "Multipurpose General Cargo";
            case VEHICLES -> "PCTC Roll-on / Roll-off (Ro-Ro)";
            case PASSENGERS -> "Transatlântico de Cruzeiro";
            case OFFSHORE -> "AHTS / PSV Suprimento Offshore";
        };
    }

    private void seedRailNetworkData() {
        List<RailTerminalBranchEntity> branches = List.of(
            new RailTerminalBranchEntity("RAMAL-01 (AMV-12)", "Moega Subterrânea T39 — Corredor de Exportação", "Margem Direita (Outeirinhos)", "Moega Dupla Subterrânea (Fluxo Contínuo)", "Soja & Milho Granel", 420, true, 0.28),
            new RailTerminalBranchEntity("RAMAL-02 (AMV-24)", "Moega Subterrânea TES / Cofco", "Margem Direita (Outeirinhos)", "Moega Subterrânea Alta Capacidade", "Soja, Farelo & Açúcar VHP", 380, true, 0.38),
            new RailTerminalBranchEntity("RAMAL-03 (AMV-41)", "Terminal Celulose Outeirinhos (T14/T15)", "Margem Direita (Outeirinhos)", "Desvio Interno Coberto (Fardos)", "Celulose Eucalipto", 260, true, 0.48),
            new RailTerminalBranchEntity("RAMAL-04 (AMV-58)", "Terminal Fertilizantes Outeirinhos (T16/T17)", "Margem Direita (Outeirinhos)", "Moega Reversa / Carregamento Retorno", "Cloreto de Potássio / Fosfato", 280, true, 0.58),
            new RailTerminalBranchEntity("RAMAL-05 (AMV-73)", "Moega Açucareira Macuco / TEAG", "Margem Direita (Macuco)", "Moega Subterrânea Automatizada", "Açúcar VHP Granel", 340, true, 0.68),
            new RailTerminalBranchEntity("PATIO-CG (AMV-90)", "Pátio de Manobra Campo Grande / Areais", "Retaguarda FIPS", "6 Novos Pátios de Triagem (Supertrens 2,4 km)", "Triagem MRS & Rumo", 840, true, 0.14),
            new RailTerminalBranchEntity("PATIO-CZ (AMV-115)", "Pátio Conceiçãozinha / TGG / TEG", "Margem Esquerda (Guarujá)", "Anel Ferroviário Margem Esquerda", "Grãos & Contêineres", 560, true, 0.82)
        );
        railBranchRepository.saveAll(branches);

        List<RailAxisYardEntity> axesAndYards = List.of(
            new RailAxisYardEntity("EIXO-MRS-01", "Descida da Serra — Cremalheira Paranapiacaba", "Eixo Tronco (Serra do Mar)", "MRS Logística", "2,4 km (140 vagões)", 24, "Operacional (Fluxo Contínuo)"),
            new RailAxisYardEntity("EIXO-RUMO-02", "Ramal Mairinque–Santos (Via Embu-Guaçu)", "Eixo Tronco (Serra do Mar)", "Rumo Logística", "2,4 km (140 vagões)", 28, "Operacional (Fluxo Contínuo)"),
            new RailAxisYardEntity("PATIO-FIPS-CG", "Pátio de Triagem Campo Grande", "Pátio de Recepção & Triagem FIPS", "Consórcio FIPS", "2,4 km (Supertrens)", 22, "Ativo (Recebendo Supertrens)"),
            new RailAxisYardEntity("PATIO-FIPS-AR", "Pátio de Manobra Areais / Cubatão", "Pátio de Triagem & Retaguarda FIPS", "Consórcio FIPS", "2,4 km (Supertrens)", 18, "Ativo (Alimentando Pera)"),
            new RailAxisYardEntity("PATIO-FIPS-OT", "Anel da Pera Ferroviária de Outeirinhos", "Loop Contínuo de Via Única (Margem Direita)", "Consórcio FIPS", "2,4 km (Via Única)", 19, "Ativo (Circuito Principal)"),
            new RailAxisYardEntity("PATIO-FIPS-CZ", "Pátio Ferroviário Conceiçãozinha (Guarujá)", "Pátio Terminal Margem Esquerda", "Consórcio FIPS", "2,1 km (120 vagões)", 15, "Ativo (Margem Esquerda)")
        );
        railAxisYardRepository.saveAll(axesAndYards);

        LocomotiveEntity loc1 = new LocomotiveEntity("LOC-9042 (RUMO-MT-01)", "Wabtec ES44ACi • 4.500 HP", "Rumo Logística (Mairinque–Santos)");
        loc1.addWagon(new WagonEntity("HPT-9042-001", "Soja em Grãos (Exportação)", "105,0 ton (Hopper HPT)", "Terminal Rondonópolis (MT) — Rumo", "Moega Subterrânea T39 — Outeirinhos (Santos)"));
        loc1.addWagon(new WagonEntity("HPT-9042-002", "Soja em Grãos (Exportação)", "105,0 ton (Hopper HPT)", "Terminal Rondonópolis (MT) — Rumo", "Moega Subterrânea T39 — Outeirinhos (Santos)"));
        loc1.addWagon(new WagonEntity("HPT-9042-003", "Farelo de Soja Peletizado", "100,0 ton (Hopper HPT)", "Terminal Rondonópolis (MT) — Rumo", "Moega Subterrânea TES / Cofco — Outeirinhos"));
        loc1.addWagon(new WagonEntity("HPT-9042-004", "Milho Granel Exportação", "105,0 ton (Hopper HPT)", "Terminal Lucas do Rio Verde (MT) — Rumo", "Moega Subterrânea T39 — Outeirinhos (Santos)"));
        loc1.addWagon(new WagonEntity("HPT-9042-005", "Milho Granel Exportação", "105,0 ton (Hopper HPT)", "Terminal Lucas do Rio Verde (MT) — Rumo", "Moega Subterrânea T39 — Outeirinhos (Santos)"));
        loc1.addWagon(new WagonEntity("FHT-9042-006", "Açúcar VHP Granel", "98,5 ton (Graneleiro FHT)", "Terminal Iturama / Fernandópolis (SP) — Rumo", "Moega Açucareira Macuco / TEAG (Santos)"));
        loc1.addWagon(new WagonEntity("HPT-9042-007", "Cloreto de Potássio (Retorno Interior)", "102,0 ton (Hopper Reverso)", "Terminal Fertilizantes T16/T17 — Outeirinhos", "Terminal Rondonópolis (MT) — Rumo"));

        LocomotiveEntity loc2 = new LocomotiveEntity("LOC-7710 (MRS-CR-02)", "Stadler He 4/4 Cremalheira • 6.700 HP", "MRS Logística (Paranapiacaba)");
        loc2.addWagon(new WagonEntity("FHT-7710-001", "Açúcar VHP Granel", "100,0 ton (Hopper Açucareiro)", "Terminal Uberaba (MG) — MRS", "Moega Subterrânea TES / Cofco — Outeirinhos"));
        loc2.addWagon(new WagonEntity("FHT-7710-002", "Açúcar VHP Granel", "100,0 ton (Hopper Açucareiro)", "Terminal Uberaba (MG) — MRS", "Moega Açucareira Macuco / TEAG (Santos)"));
        loc2.addWagon(new WagonEntity("FBC-7710-003", "Celulose Fibra Curta (Eucalipto)", "94,0 ton (Vagão Fechado FBC)", "Terminal Pederneiras / Interior SP — MRS", "Terminal Celulose Outeirinhos (T14/T15)"));
        loc2.addWagon(new WagonEntity("FBC-7710-004", "Celulose Fibra Curta (Eucalipto)", "94,0 ton (Vagão Fechado FBC)", "Terminal Pederneiras / Interior SP — MRS", "Terminal Celulose Outeirinhos (T14/T15)"));
        loc2.addWagon(new WagonEntity("GDT-7710-005", "Bobinas Siderúrgicas Laminadas", "110,0 ton (Gôndola Siderúrgica)", "Terminal Vale do Paraíba / MG — MRS", "Pátio Conceiçãozinha / Saboó (Santos)"));
        loc2.addWagon(new WagonEntity("TQT-7710-006", "Óleo Combustível / Etanol Anidro", "92,0 ton (Vagão Tanque TQT)", "Terminal Paulínia (REPLAN - SP) — MRS", "Terminal Líquidos Alemoa / Barnabé (Santos)"));

        LocomotiveEntity loc3 = new LocomotiveEntity("LOC-8815 (RUMO-GO-03)", "GE AC44i • 4.400 HP", "Rumo Logística (Mairinque–Santos)");
        loc3.addWagon(new WagonEntity("HPT-8815-001", "Milho Granel Exportação", "105,0 ton (Hopper HPT)", "Terminal Rio Verde (GO) — Rumo", "Moega Subterrânea T39 — Outeirinhos (Santos)"));
        loc3.addWagon(new WagonEntity("HPT-8815-002", "Milho Granel Exportação", "105,0 ton (Hopper HPT)", "Terminal Rio Verde (GO) — Rumo", "Moega Subterrânea T39 — Outeirinhos (Santos)"));
        loc3.addWagon(new WagonEntity("HPT-8815-003", "Soja em Grãos (Exportação)", "105,0 ton (Hopper HPT)", "Terminal São Simão (GO) — Rumo", "Moega Subterrânea TES / Cofco — Outeirinhos"));
        loc3.addWagon(new WagonEntity("HPT-8815-004", "Fosfato Monoamônico (MAP - Retorno)", "102,0 ton (Hopper Reverso)", "Terminal Fertilizantes T16/T17 — Outeirinhos", "Terminal Rio Verde (GO) — Rumo"));

        locomotiveRepository.saveAll(List.of(loc1, loc2, loc3));

        wagonAllocationRepository.saveAll(List.of(
            new WagonAllocationEntity("ALC-001", "LOC-9042 (RUMO-MT-01)", "Posição #001", "HPT-9042-001", "Soja em Grãos (Exportação)", "105,0 ton (Hopper HPT)", "Terminal Rondonópolis (MT) — Rumo", "Moega Subterrânea T39 — Outeirinhos (Santos)"),
            new WagonAllocationEntity("ALC-002", "LOC-9042 (RUMO-MT-01)", "Posição #002", "HPT-9042-002", "Soja em Grãos (Exportação)", "105,0 ton (Hopper HPT)", "Terminal Rondonópolis (MT) — Rumo", "Moega Subterrânea T39 — Outeirinhos (Santos)"),
            new WagonAllocationEntity("ALC-003", "LOC-9042 (RUMO-MT-01)", "Posição #003", "HPT-9042-003", "Farelo de Soja Peletizado", "100,0 ton (Hopper HPT)", "Terminal Rondonópolis (MT) — Rumo", "Moega Subterrânea TES / Cofco — Outeirinhos"),
            new WagonAllocationEntity("ALC-004", "LOC-7710 (MRS-CR-02)", "Posição #001", "FHT-7710-001", "Açúcar VHP Granel", "100,0 ton (Hopper Açucareiro)", "Terminal Uberaba (MG) — MRS", "Moega Subterrânea TES / Cofco — Outeirinhos"),
            new WagonAllocationEntity("ALC-005", "LOC-7710 (MRS-CR-02)", "Posição #002", "FBC-7710-003", "Celulose Fibra Curta (Eucalipto)", "94,0 ton (Vagão Fechado FBC)", "Terminal Pederneiras / Interior SP — MRS", "Terminal Celulose Outeirinhos (T14/T15)"),
            new WagonAllocationEntity("ALC-006", "LOC-8815 (RUMO-GO-03)", "Posição #001", "HPT-8815-001", "Milho Granel Exportação", "105,0 ton (Hopper HPT)", "Terminal Rio Verde (GO) — Rumo", "Moega Subterrânea T39 — Outeirinhos (Santos)"),
            new WagonAllocationEntity("ALC-007", "LOC-8815 (RUMO-GO-03)", "Posição #002", "HPT-8815-004", "Fosfato Monoamônico (MAP - Retorno)", "102,0 ton (Hopper Reverso)", "Terminal Fertilizantes T16/T17 — Outeirinhos", "Terminal Rio Verde (GO) — Rumo")
        ));

        locomotiveArrivalRepository.saveAll(List.of(
            new LocomotiveArrivalEntity("ARR-101", "LOC-9042 • Wabtec ES44ACi (RUMO-MT-0401)", "Rumo Logística (Ramal Mairinque–Santos)", "04/11/2026", "00:00", "04:00", "Soja em Grãos (Exportação)", "140 vagões HPT • 14.000 t", "Terminal Rondonópolis (MT) — Rumo", "Moega Subterrânea T39 — Outeirinhos (Pera)", "Concluída / Escoada"),
            new LocomotiveArrivalEntity("ARR-102", "LOC-7710 • Stadler He 4/4 (MRS-MG-0402)", "MRS Logística (Cremalheira Paranapiacaba)", "04/11/2026", "04:00", "08:00", "Açúcar VHP & Farelo de Soja", "136 vagões FHT • 13.600 t", "Terminal Uberaba (MG) / Paulínia — MRS", "Moega Subterrânea TES / Cofco — Outeirinhos", "Concluída / Escoada"),
            new LocomotiveArrivalEntity("ARR-103", "LOC-8815 • GE AC44i (RUMO-GO-0403)", "Rumo Logística (Ramal Mairinque–Santos)", "04/11/2026", "08:00", "12:00", "Milho Granel Exportação", "140 vagões HPT • 14.200 t", "Terminal Rio Verde (GO) — Rumo", "Moega Açucareira Macuco / TEAG (Pera)", "Ocupando a Pera (Em Operação)"),
            new LocomotiveArrivalEntity("ARR-104", "LOC-6520 • EMD SD70ACe (MRS-SP-0404)", "MRS Logística (Cremalheira Paranapiacaba)", "04/11/2026", "12:00", "16:00", "Celulose Fibra Curta (Eucalipto)", "128 vagões FBC • 12.400 t", "Terminal Pederneiras / Interior SP — MRS", "Terminal Celulose Outeirinhos (T14/T15)", "Em Aproximação (Descendo a Serra)"),
            new LocomotiveArrivalEntity("ARR-105", "LOC-9180 • Wabtec ES44ACi (RUMO-MT-0405)", "Rumo Logística (Ramal Mairinque–Santos)", "04/11/2026", "16:00", "20:00", "Farelo de Soja & Soja em Grãos", "140 vagões HPT • 14.100 t", "Terminal Sorriso / Lucas do Rio Verde (MT)", "Moega Subterrânea T39 — Outeirinhos (Pera)", "Programada"),
            new LocomotiveArrivalEntity("ARR-106", "LOC-7890 • Stadler He 4/4 (MRS-PL-0406)", "MRS Logística (Cremalheira Paranapiacaba)", "04/11/2026", "20:00", "23:59", "Açúcar VHP / Retorno Fertilizante KCl", "132 vagões HPT • 13.100 t", "Terminal Paulínia / Triângulo Mineiro — MRS", "Terminal Fertilizantes Outeirinhos (T16/T17)", "Programada")
        ));

        railService.generateDefaultTrainSchedulesForDate(LocalDate.of(2026, 11, 4));
    }

    private void seedHighwayData() {
        highwaySectorRepository.saveAll(List.of(
            new HighwaySectorEntity("SET-01", "Setor 1 • Gates Outeirinhos (T39/TES)", "Via Anchieta (SP-150) → Av. Portuária", "Grãos & Farelo (Rodotrem 74t)", 30, "#16a34a", "OPERACIONAL (AGENDAMENTO 15m)"),
            new HighwaySectorEntity("SET-02", "Setor 2 • Gates Macuco / Ponta da Praia", "Via Anchieta / Perimetral Direita", "Açúcar VHP & Soja (Bitrem 57t)", 30, "#0284c7", "OPERACIONAL (AGENDAMENTO 15m)"),
            new HighwaySectorEntity("SET-03", "Setor 3 • Gates Alemoa (Químicos/Tanque)", "Via Anchieta Km 64 — Polo Alemoa", "Líquidos & Combustíveis (Tanque)", 30, "#ea580c", "OPERACIONAL (NR-20 ATIVA)"),
            new HighwaySectorEntity("SET-04", "Setor 4 • Gates Saboó / Valongo (BTP/Ecoporto)", "Retorno Anchieta / Viaduto Saboó", "Contêineres & Carga Geral", 30, "#2563eb", "OPERACIONAL (OCR / RFID ATIVO)"),
            new HighwaySectorEntity("SET-05", "Setor 5 • Gates Outeirinhos Celulose (T14/T15)", "Perimetral Margem Direita", "Celulose Fardos & Papel", 30, "#0d9488", "OPERACIONAL (FLUXO CONTÍNUO)"),
            new HighwaySectorEntity("SET-06", "Setor 6 • Gates Margem Esquerda (Guarujá/TGG)", "Rod. Cônego Domênico Rangoni (SP-055)", "Grãos, Fertilizantes & Contêineres", 30, "#7c3aed", "OPERACIONAL (MARGEM ESQUERDA)"),
            new HighwaySectorEntity("ECO-01", "Ecopátio Regulador Cubatão / Imigrantes", "Interligação Planalto / Baixada (SP-160)", "Triagem & Liberação por Janela de 15 min", 180, "#0f172a", "ATIVO (CONTROLE DE SUBIDA/DESCIDA)")
        ));

        highwayCargoRepository.saveAll(List.of(
            new HighwayCargoEntity("RDC-01", "Soja em Grãos (Exportação)", "⬇ Descarga no Porto", "Tombador Hidráulico Duplo", "03h15min (13 slots de 15m)"),
            new HighwayCargoEntity("RDC-02", "Milho Granel Exportação", "⬇ Descarga no Porto", "Tombador Hidráulico Duplo", "03h30min (14 slots de 15m)"),
            new HighwayCargoEntity("RDC-03", "Açúcar VHP Granel", "⬇ Descarga no Porto", "Moega Rodoviária Coberta", "03h45min (15 slots de 15m)"),
            new HighwayCargoEntity("RDC-04", "Fertilizante KCl (Retorno)", "⬆ Carga / Retorno Interior", "Bica Telescópica de Carregamento", "02h45min (11 slots de 15m)"),
            new HighwayCargoEntity("RDC-05", "Fosfato MAP (Retorno)", "⬆ Carga / Retorno Interior", "Bica Telescópica de Carregamento", "02h30min (10 slots de 15m)"),
            new HighwayCargoEntity("RDC-06", "Contêiner Dry 40' (Café)", "⬇ Descarga no Porto", "Portêiner / Reach Stacker", "01h45min (7 slots de 15m)"),
            new HighwayCargoEntity("RDC-07", "Contêiner Importação (Peças)", "⬆ Carga / Retorno Interior", "Reach Stacker / RTG", "02h00min (8 slots de 15m)"),
            new HighwayCargoEntity("RDC-08", "Celulose Eucalipto", "⬇ Descarga no Porto", "Empilhadeira Clamp Duplo", "02h15min (9 slots de 15m)"),
            new HighwayCargoEntity("RDC-09", "Óleo Vegetal / Biodiesel", "⬇ Descarga no Porto", "Skid de Bombas Alemoa", "04h15min (17 slots de 15m)"),
            new HighwayCargoEntity("RDC-10", "Combustível Diesel S10", "⬆ Carga / Retorno Interior", "Braço de Carregamento Top-Loading", "03h00min (12 slots de 15m)"),
            new HighwayCargoEntity("RDC-11", "Vazio (Retorno Usina SP)", "⬆ Carga / Retorno Interior", "Check-out Balança Rodoviária", "00h15min (1 slot de 15m)")
        ));

        String[][] sectors = {
            {"Setor 1 • Gates Outeirinhos (T39/TES)", "Grãos & Farelo (Rodotrem 74t)", "#16a34a"},
            {"Setor 2 • Gates Macuco / Ponta da Praia", "Açúcar VHP & Soja (Bitrem 57t)", "#0284c7"},
            {"Setor 3 • Gates Alemoa (Químicos/Tanque)", "Líquidos & Combustíveis (Tanque)", "#ea580c"},
            {"Setor 4 • Gates Saboó / Valongo (BTP/Ecoporto)", "Contêineres & Carga Geral", "#2563eb"},
            {"Setor 5 • Gates Outeirinhos Celulose (T14/T15)", "Celulose Fardos & Papel", "#0d9488"},
            {"Setor 6 • Gates Margem Esquerda (Guarujá/TGG)", "Grãos, Fertilizantes & Contêineres", "#7c3aed"}
        };

        String[] plates = {
            "ABC-1D23", "FGH-4J89", "KLM-7N45", "PQR-2S61", "TUV-9W12",
            "XYZ-3B78", "BRA-8E34", "SAN-5C90", "VSP-6G11", "MTO-4K55"
        };

        String[] carriers = {
            "RodoGrãos Logística", "TransSantos Portuária", "Expresso Anchieta-Imigrantes",
            "ViaBrasil Rodotrens", "SerraMar Transportes", "AgroRota Centro-Oeste"
        };

        String[][] cargoPairs = {
            {"Soja em Grãos (Exportação)", "Fertilizante KCl (Retorno)"},
            {"Milho Granel Exportação", "Fosfato MAP (Retorno)"},
            {"Açúcar VHP Granel", "Vazio (Retorno Usina SP)"},
            {"Contêiner Dry 40' (Café)", "Contêiner Importação (Peças)"},
            {"Celulose Eucalipto", "Insumos Químicos"},
            {"Óleo Vegetal / Biodiesel", "Combustível Diesel S10"}
        };

        String[] truckPalette = {"#0284c7", "#16a34a", "#ea580c", "#7c3aed", "#0d9488", "#2563eb"};
        Random rng = new Random(20261104L);

        List<HighwayLineEntity> lines = new ArrayList<>(HighwayTimeSlots.TOTAL_LINES);
        Set<String> seenPlates = new LinkedHashSet<>();
        List<RegisteredTruckEntity> fleet = new ArrayList<>();
        int fleetSeq = 1;

        for (int i = 1; i <= HighwayTimeSlots.TOTAL_LINES; i++) {
            int sectorIdx = (i - 1) / 30;
            String[] sec = sectors[Math.min(sectorIdx, sectors.length - 1)];

            String lineCode = String.format("LINHA-%03d (Doca %03d)", i, i);
            HighwayLineEntity line = new HighwayLineEntity(i, lineCode, sec[0], sec[1], sec[2]);

            int currentSlot = (i % 8) * 6 + rng.nextInt(4);
            int truckSeq = 1;

            while (currentSlot < HighwayTimeSlots.TOTAL_SLOTS_MONTH - 24) {
                int baseSlots = 12 + rng.nextInt(64);
                int oddQuarter = (truckSeq % 3) + 1;
                int durationSlots = baseSlots + oddQuarter;
                int endSlot = Math.min(HighwayTimeSlots.TOTAL_SLOTS_MONTH, currentSlot + durationSlots);

                String plate = plates[(i + truckSeq) % plates.length] + " • Frota #" + (100 + ((i * 7 + truckSeq) % 899));
                String carrier = carriers[(i + truckSeq) % carriers.length];
                String[] pair = cargoPairs[(sectorIdx + truckSeq) % cargoPairs.length];
                double tons = (sectorIdx % 2 == 0) ? 74.0 : 57.0;
                String colorHex = truckPalette[(sectorIdx + truckSeq) % truckPalette.length];

                TruckScheduleEntity schedule = new TruckScheduleEntity(
                    String.format("CAM-%03d-%02d", i, truckSeq),
                    plate,
                    carrier,
                    pair[0],
                    pair[1],
                    tons,
                    currentSlot,
                    endSlot,
                    colorHex
                );
                line.addTruckIfNoOverlap(schedule);

                if (fleet.size() < 30 && seenPlates.add(plate)) {
                    String configType = tons >= 70.0
                        ? "Rodotrem 9 Eixos Graneleiro (74 t)"
                        : "Bitrem 7 Eixos / Carreta Portuária (57 t)";
                    fleet.add(new RegisteredTruckEntity(
                        String.format("FRT-%03d", fleetSeq++),
                        plate,
                        carrier,
                        configType,
                        tons,
                        pair[0],
                        pair[1]
                    ));
                }

                int gapSlots = 40 + rng.nextInt(128) + ((i + truckSeq) % 4);
                currentSlot = endSlot + gapSlots;
                truckSeq++;
            }
            lines.add(line);
        }

        highwayLineRepository.saveAll(lines);
        registeredTruckRepository.saveAll(fleet);
    }
}

