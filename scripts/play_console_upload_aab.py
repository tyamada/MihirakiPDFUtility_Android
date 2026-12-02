#!/usr/bin/env python3
"""Upload signed AABs (internal/production tracks) and localized screenshots
to Google Play Console via the official Google Play Developer API (v3).

Requires:
  - .venv-play-console (google-api-python-client, google-auth)
  - PLAY_CONSOLE_SERVICE_ACCOUNT_JSON pointing to a service account JSON key
    stored outside the Git repository.

Secrets are never printed or written to disk by this script.
"""
from __future__ import annotations

import argparse
import json
import os
from pathlib import Path
import struct
import sys

from google.oauth2 import service_account
from googleapiclient.discovery import build
from googleapiclient.errors import HttpError
from googleapiclient.http import MediaFileUpload

DEFAULT_PACKAGE = "com.takumayamada22.pdfutility"
SCOPES = ["https://www.googleapis.com/auth/androidpublisher"]
VALID_TRACKS = ("internal", "alpha", "beta", "production")
VALID_IMAGE_TYPES = ("phoneScreenshots", "sevenInchScreenshots", "tenInchScreenshots")


def build_service():
    key_path = os.environ.get("PLAY_CONSOLE_SERVICE_ACCOUNT_JSON", "").strip()
    if not key_path:
        raise SystemExit(
            "ERROR: Environment variable PLAY_CONSOLE_SERVICE_ACCOUNT_JSON is not set."
        )
    p = Path(key_path).expanduser()
    if not p.is_file():
        raise SystemExit(
            f"ERROR: Service account JSON file not found at PLAY_CONSOLE_SERVICE_ACCOUNT_JSON ({p})."
        )
    creds = service_account.Credentials.from_service_account_file(str(p), scopes=SCOPES)
    return build("androidpublisher", "v3", credentials=creds, cache_discovery=False), creds.service_account_email


def validate_png(path: Path) -> tuple[int, int, int]:
    with path.open("rb") as f:
        header = f.read(26)
    if len(header) != 26 or header[:8] != b"\x89PNG\r\n\x1a\n" or header[12:16] != b"IHDR":
        raise ValueError(f"Not a valid PNG: {path}")
    width, height = struct.unpack(">II", header[16:24])
    bit_depth, color_type = header[24:26]
    if min(width, height) < 320 or max(width, height) > 3840 or max(width, height) > 2 * min(width, height):
        raise ValueError(f"Invalid Play screenshot dimensions: {path} ({width}x{height})")
    return width, height, color_type


def cmd_check(args: argparse.Namespace) -> int:
    service, email = build_service()
    edits = service.edits()
    edit_id = None
    try:
        edit = edits.insert(packageName=args.package, body={}).execute()
        edit_id = edit["id"]
        tracks = edits.tracks().list(packageName=args.package, editId=edit_id).execute()
        listings = edits.listings().list(packageName=args.package, editId=edit_id).execute()

        print(f"API_OK: true")
        print(f"SERVICE_ACCOUNT: {email}")
        print(f"PACKAGE: {args.package}")
        print("=== TRACKS ===")
        for tr in tracks.get("tracks", []):
            rels = [
                {
                    "name": r.get("name"),
                    "status": r.get("status"),
                    "versionCodes": r.get("versionCodes"),
                }
                for r in tr.get("releases", [])
            ]
            print(f"  {tr.get('track')}: {json.dumps(rels, ensure_ascii=False)}")
        langs = sorted(x.get("language", "") for x in listings.get("listings", []))
        print(f"=== LISTING LANGUAGES ({len(langs)}) ===")
        print(" ", ", ".join(langs))
        return 0
    except HttpError as err:
        print(f"API_ERROR: HTTP {err.resp.status} — {err._get_reason()}", file=sys.stderr)
        try:
            detail = json.loads(err.content.decode("utf-8"))
            print(json.dumps(detail, indent=2, ensure_ascii=False), file=sys.stderr)
        except Exception:
            pass
        return 1
    finally:
        if edit_id:
            try:
                edits.delete(packageName=args.package, editId=edit_id).execute()
            except Exception:
                pass


