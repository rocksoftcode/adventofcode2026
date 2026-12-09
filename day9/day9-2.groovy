def grid = new File('input.txt').readLines()
def (rows, cols) = [grid.size(), grid[0].size()]

def (UP, DOWN, LEFT, RIGHT) = [1, 2, 4, 8]
def directions = [UP, DOWN, LEFT, RIGHT]
def opposite = [DOWN, UP, RIGHT, LEFT]
def forward = [1, 3]
def names = '|-F7LJ'
def shapeDirs = [UP | DOWN, LEFT | RIGHT, DOWN | RIGHT, DOWN | LEFT, UP | RIGHT, UP | LEFT]
def cost = [2, 3, 5, 7, 11, 13]

def shapesIn = { mask -> (0..<6).findAll { mask >> it & 1 } }
def possible = (0..63).collect { mask -> shapesIn(mask).inject(0) { dirs, s -> dirs | shapeDirs[s] } }
def forced = (0..63).collect { mask -> mask ? shapesIn(mask).inject(15) { dirs, s -> dirs & shapeDirs[s] } : 0 }

def neighbors = (0..<rows * cols).collect { i ->
    def (r, c) = [i.intdiv(cols), i % cols]
    [r > 0 ? i - cols : -1, r < rows - 1 ? i + cols : -1, c > 0 ? i - 1 : -1, c < cols - 1 ? i + 1 : -1]
}

def start = grid.join().collect { ch -> ch == '#' ? 0 : ch == '.' ? 63 : 1 << names.indexOf(ch) }
def traceCount = start.count { it != 0 }

def fits = { tiles, i, s ->
    (0..<4).every { k ->
        def n = neighbors[i][k]
        def connects = shapeDirs[s] & directions[k]
        connects ? (n >= 0 && possible[tiles[n]] & opposite[k])
                : (n < 0 || !(forced[tiles[n]] & opposite[k]))
    }
}

def root = { parent, i -> while (parent[i] != i) i = parent[i] = parent[parent[i]]; i }

def propagate = { tiles ->
    def changed = true
    while (changed) {
        changed = false

        for (i in 0..<tiles.size()) {
            def narrowed = (0..<6).findAll { tiles[i] >> it & 1 && fits(tiles, i, it) }.sum { 1 << it } ?: 0
            if (tiles[i] && !narrowed) return false
            if (narrowed != tiles[i]) {
                tiles[i] = narrowed; changed = true
            }
        }

        def parent = (0..<tiles.size()).toList()
        def size = [1] * tiles.size()
        for (i in 0..<tiles.size()) for (k in forward) {
            def n = neighbors[i][k]
            if (n >= 0 && forced[tiles[i]] & directions[k]) {
                def (a, b) = [root(parent, i), root(parent, n)]
                if (a != b) {
                    parent[a] = b; size[b] += size[a]
                } else if (size[a] < traceCount) return false
            }
        }

        for (i in 0..<tiles.size()) for (k in forward) {
            def n = neighbors[i][k]
            if (n >= 0 && tiles[i] && tiles[n] && !(forced[tiles[i]] & directions[k])
                    && root(parent, i) == root(parent, n) && size[root(parent, i)] < traceCount) {
                tiles[i] = shapesIn(tiles[i]).findAll { !(shapeDirs[it] & directions[k]) }.sum { 1 << it } ?: 0
                tiles[n] = shapesIn(tiles[n]).findAll { !(shapeDirs[it] & opposite[k]) }.sum { 1 << it } ?: 0
                if (!tiles[i] || !tiles[n]) return false
                changed = true
            }
        }
    }
    true
}

def solve
solve = { tiles ->
    if (!propagate(tiles)) return null
    def undecided = (0..<tiles.size()).findAll { Integer.bitCount(tiles[it]) > 1 }
    if (!undecided) return tiles
    def guess = undecided.min { Integer.bitCount(tiles[it]) }
    for (s in shapesIn(tiles[guess])) {
        def attempt = solve(tiles.collect().with { it[guess] = 1 << s; it })
        if (attempt) return attempt
    }
}

def board = solve(start)

println board.indexed().collect { i, mask ->
    mask ? cost[shapesIn(mask)[0]].toBigInteger() * (1 + i.intdiv(cols) + 1000 * (i % cols)) : 0G
}.sum()