from collections import Counter
from aoc import get_input

waypoints = 'roygbv'
N = len(waypoints)
positions = { c: i for i, c in enumerate(waypoints) }

def distance(a, b):
    return N - (a - b) % N

inp = get_input(2)
program = [positions[c] for c in inp.strip()]

pos = positions['r']
total_distance = 0
for new_pos in program:
    total_distance += distance(pos, new_pos)
    pos = new_pos
print('☆', total_distance)

opts = Counter(program)
total_distance = 0
pos = positions['r']
for c in (waypoints[pos::-1] + waypoints[:pos:-1]): # reversed waypoints starting at pos
    new_pos = positions[c]
    if opts[new_pos] > 0:
        total_distance += distance(pos, new_pos) + distance(new_pos, new_pos) * (opts[new_pos] - 1)
        pos = new_pos
print('★', total_distance)

