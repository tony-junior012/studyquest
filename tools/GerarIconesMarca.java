import java.io.File;
import javax.imageio.ImageIO;
import studyquest.view.Marca;

/**
 * Ferramenta de desenvolvimento (não faz parte da aplicação): exporta os PNG
 * do ícone a partir do mesmo desenho vetorial usado em Marca.java.
 * Uso: compilar com as classes do projeto e executar na raiz do projeto.
 */
public class GerarIconesMarca {
    public static void main(String[] args) throws Exception {
        File pasta = new File("src/studyquest/view/recursos/marca");
        for (int tamanho : new int[] {16, 24, 32, 48, 64, 128, 256, 512}) {
            ImageIO.write(Marca.renderizar(tamanho), "png", new File(pasta, "studyquest-icone-" + tamanho + ".png"));
        }
    }
}
