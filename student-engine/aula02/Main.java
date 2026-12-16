package aula02;

import aula02.xadrez.Tabuleiro;

/** Os dois tabuleiros do clube no mesmo programa: o nome igual não colide, porque os pacotes são diferentes. */
public class Main {
    public static void main(String[] args) {
        System.out.println("Xadrez:");
        System.out.print(Tabuleiro.desenhar(Tabuleiro.posicaoInicial()));
        System.out.println();
        System.out.println("Damas:");
        System.out.print(aula02.damas.Tabuleiro.desenhar(aula02.damas.Tabuleiro.posicaoInicial()));
    }
}
