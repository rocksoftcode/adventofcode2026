def lines = new File('input.txt').readLines()
def (seed, start, len) = lines.collect { it.split(': ')[1].trim() }
start = start as int; len = len as int

def s = new StringBuilder(seed)
for (int n = 1; s.length() < start - 1 + len; n++) {
    s << s.substring(n - 1, 2 * n - 1).reverse()   // N letters from the Nth letter, reversed
}
println s.substring(start - 1, start - 1 + len)
