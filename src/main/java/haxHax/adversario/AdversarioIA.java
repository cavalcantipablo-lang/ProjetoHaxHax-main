
package haxHax.adversario;

import haxHax.bola.Bola;
import haxHax.fase.Fase;
import haxHax.jogador.Adversario;

public class AdversarioIA {

    private static final double FORCA_CHUTE = 5.0;
    private static final double DISTANCIA_CHUTE = 34.0;
    private static final double DISTANCIA_POSICIONAMENTO = 34.0;
    private static final double DISTANCIA_PARADA = 8.0;

    private static final double ZONA_PERIGO = 170.0;
    private static final double DISTANCIA_INTERCEPTACAO = 95.0;
    private static final double DISTANCIA_GUARDA = 65.0;

    private static final int INTERVALO_CHUTES = 55;

    private int tempoParaNovoChute;

    public void atualizar(Adversario adversario, Bola bola, Fase fase) {

        if (tempoParaNovoChute > 0) {
            tempoParaNovoChute--;
        }

        double golEsquerdoX = fase.getCampoX() - fase.getProfundidadeGol();
        double golY = fase.getGolY() + fase.getGolAltura() / 2.0;

        if (podeChutar(adversario, bola, golEsquerdoX, golY)) {
            chutar(bola, golEsquerdoX, golY);
            tempoParaNovoChute = INTERVALO_CHUTES;
            return;
        }

        double golDireitoX = fase.getCampoX()
                + fase.getCampoLargura()
                + fase.getProfundidadeGol();

        boolean bolaEmPerigo =
                golDireitoX - bola.getX() < ZONA_PERIGO;

        if (bolaEmPerigo) {
            defender(adversario, bola, golDireitoX);
        } else {
            atacar(adversario, bola, golEsquerdoX, golY);
        }
    }

    private void atacar(Adversario adversario, Bola bola,
                        double golX, double golY) {

        double direcaoX = bola.getX() - golX;
        double direcaoY = bola.getY() - golY;
        double distancia = distancia(direcaoX, direcaoY);

        if (distancia == 0) {
            adversario.frear();
            return;
        }

        double alvoX = bola.getX()
                + direcaoX / distancia * DISTANCIA_POSICIONAMENTO;

        double alvoY = bola.getY()
                + direcaoY / distancia * DISTANCIA_POSICIONAMENTO;

        moverAte(adversario, alvoX, alvoY);
    }

    private void defender(Adversario adversario, Bola bola, double golX) {

        double distanciaBola = distancia(
                bola.getX() - adversario.getX(),
                bola.getY() - adversario.getY()
        );

        // Tenta disputar a bola quando ela está próxima.
        if (distanciaBola <= DISTANCIA_INTERCEPTACAO) {
            moverAte(adversario, bola.getX(), bola.getY());
            return;
        }

        // Protege a região do gol acompanhando a altura da bola.
        double alvoX = golX - DISTANCIA_GUARDA;
        double alvoY = bola.getY();

        moverAte(adversario, alvoX, alvoY);
    }

    private boolean podeChutar(Adversario adversario, Bola bola,
                               double golX, double golY) {

        if (tempoParaNovoChute > 0) {
            return false;
        }

        double distanciaBola = distancia(
                bola.getX() - adversario.getX(),
                bola.getY() - adversario.getY()
        );

        if (distanciaBola > DISTANCIA_CHUTE) {
            return false;
        }

        double direcaoGolX = bola.getX() - golX;
        double direcaoGolY = bola.getY() - golY;

        double alinhamento =
                (adversario.getX() - bola.getX()) * direcaoGolX
                        + (adversario.getY() - bola.getY()) * direcaoGolY;

        return alinhamento > 0;
    }

    private void chutar(Bola bola, double golX, double golY) {

        double direcaoX = golX - bola.getX();
        double direcaoY = golY - bola.getY();
        double distancia = distancia(direcaoX, direcaoY);

        if (distancia == 0) {
            return;
        }

        bola.aplicarImpulso(
                direcaoX / distancia * FORCA_CHUTE,
                direcaoY / distancia * FORCA_CHUTE
        );
    }

    private void moverAte(Adversario adversario, double alvoX, double alvoY) {

        double movimentoX = alvoX - adversario.getX();
        double movimentoY = alvoY - adversario.getY();

        if (distancia(movimentoX, movimentoY) > DISTANCIA_PARADA) {
            adversario.mover(movimentoX, movimentoY);
        } else {
            adversario.frear();
        }
    }

    private double distancia(double x, double y) {
        return Math.sqrt(x * x + y * y);
    }
}