package haxHax.fisica;

import haxHax.jogador.Jogador;
import haxHax.bola.Bola;
import haxHax.entidade.ObjetoFisico;
import haxHax.jogador.Adversario;

public class ArenaFisica {

    // Distância entre a linha do campo
    private static final double MARGEM_PAREDE_INVISIVEL = 30.0;

    // Distância entre o fundo da rede e o limite lateral do mapa.
    private static final double MARGEM_ATRAS_DO_GOL = 35.0;

    private final double esquerda;
    private final double topo;
    private final double largura;
    private final double altura;

    private final double profundidadeGolJogador;
    private final double profundidadeGolBola;
    private final double aberturaGol;

    public ArenaFisica(double esquerda, double topo,
                       double largura, double altura,
                       double profundidadeGolJogador,
                       double profundidadeGolBola,
                       double aberturaGol) {

        if (largura <= 0 || altura <= 0) {
            throw new IllegalArgumentException("Dimensões inválidas da arena.");
        }

        if (profundidadeGolJogador < 0 || profundidadeGolBola < 0) {
            throw new IllegalArgumentException("Profundidade do gol inválida.");
        }

        if (aberturaGol <= 0 || aberturaGol >= altura) {
            throw new IllegalArgumentException("Abertura do gol inválida.");
        }

        this.esquerda = esquerda;
        this.topo = topo;
        this.largura = largura;
        this.altura = altura;

        this.profundidadeGolJogador = profundidadeGolJogador;
        this.profundidadeGolBola = profundidadeGolBola;
        this.aberturaGol = aberturaGol;
    }

    // Parede invisível do jogador
    public void limitarJogador(Jogador jogador) {

        double raio = jogador.getRaio();

        double direita = esquerda + largura;
        double base = topo + altura;

        double minimoX = esquerda - profundidadeGolJogador - MARGEM_ATRAS_DO_GOL + raio;
        double maximoX = direita + profundidadeGolJogador + MARGEM_ATRAS_DO_GOL - raio;

        double minimoY = topo - MARGEM_PAREDE_INVISIVEL + raio;
        double maximoY = base + MARGEM_PAREDE_INVISIVEL - raio;

        limitarAoRetangulo(jogador, minimoX, maximoX, minimoY, maximoY);
    }

    // Parede invisível do adversário.
    public void limitarAdversario(Adversario adversario) {

        double raio = adversario.getRaio();

        double direita = esquerda + largura;
        double base = topo + altura;

        double minimoX = esquerda - profundidadeGolJogador
                - MARGEM_ATRAS_DO_GOL + raio;

        double maximoX = direita + profundidadeGolJogador
                + MARGEM_ATRAS_DO_GOL - raio;

        double minimoY = topo - MARGEM_PAREDE_INVISIVEL + raio;
        double maximoY = base + MARGEM_PAREDE_INVISIVEL - raio;

        limitarAoRetangulo(
                adversario,
                minimoX,
                maximoX,
                minimoY,
                maximoY
        );
    }

    // Limites da bola, ela fica dentro do campo e só passa pela abertura do gol.
    public void limitarBola(Bola bola) {

        double raio = bola.getRaio();

        double direita = esquerda + largura;
        double base = topo + altura;
        double centroGol = topo + altura / 2.0;

        double golSuperior = centroGol - aberturaGol / 2.0;
        double golInferior = centroGol + aberturaGol / 2.0;

        double x = bola.getX();
        double y = bola.getY();

        // Limites superior e inferior.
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

        // Verifica se a bola consegue passar entre as traves.
        // A colisão com as próprias traves continua sendo tratada
        // pelo SistemaColisoes.
        boolean dentroDaAbertura =
                y >= golSuperior + raio
                        && y <= golInferior - raio;

        double limiteEsquerdo;
        double limiteDireito;

        if (dentroDaAbertura) {
            // Permite entrar na área dos gols.
            limiteEsquerdo = esquerda - profundidadeGolBola + raio;
            limiteDireito = direita + profundidadeGolBola - raio;
        } else {
            // Fora da abertura, a linha do gol continua sendo uma barreira.
            limiteEsquerdo = esquerda + raio;
            limiteDireito = direita - raio;
        }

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

        bola.setX(x);
        bola.setY(y);
    }

    // Mantém o centro do objeto dentro do retângulo, zerando a velocidade
    // que empurraria o objeto contra a parede.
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