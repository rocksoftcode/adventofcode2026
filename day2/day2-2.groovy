def program = new File('input.txt').text.split('').collect() as List

def seq = 'roygbv'
def inst = program.findAll { seq.contains(it) }

def dist = { def from, def to ->
    def diff = (seq.indexOf(to) - seq.indexOf(from)) % seq.size()
    diff <= 0 ? diff + seq.size() : diff
}

def remaining = inst.countBy { it }

def pos = 'r'
def total = 0
inst.size().times {
    def next = remaining.findAll { it.value > 0 }.keySet().max { def color -> dist(pos, color) }
    total += dist(pos, next)
    remaining[next]--
    pos = next
}

println total
