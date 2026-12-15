package haxHax.fase;

import java.awt.Color;

// fase final. adversário mais difícil
public class FaseFinal extends Fase {
    private static final Color COR_GRAMADO = new Color(25, 95, 110);

    public FaseFinal() {
        super("1-2", "FINAL", 120, 120, 720, 360, 110, COR_GRAMADO);
    }

    @Override
    protected void configurarCenario() {
        // configuração da final
    }

    @Override
    public double getAceleracaoAdversario() {
        return 0.1;
    }

    @Override
    public double getVelocidadeMaximaAdversario() {
        return 2.8;
    }
}