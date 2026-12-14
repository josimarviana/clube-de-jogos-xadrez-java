package aluno;

import contrato.Cor;
import contrato.Lance;
import contrato.Motor;
import contrato.Posicao;
import contrato.Situacao;
import contrato.VisaoDaPeca;

import java.util.List;
import java.util.Optional;

/**
 * O SEU motor de xadrez. Cada método começa vazio e você o escreve na aula indicada.
 * O contrato (o que cada método promete) está em contracts/contrato/Motor.java. Não mude o contrato.
 * Por dentro, use as suas classes (Tabuleiro, Partida, as peças...): a tela só conhece esta classe.
 */
public class MotorDoAluno implements Motor {

    @Override
    public int getTamanho() {
        return 8;
    }

    @Override
    public Optional<VisaoDaPeca> pecaEm(Posicao posicao) {
        // aula 9: escreva aqui
        return Optional.empty();
    }

    @Override
    public Cor getVez() {
        // aula 9: escreva aqui
        return Cor.BRANCAS;
    }

    @Override
    public boolean estaEmXeque() {
        // aula 20: escreva aqui
        return false;
    }

    @Override
    public List<Lance> lancesLegais() {
        // aula 12: escreva aqui (movimentosValidos de cada peça). Aula 18: roque. Aula 20: tire os que deixam o rei em xeque.
        return List.of();
    }

    @Override
    public boolean ehLegal(Lance lance) {
        // aula 12: escreva aqui
        return false;
    }

    @Override
    public void jogar(Lance lance) {
        // aula 16: escreva aqui (LanceIlegalException se o lance for ilegal, e nada muda)
        throw new UnsupportedOperationException("aula 16: jogar ainda não foi escrito");
    }

    @Override
    public Motor copiar() {
        // aula 4 (copiar de propósito), revisto na aula 23: escreva aqui
        return new MotorDoAluno();
    }

    @Override
    public void desfazer() {
        // aula 21: escreva aqui (IllegalStateException se o histórico estiver vazio)
        throw new UnsupportedOperationException("aula 21: desfazer ainda não foi escrito");
    }

    @Override
    public List<Lance> getHistorico() {
        // aula 10: escreva aqui (devolva uma lista que não se pode alterar)
        return List.of();
    }

    @Override
    public Situacao getSituacao() {
        // aula 20: escreva aqui
        return Situacao.EM_ANDAMENTO;
    }

    @Override
    public void combinarEmpate() {
        // aula 20: escreva aqui (IllegalStateException se a partida já terminou)
        throw new UnsupportedOperationException("aula 20: combinarEmpate ainda não foi escrito");
    }

    @Override
    public Lance lanceDaNotacao(String notacao) {
        // aula 23: escreva aqui
        throw new UnsupportedOperationException("aula 23: lanceDaNotacao ainda não foi escrito");
    }

    @Override
    public String notacao(Lance lance) {
        // aula 23: escreva aqui ("Cf3", "exd5", "O-O", "e8=D", com + e #)
        return "";
    }

    @Override
    public String paraFen() {
        // aula 19: escreva aqui
        return "";
    }
}
