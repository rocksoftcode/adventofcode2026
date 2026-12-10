def regions = new File(args ? args[0] : 'input.txt').text.split(/\n\s*\n/).collect { it.readLines() }

def distancesFrom = { grid, start ->
    def dist = [(start): 0]
    def queue = [start] as LinkedList
    while (queue) {
        def (r, c) = queue.poll()
        [[-1, 0], [1, 0], [0, -1], [0, 1]].each { dr, dc ->
            def next = [r + dr, c + dc]
            if (grid[next[0]][next[1]] != '#' && !dist.containsKey(next)) {
                dist[next] = dist[[r, c]] + 1
                queue << next
            }
        }
    }
    dist
}

def fewest = { grid ->
    def tiles = { ch -> grid.indexed().collectMany { r, line -> line.toList().indexed().findAll { c, x -> x == ch }.collect { c, x -> [r, c] } } }
    def shelters = tiles('S')
    def costs = tiles('@').collect { robot ->
        def dist = distancesFrom(grid, robot)
        shelters.collect { dist[it] ?: Integer.MAX_VALUE }
    }
    def best = [0: 0L]
    costs.each { row ->
        def next = [:]
        best.each { used, total ->
            row.eachWithIndex { cost, s ->
                if (cost != Integer.MAX_VALUE && !(used & (1 << s))) {
                    def key = used | (1 << s)
                    next[key] = Math.min(next[key] ?: Long.MAX_VALUE, total + cost)
                }
            }
        }
        best = next
    }
    best.values().min()
}

def answers = regions.collect(fewest)
println answers.inject(1G) { product, n -> product * n }
