package haxHax.estado;

import haxHax.JogoHaxHax;
import haxHax.loja.Skin;
import haxHax.util.RecursosVisuais;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;

// Tela da loja (Poderes e Skins)
public class EstadoLoja extends EstadoJogo {
    private static final String[] ABAS = {"PODERES", "SKINS"};
    private static final int ABA_PODERES = 0;

    private static final int MARGEM_ESQUERDA = 40;
    private static final int ESPACAMENTO_ABAS = 220;
    private static final int POSICAO_Y_TITULO = 55;
    private static final int POSICAO_Y_ABAS = 112;
    private static final int POSICAO_Y_INDICADOR_ABA = 120;
    private static final int ALTURA_INDICADOR_ABA = 4;
    private static final int TAMANHO_ICONE_MOEDA = 40;
    private static final int POSICAO_Y_RODAPE = 230;

    // Painel das skins: começa alinhado com a palavra PODERES e vai até a margem direita
    private static final int SKINS_VISIVEIS = 7;
    private static final int TAMANHO_SKIN = 64;
    private static final int LARGURA_CARTAO = 118;
    private static final int PAINEL_X = MARGEM_ESQUERDA;
    private static final int PAINEL_Y = 145;
    private static final int PAINEL_LARGURA = JogoHaxHax.LARGURA - 2 * MARGEM_ESQUERDA;
    private static final int PAINEL_ALTURA = 200;
    private static final int TAMANHO_ICONE_PRECO = 20;
    private static final Color COR_PAINEL = new Color(0, 70, 25, 200);

    private static final Font FONTE_TITULO = new Font(NOME_FONTE_PADRAO, Font.BOLD, 40);
    private static final Font FONTE_MOEDAS = new Font(NOME_FONTE_PADRAO, Font.BOLD, 28);
    private static final Font FONTE_ABA = new Font(NOME_FONTE_PADRAO, Font.BOLD, 26);
    private static final Font FONTE_CONTEUDO = new Font(NOME_FONTE_PADRAO, Font.BOLD, 24);
    private static final Font FONTE_NOME_SKIN = new Font(NOME_FONTE_PADRAO, Font.BOLD, 16);
    private static final Font FONTE_RODAPE = new Font(NOME_FONTE_PADRAO, Font.BOLD, 18);

    private final BufferedImage imagemMoeda;
    private int abaSelecionada;
    private int skinSelecionada;
    private int primeiraVisivel;
    private String mensagem = "";

    public EstadoLoja(JogoHaxHax jogo) {
        super(jogo);
        this.imagemMoeda = RecursosVisuais.carregarImagem("/imagens/moeda.png");
        this.abaSelecionada = ABA_PODERES;
        this.skinSelecionada = 0;
        this.primeiraVisivel = 0;
    }

    @Override
    public void atualizar() {
        // Tela estática
    }

    @Override
    public void desenhar(Graphics2D g) {
        limparTela(g, COR_FUNDO_MENU);

        desenharCabecalho(g);
        desenharAbas(g);
        desenharConteudoAba(g);

        g.setColor(Color.WHITE);
        desenharTextoCentralizado(g, "Setas ↑ ↓ trocam de aba | ← → trocam de skin | ESC -> Voltar", FONTE_RODAPE, POSICAO_Y_RODAPE);
    }

    private void desenharCabecalho(Graphics2D g) {
        g.setColor(Color.WHITE);
        g.setFont(FONTE_TITULO);
        g.drawString("LOJA", MARGEM_ESQUERDA, POSICAO_Y_TITULO);

        if (imagemMoeda != null) {
            g.drawImage(imagemMoeda, JogoHaxHax.LARGURA - 150, 15, TAMANHO_ICONE_MOEDA, TAMANHO_ICONE_MOEDA, null);
        }

        g.setFont(FONTE_MOEDAS);
        g.setColor(Color.YELLOW);
        g.drawString("x " + jogo.getMoedas(), JogoHaxHax.LARGURA - 100, 45);
    }

