#!/usr/bin/env python3
"""Turns the acceptance test output into one HTML page (screenshots included) and a job summary.

Usage: acceptance-report.py <acceptance/build/outputs> <report.html>
"""
import base64
import html
import os
import pathlib
import sys
import xml.etree.ElementTree as ET

outputs, report = pathlib.Path(sys.argv[1]), pathlib.Path(sys.argv[2])
shots = sorted(outputs.rglob("*.png"))
rows, sections, problems = [], [], []
for xml in sorted(outputs.rglob("TEST-*.xml")):
    for case in ET.parse(xml).getroot().iter("testcase"):
        name = case.get("name")
        problem = case.find("failure")
        if problem is None:
            problem = case.find("error")
        skipped = case.find("skipped") is not None
        result = "❌ Failed" if problem is not None else "⚪ Skipped" if skipped else "✅ Passed"
        rows.append(f"| {name} | {result} | {float(case.get('time', 0)):.0f} s |")
        if problem is not None:
            problems.append(f"{name}: {(problem.text or '')[:600]}\n")
        detail = "" if problem is None else f"<pre>{html.escape((problem.text or '')[:2000])}</pre>"
        images = "".join(
            f'<figure><img src="data:image/png;base64,{base64.b64encode(p.read_bytes()).decode()}">'
            f"<figcaption>{html.escape(p.stem.removeprefix(name + '-'))}</figcaption></figure>"
            for p in shots if p.name.startswith(name + "-")
        )
        sections.append(f"<h2>{result} {html.escape(name)}</h2>{detail}<div>{images}</div>")

if not rows:
    rows.append("| (no test ran) | ❌ Failed | |")
report.write_text(
    '<!doctype html><meta charset="utf-8"><meta name="viewport" content="width=device-width">'
    "<title>Acceptance tests</title><style>body{font-family:sans-serif;margin:16px}"
    "div{display:flex;flex-wrap:wrap;gap:12px}figure{margin:0;width:min(44vw,260px)}"
    "img{width:100%;border:1px solid #999}h2{font-size:18px}pre{white-space:pre-wrap}</style>"
    "<h1>Acceptance tests</h1>" + "".join(sections),
    encoding="utf-8",
)
summary = "## Acceptance tests\n\n| Test | Result | Time |\n| --- | --- | --- |\n" + "\n".join(rows) + "\n"
print(summary)
print("\n".join(problems))
if path := os.environ.get("GITHUB_STEP_SUMMARY"):
    with open(path, "a", encoding="utf-8") as f:
        f.write(summary)
