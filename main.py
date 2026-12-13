#!/usr/bin/env python3
"""
XRXPWD - Zeus Password Reset Tool for Android
Kivy port of the Xerox Admin Password Reset Tool algorithm
"""

import math
import struct
import os
from kivy.app import App
from kivy.uix.boxlayout import BoxLayout
from kivy.uix.textinput import TextInput
from kivy.uix.button import Button
from kivy.uix.label import Label
from kivy.uix.scrollview import ScrollView
from kivy.uix.gridlayout import GridLayout
from kivy.uix.popup import Popup
from kivy.core.clipboard import Clipboard
from kivy.metrics import dp, sp
from kivy.utils import platform
from kivy.core.window import Window


# ─── Constants ─────────────────────────────────────────────────────────────
CODE_PREFIX = "4343"
DEFAULT_FAMILY = "First"

# Family constant tables (from binary analysis)
FAMILY_TABLE = {
    "First": {
        "page_count_wchar": 0x0450,          # =  1104
        "multiplier_lo": 0x1EB851EC,
        "multiplier_hi": 0x409E4A85,
    },
    "Second": {
        "page_count_wchar": 0x03ED,          # =  1005
        "multiplier_lo": 0xD052934B,
        "multiplier_hi": 0x406839ED,
    },
    "Third": {
        "page_count_wchar": 0x038F,          # =   911
        "multiplier_lo": 0x1EB851EC,
        "multiplier_hi": 0x40901185,
    },
}

CODE_PREFIX = "4343"
DEFAULT_FAMILY = "First"


def _make_double(lo_dword: int, hi_dword: int) -> float:
    """Pack two 32-bit little-endian dwords into an IEEE 754 double."""
    import struct
    raw = struct.pack("<II", lo_dword, hi_dword)
    return struct.unpack("<d", raw)[0]


FAMILY_TABLE = {
    "First": {
        "page_count_wchar": 0x0450,
        "multiplier": _make_double(0x1EB851EC, 0x409E4A85),
    },
    "Second": {
        "page_count_wchar": 0x03ED,
        "multiplier": _make_double(0xD052934B, 0x406839ED),
    },
    "Third": {
        "page_count_wchar": 0x038F,
        "multiplier": _make_double(0x1EB851EC, 0x40901185),
    },
}

CODE_PREFIX = "4343"
DEFAULT_FAMILY = "First"


def detect_family_from_serial(serial_number: str) -> str:
    """Return the family mode selected by the executable for a serial number."""
    if not serial_number:
        raise ValueError("Serial number is required")
    return DEFAULT_FAMILY


def compute_twelve_digit_code(
    serial_number: str,
    page_count: int,
    family: str | None = None,
) -> str:
    """
    Replicates the calculation in FUN_00403bf0.

    Parameters
    ----------
    serial_number : str
        The serial number string entered by the user.  The binary uses the
        rightmost 6 characters and converts that suffix with __vbaR8Str.
    page_count : int
        The page count/Total Impressions entered by the user.  For the
        "First" family, the binary adds Int(page_count / 100.0).
    family : str
        Optional product-family override: "First", "Second", or "Third".
        Defaults to auto-detection from the serial number.

    Returns
    -------
    str
        A 12-digit code string with the binary's fixed 4343 prefix.
    """
    import math
    if family is None or family.lower() == "auto":
        family = detect_family_from_serial(serial_number)

    cfg = FAMILY_TABLE.get(family)
    if cfg is None:
        raise ValueError(f"Unknown family {family!r}; use First/Second/Third")

    # ── Step 1: serial_last6 ──────────────────────────────────────────
    # The binary applies Right$(SerialNumber.Text, 6), then calls __vbaR8Str
    # on that suffix.
    last6_str = serial_number[-6:] if len(serial_number) >= 6 else serial_number
    serial_last6 = float(last6_str)

    # ── Step 2: page_divisor ──────────────────────────────────────────
    # From the disassembly at 0x00403dd0-0x00403e0d ("First" branch):
    #   FLD   [ESI+0x7C]        ; TotalImpressions as Double
    #   FDIV  [ESI+0x9C]        ; divide by 100.0
    #   CALL  __vbaFPInt        ; Int(page_count / 100.0)
    #   FSTP  [ESI+0x84]        ; → page_divisor
    #
    # For non-"First" families, page_divisor = 0.0  (MOV [ESI+0x84], 0).
    import math
    if family == "First":
        page_divisor = math.floor(float(page_count) / 100.0)
    else:
        page_divisor = 0

    # ── Step 3: formula ───────────────────────────────────────────────
    #   result = (page_count_wchar + serial_last6 + page_divisor) * multiplier
    page_count_wchar = float(FAMILY_TABLE[family]["page_count_wchar"])
    multiplier = FAMILY_TABLE[family]["multiplier"]

    result = (page_count_wchar + serial_last6 + page_divisor) * multiplier

    # ── Step 4: integer part → 12-digit 4343-prefixed string ─────────
    result_int = int(math.floor(result))
    result_str = str(result_int).zfill(12)[-12:]
    code = CODE_PREFIX + result_str[len(CODE_PREFIX):]

    return code


