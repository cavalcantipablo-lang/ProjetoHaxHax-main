package haxHax.persistencia;

import haxHax.loja.Poder;
import haxHax.modelo.PerfilJogador;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.stream.Collectors;

public class PersistenciaPerfil {
    private static final String ARQUIVO_PADRAO = "haxhax_save.properties";

    private static final String CHAVE_MOEDAS = "moedas";
    private static final String CHAVE_FINAL_DESBLOQUEADA = "finalDesbloqueada";
    private static final String CHAVE_SKIN_EQUIPADA = "skinEquipada";
    private static final String CHAVE_SKINS_COMPRADAS = "skinsCompradas";
    private static final String CHAVE_PODERES_COMPRADOS = "poderesComprados";
    private static final String CHAVE_PODER_EQUIPADO = "poderEquipado";

    private final Path caminhoArquivo;

    public PersistenciaPerfil() {
        this(Paths.get(ARQUIVO_PADRAO));
    }

    public PersistenciaPerfil(Path caminhoArquivo) {
        this.caminhoArquivo = caminhoArquivo;
    }

    public synchronized void salvar(PerfilJogador perfil) {
        if (perfil == null) {
            return;
        }

        Properties props = new Properties();
        props.setProperty(CHAVE_MOEDAS, String.valueOf(Math.max(0, perfil.getMoedas())));
        props.setProperty(CHAVE_FINAL_DESBLOQUEADA, String.valueOf(perfil.isFinalDesbloqueada()));
        props.setProperty(CHAVE_SKIN_EQUIPADA, String.valueOf(perfil.getSkinEquipada()));

        List<String> indicesSkins = new ArrayList<>();
        for (int i = 0; i < perfil.getSkins().size(); i++) {
            if (perfil.getSkins().get(i).isComprada()) {
                indicesSkins.add(String.valueOf(i));
            }
        }
        props.setProperty(CHAVE_SKINS_COMPRADAS, String.join(",", indicesSkins));

        String poderesSerializados = perfil.getPoderesComprados().stream()
                .map(Enum::name)
                .collect(Collectors.joining(","));
        props.setProperty(CHAVE_PODERES_COMPRADOS, poderesSerializados);

        Poder poderEquipado = perfil.getPoderEquipado();
        props.setProperty(CHAVE_PODER_EQUIPADO, poderEquipado != null ? poderEquipado.name() : "");

        gravarAtomicamente(props);
    }

    public synchronized void carregar(PerfilJogador perfil) {
        if (perfil == null || !Files.exists(caminhoArquivo)) {
            return;
        }

        Properties props = new Properties();
        try (InputStream entrada = Files.newInputStream(caminhoArquivo)) {
            props.load(entrada);
        } catch (IOException e) {
            System.err.println("Aviso: não foi possível ler o save (" + e.getMessage() + "). Usando perfil padrão.");
            return;
        }

        int moedas = Math.max(0, lerInteiroSeguro(props.getProperty(CHAVE_MOEDAS), 0));
        boolean finalDesbloqueada = Boolean.parseBoolean(props.getProperty(CHAVE_FINAL_DESBLOQUEADA, "false"));
        int skinEquipada = lerInteiroSeguro(
                props.getProperty(CHAVE_SKIN_EQUIPADA),
                PerfilJogador.NENHUMA_SKIN_EQUIPADA
        );

        List<Integer> skinsCompradas = parsearIndices(props.getProperty(CHAVE_SKINS_COMPRADAS, ""));
        List<Poder> poderesComprados = parsearPoderes(props.getProperty(CHAVE_PODERES_COMPRADOS, ""));
        Poder poderEquipado = parsearPoderUnico(props.getProperty(CHAVE_PODER_EQUIPADO, ""));

        perfil.restaurarDadosPersistidos(
                moedas,
                finalDesbloqueada,
                skinsCompradas,
                skinEquipada,
                poderesComprados,
                poderEquipado
        );
    }

    private void gravarAtomicamente(Properties props) {
        try {
            Path diretorioPai = caminhoArquivo.toAbsolutePath().getParent();
            if (diretorioPai != null && !Files.exists(diretorioPai)) {
                Files.createDirectories(diretorioPai);
            }

            Path arquivoTemporario = Paths.get(caminhoArquivo.toAbsolutePath() + ".tmp");
            try (OutputStream saida = Files.newOutputStream(arquivoTemporario)) {
                props.store(saida, "Dados persistidos do jogador - HaxHax");
                saida.flush();
            }

            try {
                Files.move(
                        arquivoTemporario,
                        caminhoArquivo,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE
                );
            } catch (IOException exAtomic) {
                Files.move(arquivoTemporario, caminhoArquivo, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            System.err.println("Erro ao salvar progresso do jogador: " + e.getMessage());
        }
    }

    private int lerInteiroSeguro(String valor, int padrao) {
        if (valor == null || valor.isBlank()) {
            return padrao;
        }
        try {
            return Integer.parseInt(valor.trim());
        } catch (NumberFormatException e) {
            return padrao;
        }
    }

    private List<Integer> parsearIndices(String texto) {
        List<Integer> indices = new ArrayList<>();
        if (texto == null || texto.isBlank()) {
            return indices;
        }

        for (String parte : texto.split(",")) {
            String limpo = parte.trim();
            if (!limpo.isEmpty()) {
                try {
                    indices.add(Integer.parseInt(limpo));
                } catch (NumberFormatException ignored) {
                    // Ignora entradas inválidas sem parar o loading
                }
            }
        }
        return indices;
    }

    private List<Poder> parsearPoderes(String texto) {
        List<Poder> poderes = new ArrayList<>();
        if (texto == null || texto.isBlank()) {
            return poderes;
        }

        for (String parte : texto.split(",")) {
            Poder poder = parsearPoderUnico(parte);
            if (poder != null) {
                poderes.add(poder);
            }
        }
        return poderes;
    }

    private Poder parsearPoderUnico(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        try {
            return Poder.valueOf(texto.trim());
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }
}