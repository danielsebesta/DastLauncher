#!/usr/bin/env python3
"""Tests for tools/check-translations.py.

Run from the repository root: python -m unittest discover -s tools/tests
"""
import importlib.util
import os
import sys
import tempfile
import textwrap
import unittest

TOOLS = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
REPO = os.path.dirname(TOOLS)
CHECKER_PATH = os.path.join(TOOLS, "check-translations.py")


def load_checker():
    spec = importlib.util.spec_from_file_location("check_translations", CHECKER_PATH)
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module


checker = load_checker()


def write(path, body):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as handle:
        handle.write(textwrap.dedent(body).lstrip())


class WorkingDirectory:
    def __init__(self, path):
        self.path = path

    def __enter__(self):
        self.previous = os.getcwd()
        os.chdir(self.path)
        return self.path

    def __exit__(self, *exc):
        os.chdir(self.previous)
        return False


class ScanTest(unittest.TestCase):
    """A module that splits its strings over several files must be checked file by file."""

    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.res = os.path.join(self.tmp.name, "feature", "demo", "src", "main", "res")
        write(
            os.path.join(self.res, "values", "strings.xml"),
            """
            <?xml version="1.0" encoding="utf-8"?>
            <resources>
              <string name="demo_tap">Tap</string>
            </resources>
            """,
        )

    def tearDown(self):
        self.tmp.cleanup()

    def test_second_strings_file_is_checked(self):
        write(
            os.path.join(self.res, "values", "strings_extra.xml"),
            """
            <?xml version="1.0" encoding="utf-8"?>
            <resources>
              <string name="demo_swipe">Swipe up</string>
            </resources>
            """,
        )
        write(
            os.path.join(self.res, "values-sk", "strings.xml"),
            """
            <?xml version="1.0" encoding="utf-8"?>
            <resources>
              <string name="demo_tap">Klepnutie</string>
            </resources>
            """,
        )
        with WorkingDirectory(self.tmp.name):
            errors, checked = checker.scan()
        self.assertEqual(checked, 2)
        self.assertEqual(len(errors), 1)
        self.assertIn("strings_extra.xml", errors[0])
        self.assertIn("missing file", errors[0])

    def test_translated_second_file_passes(self):
        write(
            os.path.join(self.res, "values", "strings_extra.xml"),
            """
            <?xml version="1.0" encoding="utf-8"?>
            <resources>
              <string name="demo_swipe">Swipe up</string>
              <string name="demo_switch">Switch</string>
            </resources>
            """,
        )
        write(
            os.path.join(self.res, "values-sk", "strings.xml"),
            """
            <?xml version="1.0" encoding="utf-8"?>
            <resources>
              <string name="demo_tap">Klepnutie</string>
            </resources>
            """,
        )
        write(
            os.path.join(self.res, "values-sk", "strings_extra.xml"),
            """
            <?xml version="1.0" encoding="utf-8"?>
            <resources>
              <string name="demo_swipe">Potiahnutie nahor</string>
              <string name="demo_switch">Prepnúť</string>
            </resources>
            """,
        )
        with WorkingDirectory(self.tmp.name):
            errors, checked = checker.scan()
        self.assertEqual(errors, [])
        self.assertEqual(checked, 2)

    def test_string_missing_from_translated_second_file_is_reported(self):
        write(
            os.path.join(self.res, "values", "strings_extra.xml"),
            """
            <?xml version="1.0" encoding="utf-8"?>
            <resources>
              <string name="demo_swipe">Swipe up</string>
              <string name="demo_switch">Switch</string>
            </resources>
            """,
        )
        write(
            os.path.join(self.res, "values-sk", "strings.xml"),
            """
            <?xml version="1.0" encoding="utf-8"?>
            <resources>
              <string name="demo_tap">Klepnutie</string>
            </resources>
            """,
        )
        write(
            os.path.join(self.res, "values-sk", "strings_extra.xml"),
            """
            <?xml version="1.0" encoding="utf-8"?>
            <resources>
              <string name="demo_swipe">Potiahnutie nahor</string>
            </resources>
            """,
        )
        with WorkingDirectory(self.tmp.name):
            errors, _ = checker.scan()
        self.assertEqual(len(errors), 1)
        self.assertIn("missing string demo_switch", errors[0])

    def test_translated_file_without_default_is_reported(self):
        write(
            os.path.join(self.res, "values-sk", "strings.xml"),
            """
            <?xml version="1.0" encoding="utf-8"?>
            <resources>
              <string name="demo_tap">Klepnutie</string>
            </resources>
            """,
        )
        write(
            os.path.join(self.res, "values-sk", "strings_orphan.xml"),
            """
            <?xml version="1.0" encoding="utf-8"?>
            <resources>
              <string name="demo_orphan">Orphan</string>
            </resources>
            """,
        )
        with WorkingDirectory(self.tmp.name):
            errors, _ = checker.scan()
        self.assertEqual(len(errors), 1)
        self.assertIn("strings_orphan.xml: no default file", errors[0])

    def test_placeholder_mismatch_is_reported(self):
        write(
            os.path.join(self.res, "values", "strings.xml"),
            """
            <?xml version="1.0" encoding="utf-8"?>
            <resources>
              <string name="demo_tap">Tap %1$s</string>
            </resources>
            """,
        )
        write(
            os.path.join(self.res, "values-sk", "strings.xml"),
            """
            <?xml version="1.0" encoding="utf-8"?>
            <resources>
              <string name="demo_tap">Klepnutie</string>
            </resources>
            """,
        )
        with WorkingDirectory(self.tmp.name):
            errors, _ = checker.scan()
        self.assertEqual(len(errors), 1)
        self.assertIn("placeholders differ in demo_tap", errors[0])

    def test_language_filter_skips_other_folders(self):
        write(
            os.path.join(self.res, "values-sk", "strings.xml"),
            """
            <?xml version="1.0" encoding="utf-8"?>
            <resources>
              <string name="demo_tap">Klepnutie</string>
            </resources>
            """,
        )
        write(
            os.path.join(self.res, "values-pl", "strings_extra.xml"),
            """
            <?xml version="1.0" encoding="utf-8"?>
            <resources>
              <string name="demo_orphan">Osierocony</string>
            </resources>
            """,
        )
        with WorkingDirectory(self.tmp.name):
            errors, checked = checker.scan({"sk"})
        self.assertEqual(errors, [])
        self.assertEqual(checked, 1)


