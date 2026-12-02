def program = new File('input.txt').text.split('').collect() as List

def seq = 'roygbv'
def inst = program.findAll { seq.contains(it) }

def dist = { from, to ->
    def diff = (seq.indexOf(to) - seq.indexOf(from)) % seq.size()
    diff <= 0 ? diff + seq.size() : diff
}

def total = (['r'] + inst)
        .collate(2, 1, false)
        .sum(0) { def pair -> dist(pair[0], pair[1]) }

println total
