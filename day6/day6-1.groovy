def input = new File('input.txt').readLines()

def g = [:].withDefault { [] as Set }
input.each { line ->
    def (a, rest) = line.split('-', 2)
    rest.split(',').each { b ->
        g[a] << b
        g[b] << a
    }
}

def ecc = { s ->
    def dist = [(s): 0]
    def queue = [s]
    while (queue) {
        def n = queue.remove(0)
        g[n].each { m ->
            if (!dist.containsKey(m)) {
                dist[m] = dist[n] + 1
                queue << m
            }
        }
    }
    dist.values().max()
}

println g.keySet().min { ecc(it) }
