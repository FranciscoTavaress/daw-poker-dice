package pt.isel.domain
/*
import pt.isel.domain.PokerDice.Points

interface Dice{
    init{

    }
    sealed class Face(val points: Points){
        object FiveOfAKind: Face(Points(7))
        object FourOfAKind: Face(Points(6))
        object FullHouse: Face(Points(5))
        object Straight: Face(Points(4))
        object ThreeOfAKind: Face(Points(3))
        object TwoPair: Face(Points(2))
        object OnePair: Face(Points(1))
    }
    lateinit var currface: Face
    fun roll(): Int
}

class PokerDice: Dice {
    override var currface = Face.FiveOfAKind
    override fun roll(): Int =TODO()

    sealed class Face(val points: Points){
        object FiveOfAKind: Face(Points(7))
        object FourOfAKind: Face(Points(6))
        object FullHouse: Face(Points(5))
        object Straight: Face(Points(4))
        object ThreeOfAKind: Face(Points(3))
        object TwoPair: Face(Points(2))
        object OnePair: Face(Points(1))
    }

    data class Points(val value: Int){
        init{ require(value > 0) }
    }

}*/