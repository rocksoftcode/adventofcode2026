def input = new File('input.txt').readLines()
println input.findAll { it }.sum { l -> (1..l.size())
        .find { k -> (0..<k).every { i -> (i..<l.size()).step(k)
                .collect { l[it] }
                .findAll { it != '?' }.toSet().size() < 2 } } }
