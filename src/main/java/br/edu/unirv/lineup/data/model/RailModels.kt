package br.edu.unirv.lineup.data.model

/*
 * Modelos do módulo Ferrovia. Os nomes dos campos são idênticos aos do JSON do LineupBackend
 * (RailDtos.java e entidades de domain/rail). Todos têm valor padrão para o Gson conseguir instanciar.
 */

/** Composição (supertrem) do cronograma diário da Pera, já com o estado na hora consultada (RF010). */
data class TrainHourlySnapshot(
    val id: Long? = null,
    val prefix: String = "",
    val trunkAxis: String = "",
    val trunkAxisTitle: String = "",
    val originState: String = "",
    val destinationTerminal: String = "",
    val commodity: String = "",
    val wagonCount: Int = 0,
    val lengthKm: Double = 0.0,
    val tonnage: Int = 0,
    val scheduledDate: String = "",
    val arrivalHour: Int = 0,
    val departureHour: Int = 0,
    val durationHours: Int = 0,
    val scheduleWindowFormatted: String = "",
    val trainColorHex: String = "#3E6990",
    val occupyingPera: Boolean = false,
    val approaching: Boolean = false,
    val loopProgress: Double = -1.0,
    val loaded: Boolean = false,
    val statusAtHour: String = ""
) {
    /** Desce pela Cremalheira da MRS (eixo 1); caso contrário, vem pelo ramal Mairinque–Santos da Rumo (eixo 2). */
    val eixoMrs: Boolean
        get() = trunkAxis.contains("MRS", ignoreCase = true) || prefix.startsWith("MRS", ignoreCase = true)
}

/** RN011: estado da Pera numa data e hora (GET /api/rail/pera/state?date=...&hour=...). */
data class PeraHourlyState(
    val date: String = "",
    val queryHour: Int = 0,
    val queryHourFormatted: String = "",
    val activeAmvBranches: Int = 0,
    val totalBranches: Int = 0,
    val occupyingTrain: TrainHourlySnapshot? = null,
    val approachingTrains: List<TrainHourlySnapshot> = emptyList(),
    val dailySchedule: List<TrainHourlySnapshot> = emptyList()
)

/** Ramal / moega subterrânea ligado ao anel da Pera por uma chave AMV (RF011). */
data class RailTerminalBranch(
    val code: String = "",
    val terminalName: String = "",
    val region: String = "",
    val hopperType: String = "",
    val mainCommodity: String = "",
    val capacityCarsPerDay: Int = 0,
    val switchActive: Boolean = true,
    val loopAnglePosition: Double = 0.0
)

/** Eixo tronco de descida da Serra ou pátio de triagem (RF012). */
data class RailAxisYard(
    val code: String = "",
    val name: String = "",
    val categoryType: String = "",
    val concessionaire: String = "",
    val maxTrainLengthKm: String = "",
    val switchAmvCount: Int = 0,
    val operationalStatus: String = ""
)

/** Vagão engatado numa locomotiva (RF014). */
data class Wagon(
    val wagonCode: String = "",
    val product: String = "",
    val capacity: String = "",
    val originTerminal: String = "",
    val destinationTerminal: String = "",
    val locomotiveCode: String? = null
)

/** Locomotiva da frota (RF013). O backend devolve os vagões engatados junto. */
data class Locomotive(
    val locomotiveCode: String = "",
    val modelPower: String = "",
    val operatorAxis: String = "",
    val wagons: List<Wagon> = emptyList()
)

/** Posição sequencial de um vagão na composição de uma locomotiva (RF015). */
data class WagonAllocation(
    val allocationId: String = "",
    val locomotiveCode: String = "",
    val positionOrder: String = "",
    val wagonCode: String = "",
    val product: String = "",
    val capacity: String = "",
    val originTerminal: String = "",
    val destinationTerminal: String = ""
)

/** Janela de chegada de uma composição na Baixada Santista e entrada na Pera (RF016). */
data class LocomotiveArrival(
    val arrivalId: String = "",
    val locomotiveCode: String = "",
    val operatorAxis: String = "",
    val dateFormatted: String = "",
    val startTime: String = "",
    val endTime: String = "",
    val product: String = "",
    val wagonSummary: String = "",
    val originTerminal: String = "",
    val destinationTerminal: String = "",
    val status: String = ""
)

// ---- Requisições (LocomotiveRequest, WagonRequest) ----

/** Corpo do POST/PUT /api/rail/locomotives. */
data class LocomotiveRequest(
    val locomotiveCode: String,
    val modelPower: String,
    val operatorAxis: String
)

/** Corpo do POST/PUT /api/rail/wagons. */
data class WagonRequest(
    val wagonCode: String,
    val product: String,
    val capacity: String,
    val originTerminal: String,
    val destinationTerminal: String,
    val locomotiveCode: String?
)
