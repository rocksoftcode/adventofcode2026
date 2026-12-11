def INF = 10G**40

def insts = new File('input.txt').readLines().findAll { it.trim() }

def intersect = { List a, List b ->
    def lo = a[0].max(b[0]), hi = a[1].min(b[1])
    lo <= hi ? [lo, hi] : null
}

def normalize = { List ivs ->
    def sorted = ivs.sort { it[0] }
    def out = []
    for (iv in sorted) {
        if (out && iv[0] <= out[-1][1] + 1) out[-1][1] = out[-1][1].max(iv[1])
        else out << [iv[0], iv[1]]
    }
    out
}

def S = [[2026G, 2026G]]

for (def inst in insts.reverse()) {
    def parts = inst.split(' if ')
    def body = parts[0].split(' = ')[1]

    def region = [[-INF, INF]]
    def comp = []
    if (parts.size() > 1) {
        def m = parts[1] =~ /acc ([<>]) (-?\d+)/
        m.find()
        def y = new BigInteger(m.group(2))
        if (m.group(1) == '<') {
            region = [[-INF, y - 1]]; comp = [[y, INF]]
        } else {
            region = [[y + 1, INF]]; comp = [[-INF, y]]
        }
    }

    def pre
    if (body.startsWith('acc +')) {
        def x = new BigInteger(body.split(/\+/)[1].trim())
        pre = S.collect { [it[0] - x, it[1] - x] }
    } else {
        def x = new BigInteger(body.split(' - ')[0].trim())
        pre = S.collect { [x - it[1], x - it[0]] }
    }

    def next = []
    pre.each { p -> region.each { def i = intersect(p, it); if (i) next << i } }
    S.each { s -> comp.each { def i = intersect(s, it); if (i) next << i } }
    S = normalize(next)
}

println S.sum(0G) { it[1] - it[0] + 1 }
