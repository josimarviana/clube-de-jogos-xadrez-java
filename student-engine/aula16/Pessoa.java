package aula16;

import java.util.Scanner;

/** Um sócio que digita os próprios lances. Quando o lance não vale, ouve o motivo e tenta de novo. */
public class Pessoa implements Jogador {
    private final Socio socio;
    private final Scanner entrada;

    public Pessoa(Socio socio, Scanner entrada) {
        if (socio == null || entrada == null) {
            throw new IllegalArgumentException("a pessoa precisa de sócio e entrada");
        }
        this.socio = socio;
        this.entrada = entrada;
    }

    @Override
    public String getNome() {
        return socio.nome();
    }

    @Override
    public Lance escolherLance(Partida copia) {
        while (entrada.hasNext()) {
            String texto = entrada.next();
            try {
                Lance lance = Lance.de(texto);
                copia.jogar(lance);                  // é só a cópia: ela diz se vale
                return lance;
            } catch (IllegalArgumentException e) {
                System.out.println(getNome() + ", " + e.getMessage());
            }
        }
        throw new IllegalStateException(getNome() + " não digitou um lance");
    }
}
