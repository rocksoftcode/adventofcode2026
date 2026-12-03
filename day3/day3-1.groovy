def input = new File('input.txt').readLines()
def p = [] as Set
input.eachWithIndex { r, y -> r.eachWithIndex { c, x -> if (c == '#') p << [x, y] } }
println p.sum { (x, y) = it; (1..<[input.size(), input*.size().max()].max()).count { s -> [[x+s, y], [x, y+s], [x+s, y+s]].every { it in p } } }
