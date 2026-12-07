package org.example.domain.rail;

public enum TrunkAxis {
    MRS_CREMALHEIRA(
        "Eixo 1 — MRS Logística (Cremalheira / Paranapiacaba)",
        "Origem: SP, Minas Gerais e Paulínia",
        "#ea580c"
    ),
    RUMO_MAIRINQUE(
        "Eixo 2 — Rumo Logística (Ramal Mairinque-Santos / Embu-Guaçu)",
        "Origem: Mato Grosso, Goiás e Interior Paulista (Grãos/Commodities)",
        "#0284c7"
    );

    private final String title;
    private final String originDescription;
    private final String colorHex;

    TrunkAxis(String title, String originDescription, String colorHex) {
        this.title = title;
        this.originDescription = originDescription;
        this.colorHex = colorHex;
    }

    public String getTitle() { return title; }
    public String getOriginDescription() { return originDescription; }
    public String getColorHex() { return colorHex; }
}

