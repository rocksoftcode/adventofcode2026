def numbers = new File('input.txt').readLines().collect { new BigInteger(it) }

def product = numbers.countBy { it }
        .sort { a, b -> a.value <=> b.value }
        .take(3)
        .collect { it.key }
        .inject(new BigInteger("1")) { acc, n -> acc * n }

println product
