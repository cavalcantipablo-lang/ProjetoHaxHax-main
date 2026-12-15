package haxHax.adversario;

import haxHax.bola.Bola;
import haxHax.fase.Fase;
import haxHax.jogador.Adversario;

public class AdversarioIA {
    private static final double DISTANCIA_CHUTE = 38.0;
    private static final double DISTANCIA_PARADA = 4.0;
    private static final double DISTANCIA_CONTORNO = 32.0;
    private static final double FORCA_CHUTE = 5.5;
    private static final double DISTANCIA_GUARDA = 60.0;
    private static final double DISTANCIA_INTERCEPTACAO = 110.0;
    private static final double ZONA_PERIGO = 170.0;
    private static final double MARGEM_QUINA = 42.0;

    private static final int INTERVALO_CHUTES = 25;

    private int tempoParaNovoChute;

    public void atualizar(Adversario adversario, Bola bola, Fase fase) {
        if (tempoParaNovoChute > 0) {
            tempoParaNovoChute--;
        }

        double golEsquerdoX = fase.getCampoX();
        double golY = fase.getGolY() + fase.getGolAltura() / 2.0;

        // o malvado tava travando com a bola na quina, agora ele vai tentar tipo cruzar a bola
        boolean bolaPresaNaQuina = isBolaNaQuina(bola, fase);
        double alvoFinalX = bolaPresaNaQuina ? fase.getCampoX() + 140.0 : golEsquerdoX;
        double alvoFinalY = bolaPresaNaQuina ? fase.getCampoY() + fase.getCampoAltura() / 2.0 : golY;

        if (podeChutar(adversario, bola, alvoFinalX, alvoFinalY, bolaPresaNaQuina)) {
            chutar(bola, alvoFinalX, alvoFinalY);
            tempoParaNovoChute = INTERVALO_CHUTES;
            return;
        }

        double golDireitoX = fase.getCampoX() + fase.getCampoLargura();
        boolean bolaEmPerigo = (golDireitoX - bola.getX()) < ZONA_PERIGO
                && bola.getX() > adversario.getX() - 10.0;

        if (bolaEmPerigo && !bolaPresaNaQuina) {
            defender(adversario, bola, fase, golDireitoX);
        } else {
            atacar(adversario, bola, fase, alvoFinalX, alvoFinalY, bolaPresaNaQuina);
        }
    }

    private void atacar(Adversario adversario, Bola bola, Fase fase,
                        double alvoGolX, double alvoGolY, boolean bolaPresaNaQuina) {

        if (bolaPresaNaQuina) {
            resolverBolaNaQuina(adversario, bola, fase);
            return;
        }

        double direcaoX = bola.getX() - alvoGolX;
        double direcaoY = bola.getY() - alvoGolY;
        double distanciaGol = distancia(direcaoX, direcaoY);

        if (distanciaGol == 0) {
            moverAte(adversario, bola.getX(), bola.getY());
            return;
        }

        // vai olhar pro mal se nos ta atras da bola em relacao ao gol (o nosso
        double alinhamento = (adversario.getX() - bola.getX()) * direcaoX
                + (adversario.getY() - bola.getY()) * direcaoY;

        if (alinhamento > 0) {
            moverAte(adversario, bola.getX(), bola.getY());
            return;
        }

        // para ele contornar a bola e nao travar nas laterais
        double alvoX = bola.getX() + (direcaoX / distanciaGol) * DISTANCIA_CONTORNO;
        double alvoY = bola.getY() + (direcaoY / distanciaGol) * DISTANCIA_CONTORNO;

        if (Math.abs(adversario.getY() - bola.getY()) < adversario.getRaio() * 1.5
                && adversario.getX() < bola.getX()) {
            double centroCampoY = fase.getCampoY() + fase.getCampoAltura() / 2.0;
            double desvioY = (bola.getY() < centroCampoY) ? 36.0 : -36.0;
            alvoY = bola.getY() + desvioY;
        }

        double margem = adversario.getRaio() + 2.0;
        alvoX = limitar(alvoX, fase.getCampoX() + margem, fase.getCampoX() + fase.getCampoLargura() - margem);
        alvoY = limitar(alvoY, fase.getCampoY() + margem, fase.getCampoY() + fase.getCampoAltura() - margem);

        moverAte(adversario, alvoX, alvoY);
    }

