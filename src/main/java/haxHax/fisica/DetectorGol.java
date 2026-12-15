package haxHax.fisica;

import haxHax.bola.Bola;
import haxHax.fase.Fase;

public class DetectorGol {
    public LadoGol verificarGol(Bola bola, Fase fase) {

        if (bola == null || fase == null) {
            return null;
        }

        double raioBola = bola.getRaio();

        double limiteEsquerdo = fase.getCampoX();
        double limiteDireito = fase.getCampoX()
                + fase.getCampoLargura();

        double golSuperior = fase.getGolY();
        double golInferior = golSuperior + fase.getGolAltura();

        // o raio da bolas e o tamanho das traves sao considerados
        double margemVertical = raioBola + fase.getRaioTrave();

        boolean dentroDaAbertura =
                bola.getY() >= golSuperior + margemVertical
                        && bola.getY() <= golInferior - margemVertical;

        if (!dentroDaAbertura) {
            return null;
        }

        // atravessou a linha esquerda?
        if (bola.getX() + raioBola <= limiteEsquerdo) {
            return LadoGol.ESQUERDO;
        }

        // atravessou a linha direita?
        if (bola.getX() - raioBola >= limiteDireito) {
            return LadoGol.DIREITO;
        }

        return null;
    }
}