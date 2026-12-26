# Decisão 1: a casa de passagem mora no Tabuleiro

**Situação:** aceita.

## Contexto

O en passant depende do último lance: vale só logo depois de um peão andar duas casas. A casa que ele pulou precisa ficar guardada em algum lugar. A `Partida` já guarda a vez. O `Tabuleiro` guarda as peças, e ensaia cada lance numa cópia para saber se o rei fica protegido; nesse ensaio não há `Partida`. O FEN trata a casa como parte da posição.

## Decisão

Vamos guardar a casa no `Tabuleiro`. A cópia do tabuleiro leva a casa junto.

## Consequências

- O ensaio e o `desfazer` funcionam sem código novo, porque os dois já copiam o tabuleiro.
- O `Fen.escrever` continua com os mesmos parâmetros.
- O tabuleiro passa a lembrar uma coisa que não é peça.
- Quem compara posições pelo texto do FEN precisa de cuidado: depois de um avanço duplo, o texto muda mesmo quando ninguém pode tomar. A `Repeticoes` trata esse caso.
