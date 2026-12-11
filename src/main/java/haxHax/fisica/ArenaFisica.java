package haxHax.fisica;

import haxHax.bola.Bola;
import haxHax.entidade.ObjetoFisico;

// Define os limites invisíveis para as entidades
public class ArenaFisica {
    private static final double MARGEM_PAREDE_INVISIVEL = 30.0;
    private static final double MARGEM_ATRAS_DO_GOL = 35.0;

    private final double esquerda;
    private final double topo;
    private final double largura;
    private final double altura;

    private final double profundidadeGolEntidades;
    private final double aberturaGol;

    public ArenaFisica(double esquerda, double topo,
                       double largura, double altura,
                       double profundidadeGolEntidades,
                       double aberturaGol) {

        if (largura <= 0 || altura <= 0) {
            throw new IllegalArgumentException("Dimensões inválidas.");
        }

        if (profundidadeGolEntidades < 0) {
            throw new IllegalArgumentException("Profundidade do gol inválida.");
        }

        if (aberturaGol <= 0 || aberturaGol >= altura) {
            throw new IllegalArgumentException("Abertura do gol inválida.");
        }

        this.esquerda = esquerda;
        this.topo = topo;
        this.largura = largura;
        this.altura = altura;
        this.profundidadeGolEntidades = profundidadeGolEntidades;
        this.aberturaGol = aberturaGol;
    }

    // Para manter os jogadores dentro da área externa visível do campo
    public void limitarEntidade(ObjetoFisico entidade) {
        if (entidade == null) {
            return;
        }

        double raio = entidade.getRaio();
        double direita = esquerda + largura;
        double base = topo + altura;

        double minimoX = esquerda - profundidadeGolEntidades - MARGEM_ATRAS_DO_GOL + raio;
        double maximoX = direita + profundidadeGolEntidades + MARGEM_ATRAS_DO_GOL - raio;
        double minimoY = topo - MARGEM_PAREDE_INVISIVEL + raio;
        double maximoY = base + MARGEM_PAREDE_INVISIVEL - raio;

        limitarAoRetangulo(entidade, minimoX, maximoX, minimoY, maximoY);
    }

    // Para manter a bola dentro dos limites laterais e de fundo de campo, permitindo passagem só pelo gol
    public void limitarBola(Bola bola) {
        if (bola == null) {
            return;
        }

        double raio = bola.getRaio();
        double direita = esquerda + largura;
        double base = topo + altura;
        double centroGol = topo + altura / 2.0;

        double golSuperior = centroGol - aberturaGol / 2.0;
        double golInferior = centroGol + aberturaGol / 2.0;

        double x = bola.getX();
        double y = bola.getY();

        double limiteSuperior = topo + raio;
        double limiteInferior = base - raio;

        if (y < limiteSuperior) {
            y = limiteSuperior;
            if (bola.getVelocidadeY() < 0) {
                bola.setVelocidadeY(0);
            }
        }

        if (y > limiteInferior) {
            y = limiteInferior;
            if (bola.getVelocidadeY() > 0) {
                bola.setVelocidadeY(0);
            }
        }

        boolean dentroDaAbertura = y >= golSuperior + raio && y <= golInferior - raio;

        if (!dentroDaAbertura) {
            double limiteEsquerdo = esquerda + raio;
            double limiteDireito = direita - raio;

            if (x < limiteEsquerdo) {
                x = limiteEsquerdo;
                if (bola.getVelocidadeX() < 0) {
                    bola.setVelocidadeX(0);
                }
            }

            if (x > limiteDireito) {
                x = limiteDireito;
                if (bola.getVelocidadeX() > 0) {
                    bola.setVelocidadeX(0);
                }
            }
        }

        bola.setX(x);
        bola.setY(y);
    }

    private void limitarAoRetangulo(ObjetoFisico objeto,
                                    double minimoX, double maximoX,
                                    double minimoY, double maximoY) {

        double x = objeto.getX();
        double y = objeto.getY();

        if (x < minimoX) {
            x = minimoX;
            if (objeto.getVelocidadeX() < 0) {
                objeto.setVelocidadeX(0);
            }
        }

        if (x > maximoX) {
            x = maximoX;
            if (objeto.getVelocidadeX() > 0) {
                objeto.setVelocidadeX(0);
            }
        }

        if (y < minimoY) {
            y = minimoY;
            if (objeto.getVelocidadeY() < 0) {
                objeto.setVelocidadeY(0);
            }
        }

        if (y > maximoY) {
            y = maximoY;
            if (objeto.getVelocidadeY() > 0) {
                objeto.setVelocidadeY(0);
            }
        }

        objeto.setX(x);
        objeto.setY(y);
    }
}