def grid = new File('input.txt').readLines()

def U = [-1, 0], D = [1, 0], L = [0, -1], R = [0, 1]
def opposite = { d -> [-d[0], -d[1]] }
def shapes = ['|': [U, D], '-': [L, R], 'F': [D, R], '7': [D, L], 'L': [U, R], 'J': [U, L]]
def cost = ['|': 2, '-': 3, 'F': 5, '7': 7, 'L': 11, 'J': 13]

def options = [:]
grid.eachWithIndex { line, r ->
    line.eachWithIndex { ch, c ->
        options[[r, c]] = ch == '#' ? [] : ch == '.' ? shapes.keySet().toList() : [ch]
    }
}

def mayConnect = { pos, d -> options[[pos[0] + d[0], pos[1] + d[1]]]?.any { shapes[it].contains(opposite(d)) } }
def mustConnect = { pos, d -> options[[pos[0] + d[0], pos[1] + d[1]]]?.with { it && it.every { s -> shapes[s].contains(opposite(d)) } } }

def changed = true
while (changed) {
    changed = false
    options.each { pos, shapeOptions ->
        def valid = shapeOptions.findAll { s ->
            [U, D, L, R].every { d -> shapes[s].contains(d) ? mayConnect(pos, d) : !mustConnect(pos, d) }
        }
        if (valid != shapeOptions) {
            options[pos] = valid; changed = true
        }
    }
}

println options.findAll { pos, o -> o.size() == 1 }
        .collect { pos, o -> cost[o[0]].toBigInteger() * (1 + pos[0] + 1000 * pos[1]) }
        .sum()