    private void resolverBolaNaQuina(Adversario adversario, Bola bola, Fase fase) {
        double centroCampoY = fase.getCampoY() + fase.getCampoAltura() / 2.0;
        double margemParede = adversario.getRaio() + 2.0;

        // evitar ele ficar doido na quina com a bola (tem que haver a questao do chute na coruja ficando bugado
        boolean quinaSuperior = bola.getY() < centroCampoY;
        boolean quinaEsquerda = bola.getX() < fase.getCampoX() + fase.getCampoLargura() / 2.0;

        double alvoX = quinaEsquerda
                ? fase.getCampoX() + margemParede
                : fase.getCampoX() + fase.getCampoLargura() - margemParede;

        double deslocamentoVertical = quinaSuperior ? -26.0 : 26.0;
        double alvoY = limitar(
                bola.getY() + deslocamentoVertical,
                fase.getCampoY() + margemParede,
                fase.getCampoY() + fase.getCampoAltura() - margemParede
        );

        // se ele ja ta pronto para cruzar, ele vai ir para a bola para tentar tira la do canto
        if (distancia(adversario.getX() - alvoX, adversario.getY() - alvoY) < 14.0) {
            moverAte(adversario, bola.getX(), bola.getY());
        } else {
            moverAte(adversario, alvoX, alvoY);
        }
    }

    private boolean isBolaNaQuina(Bola bola, Fase fase) {
        double esquerda = fase.getCampoX();
        double direita = esquerda + fase.getCampoLargura();
        double topo = fase.getCampoY();
        double base = topo + fase.getCampoAltura();

        boolean pertoBordaHorizontal = (bola.getY() - topo) < MARGEM_QUINA
                || (base - bola.getY()) < MARGEM_QUINA;
        boolean pertoBordaVertical = (bola.getX() - esquerda) < MARGEM_QUINA
                || (direita - bola.getX()) < MARGEM_QUINA;

        return pertoBordaHorizontal && pertoBordaVertical;
    }

    private void defender(Adversario adversario, Bola bola, Fase fase, double golDireitoX) {
        double distanciaBola = distancia(
                bola.getX() - adversario.getX(),
                bola.getY() - adversario.getY()
        );

        if (distanciaBola <= DISTANCIA_INTERCEPTACAO) {
            moverAte(adversario, bola.getX(), bola.getY());
            return;
        }

        double alvoX = golDireitoX - DISTANCIA_GUARDA;
        double golTopo = fase.getGolY() + adversario.getRaio();
        double golBase = fase.getGolY() + fase.getGolAltura() - adversario.getRaio();
        double alvoY = limitar(bola.getY(), golTopo, golBase);

        moverAte(adversario, alvoX, alvoY);
    }

    private boolean podeChutar(Adversario adversario, Bola bola,
                               double alvoX, double alvoY, boolean bolaPresaNaQuina) {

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

        // se na quina vai mandar para frente (campo nosso
        if (bolaPresaNaQuina) {
            return true;
        }

        double direcaoAlvoX = bola.getX() - alvoX;
        double direcaoAlvoY = bola.getY() - alvoY;

        double alinhamento =
                (adversario.getX() - bola.getX()) * direcaoAlvoX
                        + (adversario.getY() - bola.getY()) * direcaoAlvoY;

        return alinhamento >= -5.0;
    }

    private void chutar(Bola bola, double alvoX, double alvoY) {
        double direcaoX = alvoX - bola.getX();
        double direcaoY = alvoY - bola.getY();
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

    private double limitar(double valor, double minimo, double maximo) {
        return Math.max(minimo, Math.min(maximo, valor));
    }

    private double distancia(double x, double y) {
        return Math.sqrt(x * x + y * y);
    }
}