package haxHax.estado;

import haxHax.JogoHaxHax;
import haxHax.loja.Poder;
import haxHax.loja.Skin;
import haxHax.modelo.PerfilJogador;
import haxHax.util.RecursosVisuais;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Stroke;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;

public class EstadoLoja extends EstadoJogo {
    private static final String[] ABAS = {"PODERES", "SKINS"};
    private static final int ABA_PODERES = 0;
    private static final int ABA_SKINS = 1;

    private static final int MARGEM_ESQUERDA = 40;
    private static final int ESPACAMENTO_ABAS = 220;
    private static final int POSICAO_Y_TITULO = 55;
    private static final int POSICAO_Y_ABAS = 112;
    private static final int POSICAO_Y_INDICADOR_ABA = 120;
    private static final int ALTURA_INDICADOR_ABA = 4;
    private static final int TAMANHO_ICONE_MOEDA = 40;
    private static final int POSICAO_Y_RODAPE = JogoHaxHax.ALTURA - 20;

    private static final int SKINS_VISIVEIS = 7;
    private static final int TAMANHO_SKIN = 64;
    private static final int LARGURA_CARTAO = 118;
    private static final int PAINEL_X = MARGEM_ESQUERDA;
    private static final int PAINEL_Y = 145;
    private static final int PAINEL_LARGURA = JogoHaxHax.LARGURA - 2 * MARGEM_ESQUERDA;
    private static final int PAINEL_ALTURA = 200;
    private static final int RAIO_BORDA_PAINEL = 20;
    private static final int MARGEM_SUPERIOR_SKIN = 35;
    private static final int PADDING_BORDA_SELECAO = 8;
    private static final int TAMANHO_ICONE_PRECO = 20;
    private static final Color COR_PAINEL = new Color(0, 70, 25, 200);

    private static final int LINHA_PODER_ALTURA = 75;
    private static final int PODER_TEXTO_X = PAINEL_X + 30;
    private static final int PODER_PRIMEIRA_LINHA_Y = PAINEL_Y + 62;

    private static final Font FONTE_TITULO = new Font(NOME_FONTE_PADRAO, Font.BOLD, 40);
    private static final Font FONTE_MOEDAS = new Font(NOME_FONTE_PADRAO, Font.BOLD, 28);
    private static final Font FONTE_ABA = new Font(NOME_FONTE_PADRAO, Font.BOLD, 26);
    private static final Font FONTE_CONTEUDO = new Font(NOME_FONTE_PADRAO, Font.BOLD, 24);
    private static final Font FONTE_DESCRICAO_PODER = new Font(NOME_FONTE_PADRAO, Font.PLAIN, 15);
    private static final Font FONTE_NOME_SKIN = new Font(NOME_FONTE_PADRAO, Font.BOLD, 16);
    private static final Font FONTE_RODAPE = new Font(NOME_FONTE_PADRAO, Font.BOLD, 16);

    private final BufferedImage imagemMoeda;
    private int abaSelecionada;
    private int skinSelecionada;
    private int primeiraVisivel;
    private int poderSelecionado;
    private String mensagem = "";

    public EstadoLoja(JogoHaxHax jogo) {
        super(jogo);
        this.imagemMoeda = RecursosVisuais.carregarImagem("/imagens/moeda.png");
        this.abaSelecionada = ABA_PODERES;
        this.skinSelecionada = 0;
        this.primeiraVisivel = 0;
        this.poderSelecionado = 0;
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
        desenharTextoEmY(
                g,
                "A / D trocam de abas | ↑ ↓ poderes | ← → uniformes | ENTER comprar/equipar | ESC -> Voltar",
                FONTE_RODAPE,
                POSICAO_Y_RODAPE
        );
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
        g.drawString("x " + jogo.getPerfilJogador().getMoedas(), JogoHaxHax.LARGURA - 100, 45);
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
            desenharPainelPoderes(g);
            desenharMensagemPoder(g);
            return;
        }