def detect_family_from_serial(serial_number: str) -> str:
    """Return the family mode selected by the executable for a serial number."""
    if not serial_number:
        raise ValueError("Serial number is required")
    return DEFAULT_FAMILY


# ─── Kivy UI ──────────────────────────────────────────────────────────────

class XRXPWDApp(App):
    def build(self):
        self.title = "XRXPWD - Zeus Password Reset"

        # Main layout
        main_layout = BoxLayout(orientation='vertical', padding=dp(20), spacing=dp(15))

        # Title
        title = Label(
            text="XRXPWD",
            font_size=sp(32),
            bold=True,
            color=(1, 0.84, 0, 1),  # Gold
            size_hint_y=None,
            height=dp(60)
        )
        main_layout.add_widget(title)

        # Subtitle
        subtitle = Label(
            text="Zeus Password Reset Tool",
            font_size=sp(16),
            color=(0.88, 0.88, 0.88, 1),
            size_hint_y=None,
            height=dp(30)
        )
        main_layout.add_widget(subtitle)

        # Input card
        input_card = BoxLayout(orientation='vertical', padding=dp(20), spacing=dp(15),
                               size_hint_y=None, height=dp(280))
        input_card.canvas.before.clear()
        with input_card.canvas.before:
            from kivy.graphics import Color, RoundedRectangle
            Color(0.1, 0.1, 0.1, 1)
            self.input_card_rect = RoundedRectangle(pos=input_card.pos, size=input_card.size, radius=[dp(16)])
            input_card.bind(pos=self.update_rect, size=self.update_rect)

        # Serial number input
        serial_label = Label(
            text="Serial Number (last 6 digits used)",
            font_size=sp(14),
            color=(0.88, 0.88, 0.88, 1),
            size_hint_y=None,
            height=dp(25),
            halign='left'
        )
        self.serial_input = TextInput(
            hint_text="e.g. ABC123456789",
            multiline=False,
            font_size=sp(16),
            padding=(dp(10), dp(10)),
            size_hint_y=None,
            height=dp(50),
            background_color=(0.15, 0.15, 0.15, 1),
            foreground_color=(1, 1, 1, 1),
            cursor_color=(1, 0.84, 0, 1)
        )

        # Page count input
        page_label = Label(
            text="Page Count / Total Impressions",
            font_size=sp(14),
            color=(0.88, 0.88, 0.88, 1),
            size_hint_y=None,
            height=dp(25),
            halign='left'
        )
        self.page_input = TextInput(
            hint_text="e.g. 50000",
            multiline=False,
            font_size=sp(16),
            padding=(dp(10), dp(10)),
            size_hint_y=None,
            height=dp(50),
            input_filter='int',
            background_color=(0.15, 0.15, 0.15, 1),
            foreground_color=(1, 1, 1, 1),
            cursor_color=(1, 0.84, 0, 1)
        )

        # Family spinner
        from kivy.uix.spinner import Spinner
        family_label = Label(
            text="Product Family",
            font_size=sp(14),
            color=(0.88, 0.88, 0.88, 1),
            size_hint_y=None,
            height=dp(25),
            halign='left'
        )
        self.family_spinner = Spinner(
            text='Auto Detect',
            values=('Auto Detect', 'First', 'Second', 'Third'),
            size_hint_y=None,
            height=dp(50),
            background_color=(0.15, 0.15, 0.15, 1),
            color=(1, 0.84, 0, 1)
        )

        input_card.add_widget(serial_label)
        input_card.add_widget(self.serial_input)
        input_card.add_widget(page_label)
        input_card.add_widget(self.page_input)
        input_card.add_widget(family_label)
        input_card.add_widget(self.family_spinner)

        main_layout.add_widget(input_card)

        # Generate button
        self.generate_btn = Button(
            text="Generate 12-Digit Code",
            font_size=sp(18),
            bold=True,
            size_hint_y=None,
            height=dp(55),
            background_color=(1, 0.84, 0, 1),
            color=(0, 0, 0, 1)
        )
        self.generate_btn.bind(on_press=self.generate_code)
        main_layout.add_widget(self.generate_btn)

        # Result card (initially hidden)
        self.result_card = BoxLayout(orientation='vertical', padding=dp(20), spacing=dp(15),
                                     size_hint_y=None, height=dp(0), opacity=0)
        self.result_card.canvas.before.clear()
        with self.result_card.canvas.before:
            Color(0.15, 0.15, 0.15, 1)
            self.result_card_rect = RoundedRectangle(pos=self.result_card.pos, size=self.result_card.size, radius=[dp(16)])
            self.result_card.bind(pos=self.update_rect, size=self.update_rect)

        self.result_label = Label(
            text="12-Digit Code:",
            font_size=sp(16),
            color=(1, 0.84, 0, 1),
            size_hint_y=None,
            height=dp(30),
            halign='left'
        )

        self.result_code = Label(
            text="",
            font_size=sp(28),
            bold=True,
            color=(1, 1, 1, 1),
            size_hint_y=None,
            height=dp(50),
            letter_spacing=sp(2)
        )

        self.copy_btn = Button(
            text="Copy Code",
            font_size=sp(16),
            size_hint_y=None,
            height=dp(50),
            background_color=(0.2, 0.2, 0.2, 1),
            color=(1, 0.84, 0, 1)
        )
        self.copy_btn.bind(on_press=self.copy_code)

        self.result_card.add_widget(self.result_label)
        self.result_card.add_widget(self.result_code)
        self.result_card.add_widget(self.copy_btn)
        main_layout.add_widget(self.result_card)

        return main_layout

    def update_rect(self, instance, value):
        if hasattr(self, 'input_card_rect') and instance == self.root.children[0].children[-1]:
            self.input_card_rect.pos = instance.pos
            self.input_card_rect.size = instance.size
        if hasattr(self, 'result_card_rect') and instance == self.result_card:
            self.result_card_rect.pos = instance.pos
            self.result_card_rect.size = instance.size

    def generate_code(self, instance):
        serial = self.serial_input.text.strip()
        page_text = self.page_input.text.strip()
        family = self.family_spinner.text

        if not serial:
            self.show_error("Please enter a serial number")
            return
        if not page_text:
            self.show_error("Please enter a page count")
            return

        try:
            page_count = int(page_text)
        except ValueError:
            self.show_error("Page count must be a number")
            return

        family = None if family == "Auto Detect" else family

        try:
            code = compute_twelve_digit_code(serial, int(page_text), family)
            self.result_code.text = code
            self.result_card.height = dp(180)
            self.result_card.opacity = 1
            # Animate in
            from kivy.animation import Animation
            anim = Animation(height=dp(180), opacity=1, duration=0.3)
            anim.start(self.result_card)
        except Exception as e:
            self.show_error(f"Error: {str(e)}")

    def copy_code(self, instance):
        code = self.result_code.text
        if code:
            Clipboard.copy(code)
            # Visual feedback
            original_text = self.copy_btn.text
            self.copy_btn.text = "Copied!"
            self.copy_btn.color = (0, 1, 0, 1)
            from kivy.clock import Clock
            Clock.schedule_once(lambda dt: self.reset_copy_btn(original_text), 1.5)

    def reset_copy_btn(self, original_text):
        self.copy_btn.text = original_text
        self.copy_btn.color = (1, 0.84, 0, 1)

    def show_error(self, message):
        popup = Popup(
            title='Error',
            content=Label(text=message, color=(1, 0.3, 0.3, 1)),
            size_hint=(0.8, 0.3),
            background_color=(0.1, 0.1, 0.1, 1)
        )
        popup.open()

    def update_rect(self, instance, value):
        pass  # placeholder


if __name__ == '__main__':
    XRXPWDApp().run()