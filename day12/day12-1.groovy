def TARGET = 8
def START = 'T'
def DIRS = [[0, -1], [0, 1], [-1, 0], [1, 0]]

def distances = { source, neighbours ->
    def best = [(source): 0L]
    def queue = new PriorityQueue({ a, b -> a[0] <=> b[0] })
    queue << [0L, source]
    while (queue) {
        def (dist, node) = queue.poll()
        if (dist > best[node]) continue
        for (edge in neighbours(node)) {
            def (next, cost) = edge
            def total = dist + cost
            def known = best[next]
            if (known == null || total < known) {
                best[next] = total
                queue << [total, next]
            }
        }
    }
    best
}

def connect = { ends, neighbours ->
    ends.collectEntries { source, port ->
        def reached = distances(source, neighbours)
        [port, ends.findAll { node, other -> node != source && reached.containsKey(node) }
                .collectEntries { node, other -> [other, reached[node]] }]
    }.findAll { port, row -> row }
}

def templates = [:], blocks = [:]
new File('input.txt').text.trim().split(/\R\s*\R/).collate(3).each { header, template, walls ->
    def name = header.split('"')[1]
    def grid = walls.readLines()
    def w = grid.size()
    templates[name] = template.readLines()

    def doors = [
            [(0..<w).find { grid[it][0] == '.' }, 0],
            [(0..<w).find { grid[it][w - 1] == '.' }, w - 1],
            [0, grid[0].indexOf('.')],
            [w - 1, grid[w - 1].indexOf('.')]
    ]
    def ends = doors.indexed().collectEntries { side, door -> [door, [side, 0L]] }
    blocks[name] = connect(ends) { cell ->
        def (r, c) = cell
        DIRS.collect { dr, dc -> [r + dr, c + dc] }
                .findAll { y, x -> y >= 0 && y < w && x >= 0 && x < w && grid[y][x] == '.' }
                .collect { [it, 1] }
    }
}

def compose = { template, parts, size ->
    def s = template.size()
    def inside = { r, c -> r >= 0 && r < s && c >= 0 && c < s }

    def ends = [:]
    s.times { r ->
        s.times { c ->
            parts[template[r][c]].keySet().each { port ->
                def (side, offset) = port
                if (!inside(r + DIRS[side][0], c + DIRS[side][1]))
                    ends[[r, c, port]] = [side, (side < 2 ? r : c) * size + offset]
            }
        }
    }

    connect(ends) { node ->
        def (r, c, port) = node
        def (side, offset) = port
        def edges = parts[template[r][c]][port].collect { other, cost -> [[r, c, other], cost] }

        def y = r + DIRS[side][0], x = c + DIRS[side][1]
        def facing = [side ^ 1, offset]
        if (inside(y, x) && parts[template[y][x]].containsKey(facing)) edges << [[y, x, facing], 1]
        edges
    }
}

def size = 1L
(TARGET + 1).times {
    def parts = blocks
    blocks = templates.collectEntries { name, template -> [name, compose(template, parts, size)] }
    size *= templates[START].size()
}

println blocks[START]
        .findAll { port, row -> port[0] == 0 }
        .collectMany { port, row -> row.findAll { other, dist -> other[0] == 1 }.values() }
        .min()
