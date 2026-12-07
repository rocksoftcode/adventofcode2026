def eqs = []   // each: [coefficients by location, constant]
new File('input.txt').eachLine { line ->
    def w = line.split(/[ ,]+/)
    def name = w[0]
    if (w[2] == 'at')           eqs << [[(name): 1], [w[3], w[4]]*.toInteger()]
    else if (w[2] == 'between') eqs << [[(name): 2, (w[3]): -1, (w[5]): -1], [0, 0]]
    else                        eqs << [[(name): 1, (w[5]): -1], [w[2], w[3]]*.toInteger()]
}

def names = eqs.collectMany { it[0].keySet() }.unique()
def col = names.withIndex().collectEntries()
def solve = { axis ->
    def rows = eqs.collect { coeffs, c ->
        def row = new double[names.size() + 1]
        coeffs.each { n, v -> row[col[n]] += v }
        row[-1] = c[axis]
        row
    }
    def used = Collections.newSetFromMap(new IdentityHashMap())
    def pivots = [:]   // location -> its row after elimination
    names.eachWithIndex { n, c ->
        def row = rows.findAll { !(it in used) }.max { Math.abs(it[c]) }
        if (row && Math.abs(row[c]) > 1e-9) {
            def p = row[c]
            row.eachWithIndex { v, i -> row[i] = v / p }
            rows.each { r ->
                def f = r[c]
                if (!r.is(row) && f) r.eachWithIndex { v, i -> r[i] = v - f * row[i] }
            }
            used << row
            pivots[n] = row
        }
    }
    def row = pivots.X
    row && names.every { it == 'X' || Math.abs(row[col[it]]) < 1e-9 } ? Math.round(row[-1]) : null
}

println "${solve(0)},${solve(1)}"
