package contrato;

/** Lançada por Motor.jogar quando o lance não é legal. Não verificada: quem quiser evitar, pergunta ehLegal antes. */
public class LanceIlegalException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final transient Lance lance;

    public LanceIlegalException(Lance lance, String motivo) {
        super("lance ilegal " + lance + ": " + motivo);
        this.lance = lance;
    }

    public Lance getLance() {
        return lance;
    }
}
