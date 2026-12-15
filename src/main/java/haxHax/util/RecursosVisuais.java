package haxHax.util;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

// carrega recursos gráficos do classpath
public final class RecursosVisuais {
    private RecursosVisuais() {
        // para impedir que se instancie a classe utilitária
    }

    // carrega uma imagem a partir de resources
    public static BufferedImage carregarImagem(String caminho) {
        try (InputStream fluxo = RecursosVisuais.class.getResourceAsStream(caminho)) {
            if (fluxo == null) {
                System.err.println("Aviso: recurso não encontrado em " + caminho);
                return null;
            }
            return ImageIO.read(fluxo);
        } catch (IOException e) {
            System.err.println("Erro ao ler " + caminho + ": " + e.getMessage());
            return null;
        }
    }
}