package aula24;

// Igual à classe da aula 23. O que a aula 24 traz está no Jogo, no JogadorQuePensa, nos DadosDoEmpate, na Tela e na Mesa.

/**
 * O arquivo foi lido, mas a súmula que está nele não é uma partida. Verificada: o arquivo vem
 * de fora, o programa não tem como evitar, e quem abre uma súmula precisa decidir o que fazer.
 */
public class SumulaInvalidaException extends Exception {

    private static final long serialVersionUID = 1L;

    private final int numero;

    public SumulaInvalidaException(int numero, Throwable causa) {
        super("súmula, " + numero + "º lance: " + causa.getMessage(), causa);
        this.numero = numero;
    }

    /** O número do primeiro lance que não vale, a contar de 1. */
    public int getNumero() {
        return numero;
    }
}
