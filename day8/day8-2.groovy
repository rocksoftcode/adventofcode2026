def (seed, start, len) = new File('input.txt').readLines().collect { it.split(': ')[1].trim() }
long first = (start as long) + 100000000000000L - 1  
int m = seed.length()

def charAt = { long i ->
    while (i >= m) {
        long n = (Math.sqrt(2.0d * (i - m)) as long) + 1
        while (m + n * (n + 1) / 2 <= i) n++
        while (n > 1 && m + n * (n - 1) / 2 > i) n--
        i = 2 * n - 2 - (i - m - n * (n - 1) / 2)
    }
    seed[(int) i]
}

println((0..<(len as int)).collect { charAt(first + it) }.join())
