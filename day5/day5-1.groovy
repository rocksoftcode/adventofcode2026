def oct = { new BigInteger(new BigInteger(it.toString()).toString(8)) }
def bksp = { it.toString().size() > 1 ? new BigInteger(it.toString().substring(0, it.toString().size() - 1)) : 0 as BigInteger }
def sub = { num, a, b -> new BigInteger(num.toString().replaceAll(a.toString(), b.toString())) }
def div = { a, b -> b.intdiv(a) }
def num = { sum, n -> sum == 0 ? new BigInteger(n.toString()) : new BigInteger(sum.toString() + n.toString()) }

def input = '[bksp] [9] [oct] [*6] [8] [/2] [*7] [1->9] [0->5]'
def buttons = input.split(' ')
def combos = [] as Set
buttons.each { btn ->
    combos << [btn]
    buttons.each { a ->
        combos << [btn, a]
        buttons.each { b -> combos << [btn, a, b] }
    }
}

def sum = 0 as BigInteger
def seen = [] as Set
combos.each {
    def ops = it*.replaceAll(/[\[\]]/,'')
    def v = 0 as BigInteger
    ops.each { op ->
        v = op ==~ /\d+/ ? num(v, op)
          : op.startsWith('/') ? div(op.substring(1) as BigInteger, v)
          : op.startsWith('*') ? v * (op.substring(1) as BigInteger)
          : op == 'bksp' ? bksp(v)
          : op.contains('->') ? sub(v, *op.split('->'))
          : oct(v)
    }
    if (seen.add(v)) sum += v
}
println sum


