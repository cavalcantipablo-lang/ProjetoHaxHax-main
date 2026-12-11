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

        // Considera o raio da bola e o tamanho das traves.
        double margemVertical = raioBola + fase.getRaioTrave();

        boolean dentroDaAbertura =
                bola.getY() >= golSuperior + margemVertical
                        && bola.getY() <= golInferior - margemVertical;

        if (!dentroDaAbertura) {
            return null;
        }

        // Verifica se a bola atravessou completamente a linha esquerda.
        if (bola.getX() + raioBola <= limiteEsquerdo) {
            return LadoGol.ESQUERDO;
        }

        // Verifica se a bola atravessou completamente a linha direita.
        if (bola.getX() - raioBola >= limiteDireito) {
            return LadoGol.DIREITO;
        }

        return null;
    }
}