def cmd_upload_aab(args: argparse.Namespace) -> int:
    aab_path = Path(args.aab).expanduser().resolve()
    if not aab_path.is_file() or aab_path.suffix != ".aab":
        raise SystemExit(f"ERROR: Valid .aab file not found: {aab_path}")

    release_notes = []
    if args.release_notes_json:
        notes_data = json.loads(Path(args.release_notes_json).read_text(encoding="utf-8"))
        for lang, text in notes_data.items():
            release_notes.append({"language": lang, "text": text})

    if args.dry_run:
        print(
            json.dumps(
                {
                    "dryRun": True,
                    "package": args.package,
                    "aab": str(aab_path),
                    "sizeBytes": aab_path.stat().st_size,
                    "track": args.track,
                    "status": args.status,
                    "changesNotSentForReview": args.changes_not_sent_for_review,
                    "releaseNotes": release_notes,
                },
                indent=2,
                ensure_ascii=False,
            )
        )
        return 0

    if args.confirm_package != args.package:
        raise SystemExit(
            f"ERROR: Pass --confirm-package {args.package} to confirm the Play Console upload."
        )

    service, email = build_service()
    edits = service.edits()
    edit_id = None
    try:
        edit = edits.insert(packageName=args.package, body={}).execute()
        edit_id = edit["id"]

        media = MediaFileUpload(str(aab_path), mimetype="application/octet-stream", resumable=True)
        bundle = edits.bundles().upload(
            packageName=args.package,
            editId=edit_id,
            media_body=media,
        ).execute()
        version_code = bundle["versionCode"]
        print(f"UPLOADED_BUNDLE: versionCode={version_code}, sha256={bundle.get('sha256')}")

        release_body: dict = {
            "versionCodes": [str(version_code)],
            "status": args.status,
        }
        if args.release_name:
            release_body["name"] = args.release_name
        if release_notes:
            release_body["releaseNotes"] = release_notes

        track_res = edits.tracks().update(
            packageName=args.package,
            editId=edit_id,
            track=args.track,
            body={"track": args.track, "releases": [release_body]},
        ).execute()
        print(f"UPDATED_TRACK: {json.dumps(track_res, ensure_ascii=False)}")

        commit_res = edits.commit(
            packageName=args.package,
            editId=edit_id,
            changesNotSentForReview=args.changes_not_sent_for_review,
        ).execute()
        edit_id = None  # committed
        print(f"COMMITTED_EDIT: {json.dumps(commit_res, ensure_ascii=False)}")
        print(f"SERVICE_ACCOUNT: {email}")
        return 0
    except HttpError as err:
        print(f"API_ERROR: HTTP {err.resp.status} — {err._get_reason()}", file=sys.stderr)
        try:
            detail = json.loads(err.content.decode("utf-8"))
            print(json.dumps(detail, indent=2, ensure_ascii=False), file=sys.stderr)
        except Exception:
            pass
        return 1
    finally:
        if edit_id:
            try:
                edits.delete(packageName=args.package, editId=edit_id).execute()
            except Exception:
                pass


