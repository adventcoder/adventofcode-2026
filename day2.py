from collections import Counter
from aoc import get_input

waypoints = 'roygbv'
positions = { c: i for i, c in enumerate(waypoints) }

def distance_between(a, b):
    diff = positions[b] - positions[a]
    if diff <= 0:
        diff += len(positions)
    return diff

program = get_input(2).strip()

pos = 'r'
total_distance = 0
for c in program:
    total_distance += distance_between(pos, c)
    pos = c
print(total_distance)


opts = Counter(program)
total_distance = 0
pos = 'r'
for c in 'rvbgyo':
    if opts[c] > 0:
        total_distance += distance_between(pos, c) + distance_between(c, c) * (opts[c] - 1)
        pos = c
print(total_distance)
