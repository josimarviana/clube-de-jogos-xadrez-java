package tela;

import contrato.Cor;
import contrato.TipoPeca;
import contrato.VisaoDaPeca;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineJoin;

/** As seis peças do clube, desenhadas num quadro de 100 por 100. Arte de Josimar Viana Silva, CC BY 4.0. */
final class Desenho {
    private static final String BASE = "M22 82 H78 V92 H22 Z ";

    private Desenho() {
    }

    static Node de(VisaoDaPeca peca, double lado) {
        SVGPath desenho = new SVGPath();
        desenho.setContent(BASE + corpo(peca.tipo()));
        boolean branca = peca.cor() == Cor.BRANCAS;
        desenho.setFill(Color.web(branca ? "#fff8ec" : "#2b1408"));
        desenho.setStroke(Color.web(branca ? "#3a1603" : "#f3d9bd"));
        desenho.setStrokeWidth(3);
        desenho.setStrokeLineJoin(StrokeLineJoin.ROUND);
        desenho.setScaleX(lado / 100);
        desenho.setScaleY(lado / 100);
        Group grupo = new Group(desenho);
        grupo.setMouseTransparent(true);         // o clique é da casa, não do desenho
        return grupo;
    }

    private static String corpo(TipoPeca tipo) {
        return switch (tipo) {
            case PEAO -> "M50 28 a13 13 0 1 1 -0.1 0 Z M43 54 H57 L66 82 H34 Z";
            case TORRE -> "M27 18 H38 V28 H45 V18 H55 V28 H62 V18 H73 V40 H27 Z M34 40 H66 L70 82 H30 Z";
            case BISPO -> "M50 8 a5 5 0 1 1 -0.1 0 Z M50 18 C66 32 66 44 60 54 H40 C34 44 34 32 50 18 Z "
                    + "M50 28 V44 M42 36 H58 M42 54 H58 L68 82 H32 Z";
            case CAVALO -> "M32 82 C32 66 50 60 48 46 L34 56 L23 47 L38 27 L40 12 L51 21 C72 27 78 52 70 82 Z M43 32 h4 v4 h-4 Z";
            case DAMA -> "M22 26 L36 48 L38 18 L50 44 L62 18 L64 48 L78 26 L69 64 H31 Z M31 64 H69 L73 82 H27 Z";
            case REI -> "M46 6 H54 V14 H62 V22 H54 V34 H46 V22 H38 V14 H46 Z M28 34 H72 L66 64 H34 Z M34 64 H66 L72 82 H28 Z";
        };
    }
}
