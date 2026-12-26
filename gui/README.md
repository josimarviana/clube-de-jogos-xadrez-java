# O tabuleiro na tela

O xadrez com o mouse, no motor que **você** escreveu. O apêndice do livro que explica esta pasta está em <https://cursos.corregorico.com.br/poo/90-tabuleiro-na-tela.html>.

## Rodar

Você precisa do JDK 21 e do Maven. Na pasta do repositório:

```bash
mvn -f gui/pom.xml javafx:run
```

Na primeira vez, o Maven baixa o JavaFX para o seu sistema (Windows, Linux ou Mac), cerca de 8 MB. Você não instala o JavaFX à mão.

**Laboratório sem internet:** rode o comando uma vez com rede em cada computador. Depois, use `mvn -o -f gui/pom.xml javafx:run`.

**Linux:** precisa de uma sessão com ambiente gráfico.

## Jogar

- Clique na peça e na casa de destino. Pelo teclado: Tab anda pelas casas, Enter escolhe.
- Em "Pretas", escolha outra pessoa ou um dos jogadores que a sua `FabricaDoAluno` oferece em `jogadores()`.
- O campo do FEN mostra a posição. Cole outra e tecle Enter.

## O motor ainda não está pronto?

A tela abre assim mesmo e diz o que falta, com a aula de cada parte. "Nada" não quer dizer que o motor está certo: quem confere são os testes das aulas.

## O que tem aqui

| Arquivo | O que faz |
|---|---|
| `src/tela/Janela.java` | desenha e avisa o que foi clicado; nenhuma regra |
| `src/tela/Mesa.java` | o que um clique quer dizer; não importa nada do JavaFX |
| `src/tela/Revisao.java` | as perguntas que descobrem o que falta no motor |
| `src/tela/Desenho.java`, `src/tela/tela.css` | as peças e as cores |
| `tests/tela/` | 20 testes da `Mesa`, com um motor de mentira; não abrem janela: `mvn -f gui/pom.xml test` |

A tela acha o seu motor pela `FabricaDeMotor` (o arquivo `student-engine/META-INF/services/contrato.FabricaDeMotor`) e só conversa com ele pelo contrato.
