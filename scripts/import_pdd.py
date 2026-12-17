#!/usr/bin/env python3
"""Импорт вопросов ПДД из klon etspring/pdd_russia в локальную БД pdd_bot.

Маппинг 1:1 повторяет PddImportService из pddTelegBot:
- snake_case JSON -> pdd_question + pdd_answer_option
- ticket_number: только цифры из строки ("Билет 2" -> 2)
- category: "A_B"->"A,B", "C_D"->"C,D"
- image: байты файла, media type по расширению; "no_image.jpg" или отсутствие -> NULL
- option_index начинается с 1
"""
import json
import os
import re
import sys
from pathlib import Path

SOURCE = Path(os.environ.get("PDD_SOURCE", ".pdd-source"))
OUT = Path(".pdd-import.sql")


def esc(s):
    if s is None:
        return "NULL"
    return "'" + str(s).replace("'", "''") + "'"


def parse_ticket_number(raw):
    if not raw or not raw.strip():
        return None
    digits = re.sub(r"\D", "", raw)
    return int(digits) if digits else None


def normalize_category(raw):
    if not raw:
        return "A,B"
    n = raw.replace(" ", "").upper()
    if n == "A,B" or n == "A_B":
        return "A,B"
    if n == "C,D" or n == "C_D":
        return "C,D"
    return raw


def media_type(name):
    ext = name.rsplit(".", 1)[-1].lower() if "." in name else ""
    return {
        "jpg": "image/jpeg",
        "jpeg": "image/jpeg",
        "png": "image/png",
        "gif": "image/gif",
    }.get(ext, "application/octet-stream")


def load_image(raw):
    """Возвращает (hex или None, media_type или None)."""
    if not raw:
        return None, None
    raw = raw.strip()
    if not raw or raw.endswith("no_image.jpg"):
        return None, None
    rel = raw[2:] if raw.startswith("./") else raw
    path = SOURCE / rel
    if not path.is_file():
        return None, None
    data = path.read_bytes()
    return data.hex(), media_type(path.name)


def main():
    ticket_files = sorted(SOURCE.glob("questions/**/tickets/*.json"))
    if not ticket_files:
        print(f"No ticket JSON files in {SOURCE}", file=sys.stderr)
        sys.exit(1)

    total = 0
    with OUT.open("w", encoding="utf-8") as out:
        out.write("BEGIN;\n")
        out.write("TRUNCATE pdd_answer_option, pdd_question RESTART IDENTITY;\n")
        for f in ticket_files:
            questions = json.loads(f.read_text(encoding="utf-8"))
            for q in questions:
                img_hex, img_mt = load_image(q.get("image"))
                values = [
                    esc(q.get("id")),
                    esc(q.get("title")),
                    str(parse_ticket_number(q.get("ticket_number"))) if parse_ticket_number(q.get("ticket_number")) is not None else "NULL",
                    esc(normalize_category(q.get("ticket_category"))),
                    esc(q.get("question")),
                    esc(q.get("correct_answer")),
                    esc(q.get("answer_tip")),
                    esc(",".join(q.get("topic") or [])),
                    ("\\x" + img_hex) if img_hex else "NULL",
                    esc(img_mt) if img_mt else "NULL",
                ]
                out.write(
                    "INSERT INTO pdd_question (external_id, title, ticket_number, ticket_category, "
                    "question_text, correct_answer, answer_tip, topics, image_data, image_media_type) "
                    "VALUES (" + ", ".join(values) + ");\n"
                )
                options = q.get("answers") or []
                rows = []
                for i, a in enumerate(options, start=1):
                    rows.append(
                        "(currval('pdd_question_id_seq'), %d, %s, %s)"
                        % (i, esc(a.get("answer_text")), "true" if a.get("is_correct") else "false")
                    )
                out.write(
                    "INSERT INTO pdd_answer_option (question_id, option_index, answer_text, is_correct) "
                    "VALUES " + ", ".join(rows) + ";\n"
                )
                total += 1
        out.write("COMMIT;\n")
    print(f"Generated {OUT} with {total} questions")


if __name__ == "__main__":
    main()
