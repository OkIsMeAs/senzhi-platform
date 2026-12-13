"""Generate synthetic M4 demo media and register it through a running SenZhi app."""

import argparse
import getpass
import io
import json
import math
import os
import struct
import sys
import uuid
import wave
import zlib
from http.cookiejar import CookieJar
from urllib.error import HTTPError, URLError
from urllib.parse import urlencode
from urllib.request import HTTPCookieProcessor, Request, build_opener


# Published animal species from M2__kn_demo.sql, selected by stable code.
SPECIES_CODES = (
    "SP-0001", "SP-0002", "SP-0005", "SP-0006", "SP-0007",
    "SP-0008", "SP-0009", "SP-0010", "SP-0011", "SP-0012",
)
SAMPLES_PER_TYPE = 30
PENDING_PER_TYPE = 5


class Platform:
    def __init__(self, base_url, username, password):
        self.base_url = base_url.rstrip("/")
        self.opener = build_opener(HTTPCookieProcessor(CookieJar()))
        self.call("/sys/auth/login", {"username": username, "password": password})

    def call(self, path, fields=None, media=None):
        headers = {"X-Requested-With": "XMLHttpRequest"}
        data = None if fields is None else urlencode(fields).encode("utf-8")
        if media:
            name, mime, contents = media
            boundary = uuid.uuid4().hex
            headers["Content-Type"] = "multipart/form-data; boundary=" + boundary
            data = (
                f'--{boundary}\r\nContent-Disposition: form-data; name="file"; filename="{name}"\r\n'
                f"Content-Type: {mime}\r\n\r\n"
            ).encode("ascii") + contents + f"\r\n--{boundary}--\r\n".encode("ascii")
        try:
            with self.opener.open(Request(self.base_url + path, data, headers), timeout=20) as response:
                raw = response.read()
        except HTTPError as error:
            with error:
                raw = error.read()
        try:
            payload = json.loads(raw)
        except ValueError as error:
            raise RuntimeError(f"{path} 没有返回 JSON，请检查项目地址和登录状态") from error
        if payload["code"] != 0:
            raise RuntimeError(f'{path} 返回 {payload["code"]}：{payload.get("msg", "")}')
        return payload.get("data")


def make_png(index):
    width, height = 160, 112
    rows = bytearray()
    for y in range(height):
        rows.append(0)  # PNG filter type for this row
        for x in range(width):
            checker = ((x // 16 + y // 16) % 2) * 35
            rows.extend(((x + index * 9) % 256, 90 + checker, (2 * y + index * 7) % 256))

    def chunk(kind, data):
        contents = kind + data
        return struct.pack(">I", len(data)) + contents + struct.pack(">I", zlib.crc32(contents))

    header = struct.pack(">IIBBBBB", width, height, 8, 2, 0, 0, 0)
    return (b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", header)
            + chunk(b"IDAT", zlib.compress(rows)) + chunk(b"IEND", b""))


def make_wav(index):
    rate = 8000
    frames = rate * 2
    frequency = 330 + index * 17
    samples = bytearray()
    for i in range(frames):
        fade = min(1, i / 400, (frames - i - 1) / 400)
        tone = math.sin(2 * math.pi * frequency * i / rate)
        samples.extend(struct.pack("<h", round(7500 * fade * tone)))
    result = io.BytesIO()
    with wave.open(result, "wb") as audio:
        audio.setparams((1, 2, rate, frames, "NONE", "not compressed"))
        audio.writeframes(samples)
    return result.getvalue()


def seed(platform, auditor=None):
    species = platform.call("/kn/species/page?pageSize=100&auditStatus=PUBLISHED")["list"]
    by_code = {row["speciesNo"]: row["id"] for row in species if row["auditStatus"] == "PUBLISHED"}
    missing = [code for code in SPECIES_CODES if code not in by_code]
    if missing:
        raise RuntimeError("请先导入 M2 演示物种，缺少已发布物种 " + ", ".join(missing))

    samples = {}
    media_types = (
        ("png", "image/png", "/file/upload", make_png),
        ("wav", "audio/wav", "/sm/audio/upload", make_wav),
    )
    for ext, mime, upload, generate in media_types:
        for index in range(SAMPLES_PER_TYPE):
            filename = f"M4-TEST-{index + 1:02}.{ext}"
            file_id = platform.call(upload, media=(filename, mime, generate(index)))["id"]
            fields = {"fileId": file_id}
            if index < SAMPLES_PER_TYPE - PENDING_PER_TYPE:
                fields["speciesId"] = by_code[SPECIES_CODES[index % len(SPECIES_CODES)]]
            sample = platform.call("/sm/sample/save", fields)
            if auditor and sample["auditStatus"] == "PENDING" and sample["speciesId"] is not None:
                auditor.call("/sm/sample/audit", {"id": sample["id"], "status": "APPROVED"})
            samples[sample["id"]] = sample
        print(f"已登记 {SAMPLES_PER_TYPE} 条 {ext.upper()} 样本", flush=True)

    count_images = sum(row["mediaType"] == "IMAGE" for row in samples.values())
    count_audio = sum(row["mediaType"] == "AUDIO" for row in samples.values())
    known = {row["speciesId"] for row in samples.values() if row["speciesId"] is not None}
    pending = sum(row["speciesId"] is None for row in samples.values())
    if count_images != SAMPLES_PER_TYPE or count_audio != SAMPLES_PER_TYPE or len(known) < 10 or not pending:
        raise RuntimeError("样本验收数量未达标，请检查已有演示样本的关联状态")
    print(f"验收数据共 {len(samples)} 条，关联 {len(known)} 个物种，待鉴定 {pending} 条")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--url", default="http://127.0.0.1:2008/senzhi")
    parser.add_argument("--user", default="user", help="负责登记样本的账号")
    parser.add_argument("--auditor", help="可选管理员账号，用于通过已有物种的待审样本")
    args = parser.parse_args()
    try:
        password = os.environ.get("SENZHI_M4_USER_PASSWORD") or getpass.getpass(f"{args.user} 密码: ")
        platform = Platform(args.url, args.user, password)
        auditor = None
        if args.auditor:
            password = os.environ.get("SENZHI_M4_AUDITOR_PASSWORD") or getpass.getpass(f"{args.auditor} 密码: ")
            auditor = Platform(args.url, args.auditor, password)
        seed(platform, auditor)
    except (RuntimeError, URLError, TimeoutError) as error:
        sys.exit(str(error))


if __name__ == "__main__":
    main()
