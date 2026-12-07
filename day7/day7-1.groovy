def rules = [:]
def pos
pos = { name -> rules[name]() }.memoize()

new File('input.txt').eachLine { line ->
    def w = line.split(/[ ,]+/)
    def name = w[0]
    if (w[2] == 'at') {
        def (x, y) = [w[3], w[4]]*.toInteger()
        rules[name] = { [x, y] }
    } else if (w[2] == 'between') {
        def (a, b) = [w[3], w[5]]
        rules[name] = { def (x1, y1) = pos(a); def (x2, y2) = pos(b); [(x1 + x2) / 2, (y1 + y2) / 2] }
    } else {
        def (dx, dy) = [w[2], w[3]]*.toInteger()
        def from = w[5]
        rules[name] = { def (x, y) = pos(from); [x + dx, y + dy] }
    }
}

println pos('SHOVEL').join(',')
