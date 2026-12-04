from aoc import get_input

def solve(code):
    for n in range(1, len(code)):
        if program := solve1(code, n):
            return program
    return code

def solve1(code, n):
    program = []
    for i in range(n):
        c = solve_pos(code, i, n)
        if c is None:
            return None
        program.append(c)
    return ''.join(program)

def solve_pos(code, i, n):
    cs = set()
    while i < len(code):
        if code[i] != '?':
            cs.add(code[i])
        i += n
    if len(cs) > 1:
        return None # overconstrained
    if len(cs) == 0:
        return '?' # underconstrained, all ? so any char will do
    return next(iter(cs))

inp = get_input(4)
print('☆', sum(len(solve(code)) for code in inp.splitlines()))
print('★', len(solve(''.join(inp.splitlines()))))

