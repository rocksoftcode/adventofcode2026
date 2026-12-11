def insts = new File('input.txt').readLines()
def acc = 2026G

for (def inst in insts) {
    def parts = inst.split(' if ')
    if (inst.contains('if')) {
        def gate = parts[1].replaceAll(/(\d+)/, '$1G').replace('acc', acc.toString())
        if (!evaluate(gate)) continue
    }
    acc = evaluate(parts[0].split(' = ')[1].replace('acc', acc.toString()))
}

println acc