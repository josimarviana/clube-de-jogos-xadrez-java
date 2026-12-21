# Aula 3: do struct à classe

`PecaTest` confere a classe `Peca` da aula (em `student-engine/aula03/`, pronta, como aparece no capítulo): os atributos `nome`, `linha`, `coluna` e `capturada`, e os métodos que guardam as regras da Carla.

- **normal:** a torre anda dentro do tabuleiro; ela captura o cavalo e vai para a casa dele;
- **limite:** os cantos a1 e h8;
- **inválido:** sair do tabuleiro, mover uma peça capturada, capturar quem já foi capturado.

Apague a verificação `dentro` de `mover` e rode de novo: o teste `naoSaiDoTabuleiro` falha e mostra a torre fora do tabuleiro, como na história.

Rode com `bash tests/confere-aulas.sh 3` ou `mvn test -Dtest='aula03.*Test'`.
