
import os
import requests

year = 2026

def get_input(day):
    path = f'inputs/day{day}.txt'
    if os.path.exists(path):
        with open(path) as file:
            inp = file.read()
    else:
        inp = fetch_input(day)
        with open(path, 'w') as file:
            file.write(inp)

    return inp

def fetch_input(day):
    session = os.environ.get('AOC_SESSION')
    if not session:
        raise ValueError("AOC_SESSION environment variable is not set")

    url = f'https://adventofcode.com/{year}/day/{day}/input'
    res = requests.get(url, cookies={'session': session})
    res.raise_for_status()
    return res.text