class RepositoryQuickPickTest(unittest.TestCase):
    """The Dast Quick Pick file of feature/home must stay translated in every locale."""

    NAMES = (
        "home_quickpick_slot_tap",
        "home_quickpick_slot_swipe_up",
        "home_quickpick_flashlight",
        "home_quickpick_state_on",
        "home_quickpick_state_off",
    )

    def test_every_locale_has_the_quick_pick_strings(self):
        res = os.path.join(REPO, "feature", "home", "src", "main", "res")
        default = checker.load(os.path.join(res, "values", "strings_dast_quickpick.xml"))
        self.assertEqual(sorted(name for _, name in default), sorted(self.NAMES))
        for lang in ("cs", "sk", "it", "fr", "pl", "es"):
            with self.subTest(lang=lang):
                translated = checker.load(
                    os.path.join(res, f"values-{lang}", "strings_dast_quickpick.xml")
                )
                self.assertEqual(sorted(name for _, name in translated), sorted(self.NAMES))
                for key, value in translated.items():
                    self.assertTrue(value[0].strip(), f"{lang}: {key[1]} is empty")

    def test_repository_scan_is_clean(self):
        with WorkingDirectory(REPO):
            errors, _ = checker.scan()
        self.assertEqual(errors, [])


if __name__ == "__main__":
    unittest.main(verbosity=2)
