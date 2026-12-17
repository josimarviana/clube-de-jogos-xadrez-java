# Aula 6: Tabuleiro com interface pública

`PecaTest`, `TabuleiroTest` e `PortaTest` conferem as classes da aula (em `student-engine/aula06/`, prontas, como aparecem no capítulo): a `Posicao` imutável, a `Peca` com atributos `private` e getters sem setters, e o `Tabuleiro`, que guarda as casas num array `private` e só muda por `colocar` e `mover`.

- **normal:** a posição inicial tem as 32 peças, com o rei preto em e8; os getters mostram nome, cor e casa; o símbolo é maiúsculo nas brancas e minúsculo nas pretas; `mover` deixa a peça e o array de acordo (a torre que vai para a3 diz que está em a3); mover para a casa de uma peça adversária a captura; o desenho mostra as peças nas fileiras certas; nenhum atributo das três classes é aberto, e o que não muda é `final`;
- **limite:** peças nos cantos a8 e h1; a torre vai de h1 a h8, e mover para a mesma casa é recusado; a posição e o estado de captura da peça mudam, mas só por métodos do pacote (`irPara` e `serCapturada`);
- **inválido:** origem vazia ou destino com peça da mesma cor devolvem `false` e não mudam nada; ninguém captura o rei; `colocar` recusa casa ocupada (com a mensagem `a casa e1 já está ocupada`) e `null`; nenhuma das três classes tem setter.

Três experimentos para fazer:

- troque `private final Peca[][] casas` por `public final Peca[][] casas`: o `PortaTest` avisa `Tabuleiro.casas está aberto: use private`;
- apague a linha `peca.irPara(destino);` do `mover`: a peça fica dizendo que está na casa antiga, e dois testes deixam de passar;
- apague a conferência do rei no `mover`: o cavalo preto "captura" o rei branco, e o teste do rei falha.

Rode com `bash tests/confere-aulas.sh 6` ou `mvn test -Dtest='aula06.*Test'`.
