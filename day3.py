from aoc import get_input
from itertools import combinations

inp = get_input(3)

grid = set()
for y, line in enumerate(inp.splitlines()):
    for x, c in enumerate(line):
        if c == '#':
            grid.add(complex(x, y))

count1 = 0
count2 = 0
for a, b in combinations(grid, 2):
    v = b - a
    c = a + v*1j
    d = b + v*1j
    if c in grid and d in grid:
        if v.real == 0 or v.imag == 0:
            count1 += 1
        count2 += 1
print('☆', count1 // 2)
print('★', count2 // 2)
