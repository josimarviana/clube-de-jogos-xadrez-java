package contrato;

import java.util.List;
import java.util.Optional;

/** O contrato do motor de xadrez (livro 2). A tela e a IA só conhecem esta interface. */
public interface Motor {

    // Estado
    int getTamanho();                              // sempre 8
    Optional<VisaoDaPeca> pecaEm(Posicao posicao);  // vazio se a casa está vazia
    Cor getVez();
    boolean estaEmXeque();                         // o rei de quem joga está atacado

    // Jogadas
    List<Lance> lancesLegais();                    // já sem lances que deixam o próprio rei em xeque
    boolean ehLegal(Lance lance);
    void jogar(Lance lance);                       // LanceIlegalException se for ilegal; nada muda

    // Cópia e histórico
    Motor copiar();                                // cópia independente, para testar lances
    void desfazer();                               // IllegalStateException se o histórico estiver vazio
    List<Lance> getHistorico();                    // lista que não se pode alterar

    // Resultado
    Situacao getSituacao();
    void combinarEmpate();                         // IllegalStateException se a partida já terminou

    // Adaptador (notação algébrica em português)
    Lance lanceDaNotacao(String notacao);          // "Cf3", "O-O", "exd5", "e8=D"; LanceIlegalException se não houver
    String notacao(Lance lance);                   // o inverso, com + e # quando houver
    String paraFen();                              // FEN simplificado (aula 19)
}
