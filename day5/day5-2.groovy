def oct = { new BigInteger(new BigInteger(it.toString()).toString(8)) }
def bksp = { it.toString().size() > 1 ? new BigInteger(it.toString().substring(0, it.toString().size() - 1)) : 0 as BigInteger }
def sub = { num, a, b -> new BigInteger(num.toString().replaceAll(a.toString(), b.toString())) }
def div = { a, b -> b.intdiv(a) }
def num = { sum, n -> sum == 0 ? new BigInteger(n.toString()) : new BigInteger(sum.toString() + n.toString()) }

def input = '[bksp] [9] [oct] [*6] [8] [/2] [*7] [1->9] [0->5]'
def ops = input.split(' ')*.replaceAll(/[\[\]]/, '')
def step = { v, op ->
    def r = op ==~ /\d+/ ? num(v, op)
          : op.startsWith('/') ? div(op.substring(1) as BigInteger, v)
          : op.startsWith('*') ? v * (op.substring(1) as BigInteger)
          : op == 'bksp' ? bksp(v)
          : op.contains('->') ? sub(v, *op.split('->'))
          : oct(v)
    r > 9999 ? v : r   // would exceed four digits: button does nothing
}

def seen = [0 as BigInteger] as Set
def queue = [0 as BigInteger] as LinkedList
while (queue) {
    def v = queue.poll()
    ops.each { op -> def r = step(v, op); if (seen.add(r)) queue << r }
}
println seen.sum()