    private void desenharAbas(Graphics2D g) {
        g.setFont(FONTE_ABA);
        FontMetrics metricas = g.getFontMetrics();

        for (int i = 0; i < ABAS.length; i++) {
            int x = MARGEM_ESQUERDA + i * ESPACAMENTO_ABAS;
            if (i == abaSelecionada) {
                g.setColor(Color.YELLOW);
                g.fillRect(x, POSICAO_Y_INDICADOR_ABA, metricas.stringWidth(ABAS[i]), ALTURA_INDICADOR_ABA);
            } else {
                g.setColor(Color.LIGHT_GRAY);
            }
            g.drawString(ABAS[i], x, POSICAO_Y_ABAS);
        }
    }

    private void desenharConteudoAba(Graphics2D g) {
        g.setColor(Color.WHITE);
        if (abaSelecionada == ABA_PODERES) {
            desenharTextoCentralizado(g, "Poderes (em breve)", FONTE_CONTEUDO, 0);
            return;
        }

        desenharPainelSkins(g);
        desenharMensagemAcao(g);
    }

    // Painel com borda branca e as skins visíveis lado a lado, começando na esquerda
    private void desenharPainelSkins(Graphics2D g) {
        g.setColor(COR_PAINEL);
        g.fillRoundRect(PAINEL_X, PAINEL_Y, PAINEL_LARGURA, PAINEL_ALTURA, 20, 20);

        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(2));
        g.drawRoundRect(PAINEL_X, PAINEL_Y, PAINEL_LARGURA, PAINEL_ALTURA, 20, 20);
        g.setStroke(new BasicStroke(1));

        int total = jogo.getSkins().size();
        int quantidade = Math.min(SKINS_VISIVEIS, total);
        int inicioX = PAINEL_X + (PAINEL_LARGURA - SKINS_VISIVEIS * LARGURA_CARTAO) / 2;

