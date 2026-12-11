
#!/usr/bin/env python3

import argparse
import html
import os
import re
import sys
import time
from datetime import datetime, timezone, timedelta

from pathlib import Path

import requests

BASE_URL = "https://adventofcode.com"
MAIN_RESOURCES = Path("src/main/resources")
TEST_RESOURCES = Path("src/test/resources")
AOC_TIMEZONE = timezone(timedelta(hours=-5))

# Matches:
# <p>Your puzzle answer was <code>12345</code>.</p>
ANSWER_PATTERN = re.compile(
    r"Your puzzle answer was\s*<code>(.*?)</code>",
    re.DOTALL
)


def available_days(year):
    today = datetime.now(AOC_TIMEZONE).date()

    if year < today.year:
        return 25

    if year > today.year or today.month != 12:
        return 0

    return min(today.day, 25)


def read_answers(path):
    answers = {}

    if not path.exists():
        return answers

    for line in path.read_text(encoding="utf-8").splitlines():
        line = line.strip()

        if not line or line.startswith("#"):
            continue

        key, separator, value = line.partition("=")

        if separator:
            answers[key.strip()] = value.strip()

    return answers


def write_answers(path, answers):
    path.parent.mkdir(parents=True, exist_ok=True)

    with path.open("w", encoding="utf-8") as f:
        for part in (1, 2):
            key = f"part{part}"

            if key in answers:
                f.write(f"{key}={answers[key]}\n")


def fetch(session, url):
    # Be polite to the AoC servers.
    time.sleep(1)

    response = session.get(url, timeout=30)
    response.raise_for_status()

    if "/auth/login" in response.url:
        raise RuntimeError("AoC session is invalid or expired")

    return response


def fetch_day(session, year, day):
    print(f"Day {day}")

    input_path = (
        MAIN_RESOURCES / f"aoc{year}" / f"Day{day}.txt"
    )

    answers_path = (
        TEST_RESOURCES / f"aoc{year}" /
        f"Day{day}.properties"
    )

    # Fetch input if it doesn't exist.
    if not input_path.exists():
        print("  Fetching input...")

        response = fetch(
            session,
            f"{BASE_URL}/{year}/day/{day}/input"
        )

        if "text/html" in response.headers.get("Content-Type", ""):
            raise RuntimeError("Expected puzzle input, got HTML")

        input_path.parent.mkdir(parents=True, exist_ok=True)
        input_path.write_bytes(response.content)

    else:
        print("  Input already cached")

    # Fetch answers unless both are already cached.
    answers = read_answers(answers_path)

    if "part1" in answers and "part2" in answers:
        print("  Both answers already cached")
        return

    print("  Fetching answers...")

    response = fetch(
        session,
        f"{BASE_URL}/{year}/day/{day}"
    )

    found = [
        html.unescape(answer).strip()
        for answer in ANSWER_PATTERN.findall(response.text)
    ]

    for index, answer in enumerate(found[:2], start=1):
        key = f"part{index}"

        if answer:
            answers[key] = answer

    write_answers(answers_path, answers)

    for part in (1, 2):
        key = f"part{part}"
        status = answers.get(key, "not solved")
        print(f"  Part {part}: {status}")


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--year", type=int, default=2026)
    args = parser.parse_args()

    session_cookie = os.environ.get("AOC_SESSION")

    if not session_cookie:
        sys.exit("Please set the AOC_SESSION environment variable")

    last_day = available_days(args.year)

    if last_day == 0:
        print("No Advent of Code puzzles are currently available.")
        return

    session = requests.Session()
    session.cookies.set("session", session_cookie)
    session.headers.update({
        "User-Agent": "Personal Advent of Code input fetcher"
    })

    print(f"Fetching Advent of Code {args.year}, days 1-{last_day}")

    for day in range(1, last_day + 1):
        fetch_day(session, args.year, day)

    print("Done!")


if __name__ == "__main__":
    main()
