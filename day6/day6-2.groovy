def input = new File('input.txt').readLines()
def anchors = ['1': [47, 30], '2': [29, 59], '3': [56, 35]]
def target = '2026'

def g = [:].withDefault { [] as Set }
input.each { line ->
    def (a, rest) = line.split('-', 2)
    rest.split(',').each { b ->
        g[a] << b
        g[b] << a
    }
}

def bfs = { s ->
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
    dist
}

def corners = g.keySet().findAll { g[it].size() == 2 }
def a = corners[0]
def da = bfs(a)
def b = (corners - a).min { da[it] }
def db = bfs(b)
def w = da[b]  // x runs 0..w

def local = [:]
g.keySet().each { n ->
    local[n] = [(da[n] - db[n] + w).intdiv(2), (da[n] + db[n] - w).intdiv(2)]
}

def transforms = []
[false, true].each { swap -> [1, -1].each { sx -> [1, -1].each { sy ->
    transforms << { c ->
        def (x, y) = swap ? [c[1], c[0]] : c
        [x * sx, y * sy]
    }
} } }

def place = transforms.collect { t ->
    def o = t(local['1'])
    def dx = anchors['1'][0] - o[0]
    def dy = anchors['1'][1] - o[1]
    return { n ->
        def c = t(local[n])
        [c[0] + dx, c[1] + dy]
    }
}.find { f -> anchors.every { id, xy -> f(id) == xy } }

println place(target).join(',')
