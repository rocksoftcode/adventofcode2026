def l = new File('input.txt').text.replaceAll(/\s/, '')
println((1..l.size())
        .find { k -> (0..<k).every { i -> (i..<l.size()).step(k)
                .collect { l[it] }
                .findAll { it != '?' }.toSet().size() < 2 } })
