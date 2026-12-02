
from collections import Counter
from math import prod
from aoc import get_input

inp = get_input(1)
ids = [int(line) for line in inp.splitlines()]
counts = Counter(ids)
ranked = sorted(counts.keys(), key=counts.get)

print('☆', prod(ranked[-3:]))
print('★', prod(ranked[:3]))
