def input = new File('input.txt').readLines()
def p = [] as Set
input.eachWithIndex { r, y -> r.eachWithIndex { c, x -> if (c == '#') p << [x, y] } }
def m = [input.size(), input*.size().max()].max()
println p.sum { (x, y) = it; (1..<m).sum { a -> (0..<m).count { b -> [[x+a, y+b], [x+a-b, y+a+b], [x-b, y+a]].every { it in p } } } }