def cmd_upload_screenshots(args: argparse.Namespace) -> int:
    img_paths = [Path(p).expanduser().resolve() for p in args.images]
    if not (1 <= len(img_paths) <= 8):
        raise SystemExit("ERROR: Provide between 1 and 8 PNG images.")

    checked = []
    for p in img_paths:
        if not p.is_file():
            raise SystemExit(f"ERROR: Image not found: {p}")
        w, h, color_type = validate_png(p)
        checked.append({"path": str(p), "width": w, "height": h, "colorType": color_type})

    if args.dry_run:
        print(
            json.dumps(
                {
                    "dryRun": True,
                    "package": args.package,
                    "language": args.language,
                    "imageType": args.image_type,
                    "replace": args.replace,
                    "changesNotSentForReview": args.changes_not_sent_for_review,
                    "images": checked,
                },
                indent=2,
                ensure_ascii=False,
            )
        )
        return 0

    if args.confirm_package != args.package:
        raise SystemExit(
            f"ERROR: Pass --confirm-package {args.package} to confirm the Play Console upload."
        )

    service, email = build_service()
    edits = service.edits()
    edit_id = None
    try:
        edit = edits.insert(packageName=args.package, body={}).execute()
        edit_id = edit["id"]

        if args.replace:
            edits.images().deleteall(
                packageName=args.package,
                editId=edit_id,
                language=args.language,
                imageType=args.image_type,
            ).execute()

        uploaded = []
        for p in img_paths:
            media = MediaFileUpload(str(p), mimetype="image/png")
            res = edits.images().upload(
                packageName=args.package,
                editId=edit_id,
                language=args.language,
                imageType=args.image_type,
                media_body=media,
            ).execute()
            uploaded.append(res.get("image", {}).get("id"))

        commit_res = edits.commit(
            packageName=args.package,
            editId=edit_id,
            changesNotSentForReview=args.changes_not_sent_for_review,
        ).execute()
        edit_id = None
        print(f"UPLOADED_IMAGES ({len(uploaded)}): {uploaded}")
        print(f"COMMITTED_EDIT: {json.dumps(commit_res, ensure_ascii=False)}")
        print(f"SERVICE_ACCOUNT: {email}")
        return 0
    except HttpError as err:
        print(f"API_ERROR: HTTP {err.resp.status} — {err._get_reason()}", file=sys.stderr)
        try:
            detail = json.loads(err.content.decode("utf-8"))
            print(json.dumps(detail, indent=2, ensure_ascii=False), file=sys.stderr)
        except Exception:
            pass
        return 1
    finally:
        if edit_id:
            try:
                edits.delete(packageName=args.package, editId=edit_id).execute()
            except Exception:
                pass


def main() -> int:
    parser = argparse.ArgumentParser(description="Play Console AAB & Screenshot uploader (API v3)")
    parser.add_argument("--package", default=DEFAULT_PACKAGE)
    sub = parser.add_subparsers(dest="command", required=True)

    sub.add_parser("check", help="Read-only check of API access, tracks, and store listing languages")

    p_aab = sub.add_parser("upload-aab", help="Upload a signed .aab to a Play Console track")
    p_aab.add_argument("--aab", required=True, help="Path to signed .aab file")
    p_aab.add_argument("--track", choices=VALID_TRACKS, default="internal")
    p_aab.add_argument("--status", choices=("draft", "completed"), default="draft")
    p_aab.add_argument("--release-name", default="")
    p_aab.add_argument("--release-notes-json", default="", help="JSON file mapping language -> text")
    p_aab.add_argument("--changes-not-sent-for-review", action="store_true", default=False)
    p_aab.add_argument("--dry-run", action="store_true", default=False)
    p_aab.add_argument("--confirm-package", default="")

    p_img = sub.add_parser("upload-screenshots", help="Upload PNG screenshots for a single store language")
    p_img.add_argument("--language", required=True, help="Play Console language code (e.g. th, en-US, ja-JP)")
    p_img.add_argument("--image-type", choices=VALID_IMAGE_TYPES, default="phoneScreenshots")
    p_img.add_argument("--images", nargs="+", required=True)
    p_img.add_argument("--replace", action="store_true", default=False)
    p_img.add_argument("--changes-not-sent-for-review", action="store_true", default=False)
    p_img.add_argument("--dry-run", action="store_true", default=False)
    p_img.add_argument("--confirm-package", default="")

    args = parser.parse_args()
    if args.command == "check":
        return cmd_check(args)
    if args.command == "upload-aab":
        return cmd_upload_aab(args)
    if args.command == "upload-screenshots":
        return cmd_upload_screenshots(args)
    return 2


if __name__ == "__main__":
    raise SystemExit(main())