        for (int i = 0; i < quantidade; i++) {
            int indice = primeiraVisivel + i;
            desenharCartaoSkin(g, indice, inicioX + i * LARGURA_CARTAO);
        }
    }

    // Um cartão: imagem, nome e valor (com ícone de moeda), tudo junto na mesma coluna
    private void desenharCartaoSkin(Graphics2D g, int indice, int cartaoX) {
        Skin skin = jogo.getSkins().get(indice);
        int centroX = cartaoX + LARGURA_CARTAO / 2;
        int imagemX = centroX - TAMANHO_SKIN / 2;
        int imagemY = PAINEL_Y + 35;

        // Contorno só na skin selecionada: amarelo se equipada, branco se não
        if (indice == skinSelecionada) {
            boolean equipada = jogo.getSkinEquipada() == indice;
            g.setColor(equipada ? Color.YELLOW : Color.WHITE);
            g.setStroke(new BasicStroke(4));
            g.drawRect(imagemX - 8, imagemY - 8, TAMANHO_SKIN + 16, TAMANHO_SKIN + 16);
            g.setStroke(new BasicStroke(1));
        }

        if (skin.getImagem() != null) {
            g.drawImage(skin.getImagem(), imagemX, imagemY, TAMANHO_SKIN, TAMANHO_SKIN, null);
        }

        // Nome embaixo da skin
        g.setFont(FONTE_NOME_SKIN);
        g.setColor(Color.WHITE);
        FontMetrics metricas = g.getFontMetrics();
        int nomeY = imagemY + TAMANHO_SKIN + 30;
        g.drawString(skin.getNome(), centroX - metricas.stringWidth(skin.getNome()) / 2, nomeY);

        // Valor embaixo do nome, com ícone de moeda
        String valor = String.valueOf(skin.getPreco());
        int larguraValor = metricas.stringWidth(valor);
        int larguraIcone = (imagemMoeda != null) ? TAMANHO_ICONE_PRECO + 6 : 0;
        int valorX = centroX - (larguraValor + larguraIcone) / 2;
        int valorY = nomeY + 26;

        if (imagemMoeda != null) {
            g.drawImage(imagemMoeda, valorX, valorY - TAMANHO_ICONE_PRECO + 4,
                    TAMANHO_ICONE_PRECO, TAMANHO_ICONE_PRECO, null);
        }
        g.setColor(Color.YELLOW);
        g.drawString(valor, valorX + larguraIcone, valorY);
    }

    // Texto da ação e mensagem de erro, logo abaixo do painel
    private void desenharMensagemAcao(Graphics2D g) {
        Skin skin = jogo.getSkins().get(skinSelecionada);
        boolean equipada = jogo.getSkinEquipada() == skinSelecionada;

        String acao;
        if (equipada) {
            acao = "EQUIPADA - ENTER para desequipar";
        } else if (skin.isComprada()) {
            acao = "ENTER para equipar";
        } else {
            acao = "ENTER para comprar";
        }

        int textoY = PAINEL_Y + PAINEL_ALTURA + 30;
        g.setColor(Color.WHITE);
        desenharTextoEmY(g, acao, FONTE_RODAPE, textoY);

        g.setColor(Color.RED);
        desenharTextoEmY(g, mensagem, FONTE_RODAPE, textoY + 26);
    }

    // Desenha texto centralizado na tela, numa altura absoluta (y em pixels)
    private void desenharTextoEmY(Graphics2D g, String texto, Font fonte, int y) {
        g.setFont(fonte);
        FontMetrics metricas = g.getFontMetrics();
        g.drawString(texto, (JogoHaxHax.LARGURA - metricas.stringWidth(texto)) / 2, y);
    }

    // Trata as teclas da loja: abas, skins, ENTER e ESC
    @Override
    public void teclaPressionada(int codigoTecla) {
        if (codigoTecla == KeyEvent.VK_UP || codigoTecla == KeyEvent.VK_DOWN) {
            trocarAba();
        } else if (codigoTecla == KeyEvent.VK_LEFT) {
            trocarSkin(-1);
        } else if (codigoTecla == KeyEvent.VK_RIGHT) {
            trocarSkin(1);
        } else if (codigoTecla == KeyEvent.VK_ENTER) {
            acaoEnter();
        } else if (codigoTecla == KeyEvent.VK_ESCAPE) {
            jogo.trocarEstado(new EstadoModos(jogo));
        }
    }

    // Alterna entre as abas PODERES e SKINS
    private void trocarAba() {
        abaSelecionada = (abaSelecionada + 1) % ABAS.length;
        mensagem = "";
    }

    // Move a seleção para esquerda (-1) ou direita (+1), só na aba SKINS,
    // e desliza a janela de skins visíveis quando a seleção sai dela
    private void trocarSkin(int direcao) {
        if (abaSelecionada == ABA_PODERES) {
            return;
        }
        int total = jogo.getSkins().size();
        skinSelecionada = (skinSelecionada + direcao + total) % total;
        ajustarJanelaVisivel();
        mensagem = "";
    }

    // Garante que a skin selecionada esteja entre as visíveis
    private void ajustarJanelaVisivel() {
        int total = jogo.getSkins().size();
        if (skinSelecionada < primeiraVisivel) {
            primeiraVisivel = skinSelecionada;
        } else if (skinSelecionada >= primeiraVisivel + SKINS_VISIVEIS) {
            primeiraVisivel = skinSelecionada - SKINS_VISIVEIS + 1;
        }
        primeiraVisivel = Math.max(0, Math.min(primeiraVisivel, Math.max(0, total - SKINS_VISIVEIS)));
    }

    // ENTER: compra se não comprou, equipa se comprou, desequipa se já é a equipada
    private void acaoEnter() {
        if (abaSelecionada == ABA_PODERES) {
            return;
        }

        Skin skin = jogo.getSkins().get(skinSelecionada);
        mensagem = "";

        if (jogo.getSkinEquipada() == skinSelecionada) {
            jogo.desequiparSkin();
        } else if (skin.isComprada()) {
            jogo.equiparSkin(skinSelecionada);
        } else if (!jogo.comprarSkin(skinSelecionada)) {
            mensagem = "Moedas insuficientes!";
        }
    }
}