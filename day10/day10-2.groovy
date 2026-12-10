def regions = new File(args ? args[0] : 'input.txt').text.split(/\n\s*\n/).collect { it.readLines() }

def moves = [[-1, 0], [1, 0], [0, -1], [0, 1]]

def fewest = { grid ->
    def open = [:]
    grid.eachWithIndex { line, r -> line.eachWithIndex { ch, c -> if (ch != '#') open[[r, c]] = open.size() } }
    def n = open.size()
    def tilesOf = { ch -> open.findAll { pos, id -> grid[pos[0]][pos[1]] == ch }.values() as List }
    def starts = tilesOf('@'), goals = tilesOf('S')

    def step = moves.collect { dr, dc ->
        open.collect { pos, id -> open.getOrDefault([pos[0] + dr, pos[1] + dc], id) } as int[]
    }
    def before = step.collect { to ->
        def from = (0..<n).collect { [] }
        to.eachWithIndex { target, tile -> from[target] << tile }
        from
    }

    def pairSteps = [:]
    [starts.indices, starts.indices].combinations().findAll { i, j -> i < j }.each { i, j ->
        def left = new int[n * n]
        Arrays.fill(left, Integer.MAX_VALUE)
        def queue = [goals[i] * n + goals[j]] as LinkedList
        left[queue.first] = 0
        while (queue) {
            def state = queue.poll()
            def (a, b) = [state.intdiv(n), state % n]
            (0..3).each { d ->
                before[d][a].each { x ->
                    before[d][b].each { y ->
                        if (left[x * n + y] == Integer.MAX_VALUE) {
                            left[x * n + y] = left[state] + 1; queue << x * n + y
                        }
                    }
                }
            }
        }
        pairSteps[[i, j]] = left
    }
    def estimate = { List robots -> pairSteps.collect { pair, left -> left[robots[pair[0]] * n + robots[pair[1]]] }.max() }

    def frontier = new PriorityQueue({ a, b -> a[0] <=> b[0] ?: b[1] <=> a[1] } as Comparator)
    def done = [] as Set
    frontier << [estimate(starts), 0, starts]
    while (true) {
        def (total, steps, robots) = frontier.poll()
        if (robots == goals) return steps
        if (!done.add(robots)) continue
        (0..3).each { d ->
            def next = robots.collect { step[d][it] }
            if (!(next in done)) frontier << [steps + 1 + estimate(next), steps + 1, next]
        }
    }
}

def answers = regions.collect(fewest)
println answers
println answers.inject(1G) { product, n -> product * n }