        desenharPainelSkins(g);
        desenharMensagemAcao(g);
    }

    private void desenharPainelPoderes(Graphics2D g) {
        desenharFundoPainel(g);

        PerfilJogador perfil = jogo.getPerfilJogador();
        Poder[] poderes = Poder.values();

        for (int i = 0; i < poderes.length; i++) {
            Poder poder = poderes[i];
            int linhaY = PODER_PRIMEIRA_LINHA_Y + i * LINHA_PODER_ALTURA;
            boolean selecionado = i == poderSelecionado;
            boolean comprado = perfil.possuiPoder(poder);
            boolean equipado = perfil.getPoderEquipado() == poder;

            g.setFont(FONTE_CONTEUDO);
            g.setColor(selecionado ? Color.YELLOW : Color.WHITE);
            String marcador = selecionado ? "> " : "   ";
            g.drawString(marcador + poder.getNome(), PODER_TEXTO_X, linhaY);

            String situacao;
            if (equipado) {
                situacao = "EQUIPADO";
                g.setColor(Color.YELLOW);
            } else if (comprado) {
                situacao = "COMPRADO";
                g.setColor(Color.GREEN);
            } else {
                situacao = poder.getPreco() + " moedas";
                g.setColor(Color.WHITE);
            }
            FontMetrics metricas = g.getFontMetrics();
            g.drawString(
                    situacao,
                    PAINEL_X + PAINEL_LARGURA - 30 - metricas.stringWidth(situacao),
                    linhaY
            );

            g.setFont(FONTE_DESCRICAO_PODER);
            g.setColor(Color.LIGHT_GRAY);
            g.drawString(poder.getDescricao(), PODER_TEXTO_X + 28, linhaY + 22);
        }
    }

    private void desenharMensagemPoder(Graphics2D g) {
        PerfilJogador perfil = jogo.getPerfilJogador();
        Poder poder = Poder.values()[poderSelecionado];

        String acao;
        if (perfil.getPoderEquipado() == poder) {
            acao = "EQUIPADO - ENTER para desequipar";
        } else if (perfil.possuiPoder(poder)) {
            acao = "ENTER para equipar";
        } else {
            acao = "ENTER para comprar";
        }

        desenharRodapeFeedback(g, acao);
    }

    private void desenharFundoPainel(Graphics2D g) {
        Stroke tracoOriginal = g.getStroke();

        g.setColor(COR_PAINEL);
        g.fillRoundRect(PAINEL_X, PAINEL_Y, PAINEL_LARGURA, PAINEL_ALTURA, RAIO_BORDA_PAINEL, RAIO_BORDA_PAINEL);

        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(2));
        g.drawRoundRect(PAINEL_X, PAINEL_Y, PAINEL_LARGURA, PAINEL_ALTURA, RAIO_BORDA_PAINEL, RAIO_BORDA_PAINEL);
        g.setStroke(tracoOriginal);
    }

    private void desenharPainelSkins(Graphics2D g) {
        desenharFundoPainel(g);

        int total = jogo.getPerfilJogador().getSkins().size();
        int quantidade = Math.min(SKINS_VISIVEIS, total);
        int inicioX = PAINEL_X + (PAINEL_LARGURA - SKINS_VISIVEIS * LARGURA_CARTAO) / 2;

        for (int i = 0; i < quantidade; i++) {
            int indice = primeiraVisivel + i;
            desenharCartaoSkin(g, indice, inicioX + i * LARGURA_CARTAO);
        }
    }

    private void desenharCartaoSkin(Graphics2D g, int indice, int cartaoX) {
        PerfilJogador perfil = jogo.getPerfilJogador();
        Skin skin = perfil.getSkins().get(indice);

        int centroX = cartaoX + LARGURA_CARTAO / 2;
        int imagemX = centroX - TAMANHO_SKIN / 2;
        int imagemY = PAINEL_Y + MARGEM_SUPERIOR_SKIN;

        if (indice == skinSelecionada) {
            Stroke tracoOriginal = g.getStroke();
            boolean equipada = perfil.getSkinEquipada() == indice;
            g.setColor(equipada ? Color.YELLOW : Color.WHITE);
            g.setStroke(new BasicStroke(4));
            g.drawRect(
                    imagemX - PADDING_BORDA_SELECAO,
                    imagemY - PADDING_BORDA_SELECAO,
                    TAMANHO_SKIN + PADDING_BORDA_SELECAO * 2,
                    TAMANHO_SKIN + PADDING_BORDA_SELECAO * 2
            );
            g.setStroke(tracoOriginal);
        }

        if (skin.getImagem() != null) {
            g.drawImage(skin.getImagem(), imagemX, imagemY, TAMANHO_SKIN, TAMANHO_SKIN, null);
        }

        g.setFont(FONTE_NOME_SKIN);
        g.setColor(Color.WHITE);
        FontMetrics metricas = g.getFontMetrics();
        int nomeY = imagemY + TAMANHO_SKIN + 30;
        g.drawString(skin.getNome(), centroX - metricas.stringWidth(skin.getNome()) / 2, nomeY);

        if (skin.isComprada()) {
            boolean equipada = perfil.getSkinEquipada() == indice;
            String situacao = equipada ? "EQUIPADA" : "COMPRADA";
            g.setColor(equipada ? Color.YELLOW : Color.GREEN);
            g.drawString(situacao, centroX - metricas.stringWidth(situacao) / 2, nomeY + 26);
            return;
        }

        String valor = String.valueOf(skin.getPreco());
        int larguraValor = metricas.stringWidth(valor);
        int larguraIcone = (imagemMoeda != null) ? TAMANHO_ICONE_PRECO + 6 : 0;
        int valorX = centroX - (larguraValor + larguraIcone) / 2;
        int valorY = nomeY + 26;

        if (imagemMoeda != null) {
            g.drawImage(
                    imagemMoeda,
                    valorX,
                    valorY - TAMANHO_ICONE_PRECO + 4,
                    TAMANHO_ICONE_PRECO,
                    TAMANHO_ICONE_PRECO,
                    null
            );
        }
        g.setColor(Color.YELLOW);
        g.drawString(valor, valorX + larguraIcone, valorY);
    }

    private void desenharMensagemAcao(Graphics2D g) {
        PerfilJogador perfil = jogo.getPerfilJogador();
        Skin skin = perfil.getSkins().get(skinSelecionada);
        boolean equipada = perfil.getSkinEquipada() == skinSelecionada;

        String acao;
        if (equipada) {
            acao = "EQUIPADA - ENTER para desequipar";
        } else if (skin.isComprada()) {
            acao = "ENTER para equipar";
        } else {
            acao = "ENTER para comprar";
        }

        desenharRodapeFeedback(g, acao);
    }

    private void desenharRodapeFeedback(Graphics2D g, String acao) {
        int textoY = PAINEL_Y + PAINEL_ALTURA + 30;
        g.setColor(Color.WHITE);
        desenharTextoEmY(g, acao, FONTE_RODAPE, textoY);

        g.setColor(Color.RED);
        desenharTextoEmY(g, mensagem, FONTE_RODAPE, textoY + 26);
    }

    private void desenharTextoEmY(Graphics2D g, String texto, Font fonte, int y) {
        g.setFont(fonte);
        FontMetrics metricas = g.getFontMetrics();
        g.drawString(texto, (JogoHaxHax.LARGURA - metricas.stringWidth(texto)) / 2, y);
    }

    @Override
    public void teclaPressionada(int codigoTecla) {
        if (codigoTecla == KeyEvent.VK_A) {
            trocarAba(-1);
        } else if (codigoTecla == KeyEvent.VK_D) {
            trocarAba(1);
        } else if (codigoTecla == KeyEvent.VK_UP && abaSelecionada == ABA_PODERES) {
            trocarPoder(-1);
        } else if (codigoTecla == KeyEvent.VK_DOWN && abaSelecionada == ABA_PODERES) {
            trocarPoder(1);
        } else if (codigoTecla == KeyEvent.VK_LEFT && abaSelecionada == ABA_SKINS) {
            trocarSkin(-1);
        } else if (codigoTecla == KeyEvent.VK_RIGHT && abaSelecionada == ABA_SKINS) {
            trocarSkin(1);
        } else if (codigoTecla == KeyEvent.VK_ENTER) {
            acaoEnter();
        } else if (codigoTecla == KeyEvent.VK_ESCAPE) {
            jogo.trocarEstado(new EstadoModos(jogo));
        }
    }

    private void trocarAba(int direcao) {
        abaSelecionada = (abaSelecionada + direcao + ABAS.length) % ABAS.length;
        mensagem = "";
    }

    private void trocarPoder(int direcao) {
        int totalPoderes = Poder.values().length;
        poderSelecionado = (poderSelecionado + direcao + totalPoderes) % totalPoderes;
        mensagem = "";
    }

    private void trocarSkin(int direcao) {
        int total = jogo.getPerfilJogador().getSkins().size();
        skinSelecionada = (skinSelecionada + direcao + total) % total;
        ajustarJanelaVisivel();
        mensagem = "";
    }

    private void ajustarJanelaVisivel() {
        int total = jogo.getPerfilJogador().getSkins().size();
        if (skinSelecionada < primeiraVisivel) {
            primeiraVisivel = skinSelecionada;
        } else if (skinSelecionada >= primeiraVisivel + SKINS_VISIVEIS) {
            primeiraVisivel = skinSelecionada - SKINS_VISIVEIS + 1;
        }
        primeiraVisivel = Math.max(0, Math.min(primeiraVisivel, Math.max(0, total - SKINS_VISIVEIS)));
    }

    private void acaoEnterPoder() {
        PerfilJogador perfil = jogo.getPerfilJogador();
        Poder poder = Poder.values()[poderSelecionado];
        mensagem = "";

        if (perfil.getPoderEquipado() == poder) {
            perfil.desequiparPoder();
        } else if (perfil.possuiPoder(poder)) {
            perfil.equiparPoder(poder);
        } else if (!perfil.comprarPoder(poder)) {
            mensagem = "Moedas insuficientes.";
        }
    }

    private void acaoEnter() {
        if (abaSelecionada == ABA_PODERES) {
            acaoEnterPoder();
            return;
        }

        PerfilJogador perfil = jogo.getPerfilJogador();
        Skin skin = perfil.getSkins().get(skinSelecionada);
        mensagem = "";

        if (perfil.getSkinEquipada() == skinSelecionada) {
            perfil.desequiparSkin();
        } else if (skin.isComprada()) {
            perfil.equiparSkin(skinSelecionada);
        } else if (!perfil.comprarSkin(skinSelecionada)) {
            mensagem = "Moedas insuficientes.";
        }
    }
}