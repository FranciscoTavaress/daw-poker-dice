package pt.isel.daw.pokerdice.services

import pt.isel.daw.pokerdice.repository.transaction.TransactionManager

class MatchService(
    private val transactionManager: TransactionManager
) {
    fun getMatch(){
        /**
         * 1. Verificar se a Match pedida está a decorrer ou se já terminou
         * 2. Se está a decorrer:
         *      2.1 - Response:
         *              * curr( rounds, turn(player,noftries) , dicefaces, hishesthand(player - hand- points) )
         *              * roundPlays(player- hand - points)
         *              * allRounds(winner(player - hand - points))
         *              * ranking[se empatados partilham o numeor]
 *              2.2 - backend:
         *              Match:
         *              Plays:
         *
         * 3. Se já terminou:
         *     3.1 - Response:
         *              * name
         *              * description
         *              * Rounds - Winner(hand, player)
         *              * ante
         *              * rank [u3, u1(host), u2...]
         *
         * */
        TODO()
    }

    fun play(){
        /**
         * Passo a info de nada se for primeria jogada
         * senao so dos dados que quiser manter
         * se der hold de todos passa o proximo turn
         * */

        //logica end

        /**
         * se nao for a turn do user -> buraco
         * se for a turn e://o  turn tambem é calculado aqui ou usa o repo turn(plays)
         *      -primeira jogada n recebe body e rolla todos e devolve:
         *      -outras jogadas e vai aumentar o contador de jogadas
         *              -dice o nr da tentativa e a mao vencedora com pontos e o user
 *
         * */
        TODO()
    }
}