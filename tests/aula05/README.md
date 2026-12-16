# Aula 5: objetos que já nascem válidos

`PecaTest` e `PosicaoTest` conferem as classes da aula (em `student-engine/aula05/`, prontas, como aparecem no capítulo): a `Posicao`, que só aceita casas do tabuleiro, e a `Peca` com quatro construtores (com linha e coluna, com `Posicao`, com o nome da casa e de cópia).

- **normal:** o construtor guarda nome, cor e casa; os três construtores dão a mesma torre em a1; mover a cópia de um rei não move o original; `new Posicao(4, 4)` é e4, e `Posicao.de("e4")` é a linha 4, coluna 4;
- **limite:** peças e posições nos cantos a8 e h1; a cópia de um bispo capturado em h8 continua capturada;
- **inválido:** uma peça sem cor, com cor `"azuis"`, sem nome ou na casa (9, 3) lança `IllegalArgumentException` com a mensagem do problema; as casas `"i1"`, `"e9"`, `"e44"` e `null` também; construir a partir de uma `Posicao` ou de uma `Peca` `null` lança `NullPointerException`.

Dois experimentos para fazer:

- troque `this.nome = nome;` por `nome = nome;` no construtor da `Peca`: o nome fica `null` e três testes deixam de passar;
- apague a conferência da cor: só o teste da peça sem cor falha, e avisa que nada foi lançado.

Rode com `bash tests/confere-aulas.sh 5` ou `mvn test -Dtest='aula05.*Test'`.
