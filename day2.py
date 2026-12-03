from aoc import get_input

def distance(a, b):
    return 6 - (a - b) % 6

def total_distance(program):
    pos = 0
    acc = 0
    for new_pos in program:
        acc += distance(pos, new_pos)
        pos = new_pos
    return acc

def rearrange(program):
    return sorted(program, key=lambda i: distance(0, i), reverse=True)

inp = get_input(2)
program = ['roygbv'.index(c) for c in inp.strip()]
print('☆', total_distance(program))
print('★', total_distance(rearrange(program)))
