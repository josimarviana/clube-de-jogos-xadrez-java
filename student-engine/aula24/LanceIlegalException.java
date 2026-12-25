package aula24;

// Igual à classe da aula 23. O que a aula 24 traz está no Jogo, no JogadorQuePensa, nos DadosDoEmpate, na Tela e na Mesa.

/**
 * O lance está bem escrito, mas as regras não deixam. Não verificada: quem quiser evitar
 * pergunta antes, com ehLegal. É a mesma ideia da LanceIlegalException de contracts/.
 */
public class LanceIlegalException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final transient Lance lance;

    public LanceIlegalException(Lance lance, String motivo) {
        super("lance ilegal " + lance + ": " + motivo);
        this.lance = lance;
    }

    /** O lance recusado, para quem quiser fazer algo com ele sem ler a mensagem. */
    public Lance getLance() {
        return lance;
    }
}
