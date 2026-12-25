package aula21;

// Igual à classe da aula 20. O que a aula 21 traz está em Pilha, Extremos, Partida, Pessoa e PorCaptura.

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
