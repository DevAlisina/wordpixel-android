#!/usr/bin/env python3
"""Benchmark reversible external compression of the signed APK."""
import hashlib
import os
from pathlib import Path
import shutil
import subprocess
import sys
import tempfile
import time

apk = Path(sys.argv[1]).resolve()
out = apk.parent
original = apk.stat().st_size
digest = hashlib.sha256(apk.read_bytes()).hexdigest()
rows = []
def run(args, output=None):
    subprocess.run([str(a) for a in args], check=True, stdout=output, timeout=600)
def check(path):
    if hashlib.sha256(path.read_bytes()).hexdigest() != digest:
        raise ValueError("Restored APK differs from original")
def stream(args, path):
    with path.open("wb") as f:
        run(args, f)
with tempfile.TemporaryDirectory() as tmp:
    work = Path(tmp)
    def benchmark(label, suffix, compress, restore):
        target = out / (apk.stem + suffix)
        restored = work / "restored.apk"
        target.unlink(missing_ok=True)
        restored.unlink(missing_ok=True)
        try:
            start = time.monotonic()
            compress(target)
            encode = time.monotonic() - start
            start = time.monotonic()
            restore(target, restored)
            check(restored)
            decode = time.monotonic() - start
            size = target.stat().st_size
            rows.append((label, str(size), f"{100*(1-size/original):.2f}%", f"{encode:.2f}", f"{decode:.2f}", "Verified"))
        except (OSError, ValueError, subprocess.SubprocessError) as exc:
            target.unlink(missing_ok=True)
            rows.append((label, "-", "-", "-", "-", "Failed: " + str(exc).replace("|", "/").replace("\n", " ")))
            print(f"::warning::{label}: {exc}")
    seven = shutil.which("7z") or shutil.which("7zz") or shutil.which("7za") or "7z"
    benchmark("7z LZMA2 Ultra", "-lzma2.7z",
              lambda t: run([seven, "a", "-t7z", "-mx=9", "-m0=LZMA2:d=32m", "-mf=off", "-mmt=2", t, apk]),
              lambda t,r: stream([seven, "e", "-so", t], r))
    benchmark("7z BCJ + LZMA2", "-bcj-lzma2.7z",
              lambda t: run([seven, "a", "-t7z", "-mx=9", "-m0=BCJ", "-m1=LZMA2:d=32m", "-mmt=2", t, apk]),
              lambda t,r: stream([seven, "e", "-so", t], r))
    benchmark("XZ extreme", ".apk.xz",
              lambda t: stream(["xz", "-9e", "-T1", "-c", apk], t),
              lambda t,r: stream(["xz", "-dc", t], r))
    benchmark("Zstandard 22", ".apk.zst",
              lambda t: run(["zstd", "--ultra", "-22", "-T2", "-f", apk, "-o", t]),
              lambda t,r: run(["zstd", "-d", "-f", t, "-o", r]))
    pcf = work / (apk.name + ".pcf")
    def precompress(t):
        run(["precomp", "-cn", "-o"+str(pcf), apk])
        run([seven, "a", "-t7z", "-mx=9", "-m0=LZMA2:d=32m", "-mf=off", "-mmt=2", t, pcf])
    def prerestore(t,r):
        pcf.unlink(missing_ok=True)
        run([seven, "e", "-y", "-o"+str(work), t])
        run(["precomp", "-r", "-o"+str(r), pcf])
    benchmark("Precomp + LZMA2", "-precomp-lzma2.7z", precompress, prerestore)

report = "\n".join([
    "# APK compression benchmark", "",
    f"Original: {apk.name} ({original:,} bytes)",
    f"SHA-256: `{digest}`", "",
    "| Method | Bytes | Saved | Compress (s) | Extract (s) | Verification |",
    "|---|---:|---:|---:|---:|---|",
    *["| " + " | ".join(row) + " |" for row in rows], "",
    "All published archives restore the identical signed APK. Negative savings mean the archive is larger.",
    "For Precomp, extract the 7z first, then run: `precomp -r -oWordPixel.apk <file>.pcf`.",
    "The other archives can be extracted directly with their respective tools.", ""
])
(out / "compression-report.md").write_text(report, encoding="utf-8")
print(report)
if os.environ.get("GITHUB_STEP_SUMMARY"):
    with open(os.environ["GITHUB_STEP_SUMMARY"], "a", encoding="utf-8") as f:
        f.write(report)
