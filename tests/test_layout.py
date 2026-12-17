"""Checks that the repository keeps the layout its README describes."""

from pathlib import Path

import pytest

ROOT = Path(__file__).resolve().parent.parent

TOP_LEVEL_FOLDERS = [
    "record",
    "tracer",
    "patterns",
    "placement",
    "harness",
    "deploy",
    "data",
    "analysis",
    "paper",
]


@pytest.mark.parametrize("folder", TOP_LEVEL_FOLDERS)
def test_every_top_level_folder_has_a_readme(folder: str) -> None:
    readme = ROOT / folder / "README.md"
    assert readme.is_file(), f"{folder}/ needs a README.md saying what goes there"
    assert readme.read_text(encoding="utf-8").strip(), f"{folder}/README.md is empty"


@pytest.mark.parametrize("folder", TOP_LEVEL_FOLDERS)
def test_root_readme_lists_every_top_level_folder(folder: str) -> None:
    readme = (ROOT / "README.md").read_text(encoding="utf-8")
    assert f"`{folder}/`" in readme, f"README.md's layout table does not mention {folder}/"
