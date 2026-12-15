package haxHax.fase;

import java.awt.Color;

public class FaseSemifinal extends Fase {
    private static final Color COR_GRAMADO = new Color(30, 130, 60);

    public FaseSemifinal() {
        super("1-1", "SEMIFINAL", 60, 100, 840, 400, 140, COR_GRAMADO);
    }

    @Override
    protected void configurarCenario() {
        // configuração inicial da semifinal (IA padrão)
    }
}