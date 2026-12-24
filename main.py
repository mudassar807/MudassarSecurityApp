import re
import platform
import sys
import os
from kivy.storage.jsonstore import JsonStore
from urllib.parse import urlparse

from kivy import __version__ as kivy_version
from kivy.app import App
from kivy.core.window import Window
from kivy.clock import Clock
from kivy.animation import Animation
from kivy.graphics import Color, Ellipse, Line, PushMatrix, PopMatrix, Rotate, RoundedRectangle
from kivy.uix.widget import Widget
from kivy.metrics import dp
from kivy.uix.boxlayout import BoxLayout
from kivy.uix.gridlayout import GridLayout
from kivy.uix.button import Button
from kivy.uix.label import Label
from kivy.uix.screenmanager import Screen, ScreenManager, FadeTransition
from kivy.uix.scrollview import ScrollView
from kivy.uix.textinput import TextInput
from kivy.utils import platform as kivy_platform

APP_VERSION = "5.0.0"
# Cyber / hacker-terminal inspired palette: near-black, neon green, and subtle green panels.
FONT_PATH = "Roboto"
Window.clearcolor = (0.006, 0.018, 0.012, 1)
PANEL = (0.018, 0.065, 0.035, 1)
TEAL = (0.20, 1.00, 0.38, 1)       # neon green headings and primary actions
BLUE = (0.035, 0.24, 0.11, 1)      # deep matrix-green secondary buttons
WHITE = (0.86, 1.00, 0.89, 1)      # soft green-white text
MUTED = (0.48, 0.68, 0.54, 1)     # subdued terminal text
RED = (1.00, 0.20, 0.24, 1)
AMBER = (1.00, 0.72, 0.16, 1)


def make_label(text, size=16, color=WHITE, height=None, bold=False):
    label = Label(text=text, font_name=FONT_PATH, font_size=dp(size), color=color, bold=bold,
                  halign="left", valign="middle", size_hint_y=None)
    if height is not None:
        label.height = dp(height)
    else:
        label.bind(texture_size=lambda obj, value: setattr(obj, "height", max(dp(42), value[1] + dp(12))))
    label.bind(width=lambda obj, width: setattr(obj, "text_size", (width, None)))
    return label


def make_button(text, callback, color=BLUE, height=54):
    button = Button(text=text, size_hint_y=None, height=dp(height),
                    background_normal="", background_down="", background_color=color,
                    color=WHITE, font_name=FONT_PATH, font_size=dp(15), bold=True)
    button.bind(on_release=callback)
    base_color = tuple(color)
    def pulse(_button, *_args):
        Animation.cancel_all(_button, "background_color")
        flash = (min(1, base_color[0] + 0.12),
                 min(1, base_color[1] + 0.18),
                 min(1, base_color[2] + 0.16), 1)
        (Animation(background_color=flash, duration=0.10) +
         Animation(background_color=base_color, duration=0.22)).start(_button)
    button.bind(on_press=pulse)
    return button


class CyberRadar(Widget):
    """Lightweight animated radar graphic; visual decoration, not a malware scanner."""
    def __init__(self, **kwargs):
        super().__init__(**kwargs)
        self._angle = 0
        self.bind(pos=self._redraw, size=self._redraw)
        self._redraw()
        self._event = Clock.schedule_interval(self._tick, 1 / 30)

    def _tick(self, dt):
        self._angle = (self._angle + 1.8) % 360
        # Update only the rotation instruction; avoid rebuilding the whole canvas every frame.
        if hasattr(self, "_rotate"):
            self._rotate.angle = self._angle
        return True

    def _redraw(self, *_):
        self.canvas.clear()
        cx, cy = self.center
        radius = max(dp(28), min(self.width, self.height) * 0.39)
        with self.canvas:
            # Soft outer rings.
            Color(0.02, 0.30, 0.17, 0.22)
            Line(circle=(cx, cy, radius + dp(13)), width=dp(1))
            Color(0.08, 0.95, 0.48, 0.72)
            Line(circle=(cx, cy, radius), width=dp(1.25))
            Color(0.05, 0.62, 0.72, 0.55)
            Line(circle=(cx, cy, radius * 0.68), width=dp(1))
            Color(0.10, 0.75, 0.48, 0.32)
            Line(circle=(cx, cy, radius * 0.34), width=dp(1))
            # Crosshair.
            Color(0.12, 0.70, 0.46, 0.28)
            Line(points=[cx - radius, cy, cx + radius, cy], width=dp(0.7))
            Line(points=[cx, cy - radius, cx, cy + radius], width=dp(0.7))
            # Rotating sweep.
            PushMatrix()
            self._rotate = Rotate(angle=self._angle, origin=(cx, cy))
            Color(0.12, 1.0, 0.55, 0.95)
            Line(points=[cx, cy, cx, cy + radius], width=dp(2.0))
            PopMatrix()
            # Central pulse point.
            Color(0.12, 1.0, 0.58, 0.95)
            Ellipse(pos=(cx - dp(5), cy - dp(5)), size=(dp(10), dp(10)))
            Color(0.12, 1.0, 0.58, 0.20)
            Ellipse(pos=(cx - dp(12), cy - dp(12)), size=(dp(24), dp(24)))


class ShieldCore(Widget):
    """Multi-layer animated shield emblem; all effects are decorative, not a device scan."""
    def __init__(self, **kwargs):
        super().__init__(**kwargs)
        self._phase = 0.0
        self.bind(pos=self._redraw, size=self._redraw)
        self._redraw()
        Clock.schedule_interval(self._tick, 1 / 30)

    def _tick(self, dt):
        self._phase = (self._phase + 2.4) % 360
        self._redraw()
        return True

    def _redraw(self, *_):
        import math
        self.canvas.clear()
        cx, cy = self.center
        r = max(dp(18), min(self.width, self.height) * 0.29)
        wave = (math.sin(math.radians(self._phase * 2)) + 1) / 2
        pulse = 0.88 + 0.12 * wave
        with self.canvas:
            # Three breathing rings and a rotating orbit create a stronger cyber effect.
            Color(0.0, 0.72, 1.0, 0.10 + 0.12 * wave)
            Line(circle=(cx, cy, r * (1.72 + .06 * wave)), width=dp(2.2))
            Color(0.0, 0.88, 1.0, 0.22 + 0.18 * wave)
            Line(circle=(cx, cy, r * 1.43), width=dp(1.4))
            Color(0.08, 1.0, 0.55, 0.52)
            Line(circle=(cx, cy, r * 1.13), width=dp(1.0))
            # Rotating orbit dot.
            PushMatrix()
            self._orbit = Rotate(angle=self._phase, origin=(cx, cy))
            Color(0.0, 1.0, 1.0, 1)
            Ellipse(pos=(cx + r * 1.43 - dp(4), cy - dp(4)), size=(dp(8), dp(8)))
            Color(0.0, 1.0, 1.0, .35)
            Ellipse(pos=(cx + r * 1.43 - dp(8), cy - dp(8)), size=(dp(16), dp(16)))
            PopMatrix()
            # Shield outline with soft neon halo.
            points = [cx, cy + r * pulse, cx + r * .72, cy + r * .48,
                      cx + r * .62, cy - r * .55, cx, cy - r * 1.02,
                      cx - r * .62, cy - r * .55, cx - r * .72, cy + r * .48,
                      cx, cy + r * pulse]
            Color(0.0, 0.48, 1.0, .20 + .12 * wave)
            Line(points=points, width=dp(9))
            Color(0.0, 0.82, 1.0, .98)
            Line(points=points, width=dp(2.6))
            # Animated horizontal scan beam across the shield.
            scan_y = cy - r * .72 + (self._phase / 360.0) * r * 1.44
            Color(0.10, 1.0, .58, .72)
            Line(points=[cx-r*.53, scan_y, cx+r*.53, scan_y], width=dp(1.7))
            # Check mark.
            Color(0.08, 1.0, .50, 1)
            Line(points=[cx - r * .34, cy - r * .02, cx - r * .08, cy - r * .30,
                         cx + r * .40, cy + r * .28], width=dp(3.5))
            # Center pulse.
            Color(.10, 1.0, .60, .18 + .22 * wave)
            Ellipse(pos=(cx-dp(13), cy-dp(13)), size=(dp(26), dp(26)))


class NeonCardButton(Button):
    """Neon feature card with a gentle breathing glow and a stronger press flash."""
    def __init__(self, accent, **kwargs):
        self.accent = accent
        self._phase = 0.0
        super().__init__(**kwargs)
        self.background_normal = ""
        self.background_down = ""
        self.background_color = (0.006, 0.025, 0.035, 1)
        self.color = WHITE
        self.bold = True
        self.font_name = FONT_PATH
        self.font_size = dp(14)
        self.halign = "center"
        self.valign = "middle"
        self.bind(pos=self._draw_border, size=self._draw_border)
        self._draw_border()
        self.bind(on_press=self._pulse)
        Clock.schedule_interval(self._breathe, 1 / 12)

    def _breathe(self, dt):
        import math
        self._phase = (self._phase + 3.0) % 360
        self._draw_border()
        return True

    def _draw_border(self, *_):
        import math
        self.canvas.after.clear()
        wave = (math.sin(math.radians(self._phase)) + 1) / 2
        with self.canvas.after:
            Color(self.accent[0], self.accent[1], self.accent[2], 0.16 + .22 * wave)
            Line(rounded_rectangle=(self.x + dp(1), self.y + dp(1),
                                   max(dp(1), self.width - dp(2)),
                                   max(dp(1), self.height - dp(2)), dp(14)), width=dp(8))
            Color(self.accent[0], self.accent[1], self.accent[2], 0.72 + .28 * wave)
            Line(rounded_rectangle=(self.x + dp(3), self.y + dp(3),
                                   max(dp(1), self.width - dp(6)),
                                   max(dp(1), self.height - dp(6)), dp(12)), width=dp(1.6))

    def _pulse(self, *_):
        Animation.cancel_all(self, "background_color")
        glow = (min(1, self.accent[0] * .62 + .08),
                min(1, self.accent[1] * .62 + .08),
                min(1, self.accent[2] * .62 + .08), 1)
        (Animation(background_color=glow, duration=.10) +
         Animation(background_color=(.006, .025, .035, 1), duration=.42)).start(self)


class ModuleBadge(Widget):
    """Animated module emblem used on feature pages; visual only."""
    def __init__(self, symbol="01", accent=TEAL, **kwargs):
        super().__init__(**kwargs)
        self.symbol = symbol
        self.accent = accent
        self.phase = 0.0
        self.caption = Label(text=symbol, font_name=FONT_PATH, font_size=dp(25),
                             bold=True, color=WHITE, halign="center", valign="middle")
        self.add_widget(self.caption)
        self.bind(pos=self._layout, size=self._layout)
        self._layout()
        Clock.schedule_interval(self._animate, 1 / 24)

    def _layout(self, *_):
        self.caption.pos = self.pos
        self.caption.size = self.size
        self.caption.text_size = self.size
        self._draw()

    def _animate(self, dt):
        self.phase = (self.phase + 2.0) % 360
        self._draw()
        return True

    def _draw(self):
        self.canvas.before.clear()
        cx, cy = self.center
        radius = max(dp(12), min(self.width, self.height) * 0.32)
        pulse = 0.94 + 0.06 * __import__("math").sin(__import__("math").radians(self.phase * 2))
        with self.canvas.before:
            Color(self.accent[0], self.accent[1], self.accent[2], 0.12)
            Ellipse(pos=(cx-radius*1.48, cy-radius*1.48), size=(radius*2.96, radius*2.96))
            Color(self.accent[0], self.accent[1], self.accent[2], 0.9)
            Line(circle=(cx, cy, radius*pulse), width=dp(2))
            Color(self.accent[0], self.accent[1], self.accent[2], 0.38)
            Line(circle=(cx, cy, radius*1.24), width=dp(1))


class BaseScreen(Screen):
    def __init__(self, **kwargs):
        super().__init__(**kwargs)
        self.outer = BoxLayout(orientation="vertical", padding=dp(12), spacing=dp(8))
        self.add_widget(self.outer)
        scroll = ScrollView(do_scroll_x=False, bar_width=dp(3))
        self.body = BoxLayout(orientation="vertical", spacing=dp(12), size_hint_y=None,
                              padding=(0, dp(2), 0, dp(10)))
        self.body.bind(minimum_height=self.body.setter("height"))
        scroll.add_widget(self.body)
        self.outer.add_widget(scroll)

    def add_heading(self, title, subtitle=None):
        modules = {
            "scam": ("01", (1.0, .16, .24, 1)),
            "dashboard": ("02", (.02, .55, 1.0, 1)),
            "device": ("03", (.12, .92, .28, 1)),
            "privacy": ("04", (.72, .22, 1.0, 1)),
            "permissions": ("05", (1.0, .58, .08, 1)),
            "response": ("06", (.05, .85, .92, 1)),
            "settings": ("07", (.62, .48, 1.0, 1)),
            "about": ("08", (.12, .95, .52, 1)),
            "quickscan": ("Q", TEAL),
            "intro": ("MS", TEAL),
        }
        symbol, accent = modules.get(self.name, ("MS", TEAL))
        hero = BoxLayout(orientation="horizontal", size_hint_y=None, height=dp(116),
                         spacing=dp(10), padding=dp(8))
        with hero.canvas.before:
            Color(.012, .055, .075, 1)
            bg = RoundedRectangle(pos=hero.pos, size=hero.size, radius=[dp(14)])
        hero.bind(pos=lambda obj, val: setattr(bg, "pos", val),
                  size=lambda obj, val: setattr(bg, "size", val))
        hero.add_widget(ModuleBadge(symbol, accent, size_hint_x=None, width=dp(104)))
        text_box = BoxLayout(orientation="vertical", spacing=dp(3))
        text_box.add_widget(make_label(title, 19, accent, bold=True))
        if subtitle:
            text_box.add_widget(make_label(subtitle, 13, MUTED))
        hero.add_widget(text_box)
        self.body.add_widget(hero)

    def add_back(self, app):
        # Persistent app navigation, similar to a native security product bottom bar.
        nav = BoxLayout(orientation="horizontal", size_hint_y=None, height=dp(58), spacing=dp(5), padding=(dp(3), dp(3)))
        items = [("⌂\nHOME", "home"), ("⌕\nCHECK", "scam"), ("▥\nDASH", "dashboard"), ("⚙\nSETTINGS", "settings")]
        for caption, target in items:
            nav.add_widget(make_button(caption, lambda *_args, name=target: app.open_screen(name), PANEL, 52))
        self.outer.add_widget(nav)
        self.outer.add_widget(make_button("‹  BACK TO SECURITY CENTER", lambda *_: app.go_home(), (0.015, .10, .075, 1), 42))


class MudassarSecurity(App):
    def build(self):
        global FONT_PATH
        FONT_PATH = self.find_urdu_font()
        self.history_store = JsonStore(os.path.join(self.user_data_dir, "security_history.json"))
        saved = self.history_store.get("stats") if self.history_store.exists("stats") else {}
        self.scan_count = int(saved.get("scan_count", 0))
        self.warning_count = int(saved.get("warning_count", 0))
        self.high_risk_count = int(saved.get("high_risk_count", 0))
        self.last_scan_summary = saved.get("last_scan_summary", "No messages checked yet.")
        self.recent_scans = list(saved.get("recent_scans", []))[:5]
        Window.softinput_mode = "below_target"
        self.manager = ScreenManager(transition=FadeTransition(duration=0.32))
        for screen in (self.make_intro_screen(), self.make_home(), self.make_scam_screen(),
                       self.make_dashboard_screen(), self.make_device_screen(), self.make_privacy_screen(),
                       self.make_permissions_screen(), self.make_response_screen(),
                       self.make_settings_screen(), self.make_quick_scan_screen(), self.make_about_screen()):
            self.manager.add_widget(screen)
        # Launch directly into the approved cyber dashboard (no old intro/radar screen).
        self.manager.current = "home"
        return self.manager

    def find_urdu_font(self):
        # Prefer Android's bundled Noto Arabic fonts to avoid missing Urdu glyph boxes.
        candidates = [
            "/system/fonts/NotoNaskhArabicUI-Regular.ttf",
            "/system/fonts/NotoSansArabicUI-Regular.ttf",
            "/system/fonts/NotoNaskhArabic-Regular.ttf",
            "/system/fonts/NotoSansArabic-Regular.ttf",
            "/system/fonts/DroidSansArabic.ttf",
        ]
        for path in candidates:
            if os.path.isfile(path):
                return path
        return "Roboto"

    def save_history(self):
        self.history_store.put("stats",
            scan_count=self.scan_count,
            warning_count=self.warning_count,
            high_risk_count=self.high_risk_count,
            last_scan_summary=self.last_scan_summary,
            recent_scans=self.recent_scans[:5])

    def go_home(self):
        self.manager.current = "home"

    def open_screen(self, name):
        self.manager.current = name
        if name == "dashboard":
            self.refresh_dashboard()

    def make_intro_screen(self):
        s = BaseScreen(name="intro")
        s.add_heading("MUDASSAR SECURITY PRO", "INITIALIZING CYBER DEFENSE INTERFACE")
        s.body.add_widget(CyberRadar(size_hint_y=None, height=dp(230)))
        s.body.add_widget(make_label("SECURE CONNECTION  •  LOCAL CHECKER READY", 14, TEAL, bold=True))
        self.intro_status = make_label("BOOT SEQUENCE: STARTING...", 13, MUTED)
        s.body.add_widget(self.intro_status)
        boot_lines = [
            "BOOT SEQUENCE: LOADING INTERFACE...",
            "RADAR MODULE: ONLINE...",
            "PRIVACY MODULE: READY...",
            "SCAM CHECKER: READY...",
            "SYSTEM READY  •  WELCOME"
        ]
        def advance_boot(index=0):
            if index < len(boot_lines) and self.manager.current == "intro":
                self.intro_status.text = boot_lines[index]
                Clock.schedule_once(lambda _dt: advance_boot(index + 1), 0.62)
        Clock.schedule_once(lambda _dt: advance_boot(), 0.35)
        s.body.add_widget(make_button("ENTER SECURITY CENTER", lambda *_: self.open_screen("home"), TEAL, 58))
        s.body.add_widget(make_label(
            "Animated interface only. Security checks run only when you start the relevant feature.",
            12, MUTED
        ))
        return s

    def make_home(self):
        s = BaseScreen(name="home")
        s.outer.padding = [dp(10), dp(9), dp(10), dp(8)]
        s.outer.spacing = dp(6)

        # Brand bar
        brand = BoxLayout(orientation="horizontal", size_hint_y=None, height=dp(54), spacing=dp(8), padding=(dp(5), dp(2)))
        brand.add_widget(make_label("◈", 29, TEAL, 44, True))
        brand_text = BoxLayout(orientation="vertical", spacing=0)
        brand_text.add_widget(make_label("MUDASSAR SECURITY PRO", 17, WHITE, 25, True))
        brand_text.add_widget(make_label("CYBER DEFENSE CENTER  •  v" + APP_VERSION, 10, MUTED, 18, True))
        brand.add_widget(brand_text)
        brand.add_widget(make_button("⚙", lambda *_: self.open_screen("settings"), PANEL, 42))
        s.body.add_widget(brand)

        # Animated shield hero and live status
        hero = BoxLayout(orientation="vertical", size_hint_y=None, height=dp(218), spacing=dp(1), padding=(dp(6), dp(2)))
        hero.add_widget(ShieldCore(size_hint_y=None, height=dp(158)))
        hero.add_widget(make_label("◉  SECURITY CENTER ONLINE  ◉", 14, TEAL, 30, True))
        s.body.add_widget(hero)

        status = BoxLayout(orientation="horizontal", size_hint_y=None, height=dp(76), spacing=dp(7), padding=dp(10))
        with status.canvas.before:
            Color(.012, .105, .075, 1)
            status_bg = RoundedRectangle(pos=status.pos, size=status.size, radius=[dp(14)])
        status.bind(pos=lambda obj, val: setattr(status_bg, "pos", val),
                    size=lambda obj, val: setattr(status_bg, "size", val))
        left = BoxLayout(orientation="vertical", spacing=dp(1))
        left.add_widget(make_label("● SYSTEM STATUS", 12, TEAL, 20, True))
        left.add_widget(make_label("READY  •  ALL MODULES", 13, WHITE, 22, True))
        right = BoxLayout(orientation="vertical", spacing=dp(1))
        right.add_widget(make_label("LOCAL PROTECTION TOOLS", 11, MUTED, 20, True))
        right.add_widget(make_label("No fake scan / score", 12, AMBER, 22, True))
        status.add_widget(left); status.add_widget(right)
        s.body.add_widget(status)

        s.body.add_widget(make_label("▣  SECURITY MODULES", 16, WHITE, 32, True))
        modules = [
            ("🔗", "SCAM & LINK CHECKER", "scam", (1.00, .12, .23, 1)),
            ("◉", "SECURITY DASHBOARD", "dashboard", (.02, .55, 1.00, 1)),
            ("▣", "DEVICE INFORMATION", "device", (.12, .92, .28, 1)),
            ("◈", "PRIVACY & OTP", "privacy", (.72, .22, 1.00, 1)),
            ("⌘", "APP PERMISSIONS", "permissions", (1.00, .58, .08, 1)),
            ("⚠", "EMERGENCY GUIDE", "response", (.05, .85, .92, 1)),
            ("⚙", "SECURITY SETTINGS", "settings", (.62, .48, 1.00, 1)),
            ("ⓘ", "ABOUT THIS APP", "about", (.12, .95, .52, 1)),
        ]
        deck = GridLayout(cols=2, spacing=dp(9), size_hint_y=None,
                          row_default_height=dp(122), row_force_default=True)
        deck.bind(minimum_height=deck.setter("height"))
        for symbol, title, target, accent in modules:
            card = NeonCardButton(
                accent, text=symbol + "\n" + title,
                size_hint_y=None, height=dp(122),
                on_release=lambda *_args, name=target: self.open_screen(name)
            )
            card.font_size = dp(14)
            deck.add_widget(card)
        s.body.add_widget(deck)

        s.body.add_widget(make_label("▰  LIVE ACTIVITY", 15, TEAL, 28, True))
        activity_panel = BoxLayout(orientation="vertical", size_hint_y=None, height=dp(78), padding=dp(9), spacing=dp(2))
        with activity_panel.canvas.before:
            Color(.008, .045, .038, 1)
            activity_bg = RoundedRectangle(pos=activity_panel.pos, size=activity_panel.size, radius=[dp(10)])
        activity_panel.bind(pos=lambda obj, val: setattr(activity_bg, "pos", val),
                            size=lambda obj, val: setattr(activity_bg, "size", val))
        self.home_activity = make_label("● SYSTEM READY — MODULES AVAILABLE\n● MESSAGE CHECKS RUN LOCALLY\n● MALWARE SCAN: GOOGLE PLAY PROTECT", 11, MUTED)
        activity_panel.add_widget(self.home_activity)
        s.body.add_widget(activity_panel)
        s.body.add_widget(make_button("⟲  RUN BASIC DEVICE CHECK", lambda *_: self.start_quick_scan(), PANEL, 48))
        s.body.add_widget(make_label(
            "Visual animations only. Message checks are offline warning-sign checks; this app does not claim to scan all files or installed apps.",
            11, AMBER
        ))
        # Home gets the same persistent navigation as every module.
        home_nav = BoxLayout(orientation="horizontal", size_hint_y=None, height=dp(58), spacing=dp(5), padding=(dp(3), dp(3)))
        for caption, target in [("⌂\nHOME", "home"), ("⌕\nCHECK", "scam"), ("▥\nDASH", "dashboard"), ("⚙\nSETTINGS", "settings")]:
            home_nav.add_widget(make_button(caption, lambda *_args, name=target: self.open_screen(name), PANEL, 52))
        s.outer.add_widget(home_nav)
        return s

    def make_quick_scan_screen(self):
        s = BaseScreen(name="quickscan")
        s.add_heading("QUICK SECURITY CHECK", "A fast check of basic device and app information")
        self.quick_scan_status = make_label("Ready to check. Tap START SCAN.", 17, TEAL, bold=True)
        self.quick_scan_progress = make_label("", 14, MUTED)
        self.quick_scan_results = make_label(
            "This check does not scan files or installed apps for malware. It checks only information Android makes available to this app.",
            14, MUTED
        )
        s.body.add_widget(self.quick_scan_status)
        s.body.add_widget(self.quick_scan_progress)
        s.body.add_widget(self.quick_scan_results)
        s.body.add_widget(make_button("START SCAN", self.start_quick_scan, TEAL, 60))
        s.body.add_widget(make_button("OPEN GOOGLE PLAY PROTECT", self.open_play_protect, PANEL, 54))
        s.body.add_widget(make_label(
            "For malware scanning, use Google Play Protect from the Play Store. Android restricts ordinary apps from silently scanning other apps or private files.",
            13, MUTED
        ))
        s.add_back(self)
        return s

    def start_quick_scan(self, *_):
        self.manager.current = "quickscan"
        self.quick_scan_status.text = "SCANNING DEVICE INFORMATION..."
        self.quick_scan_progress.text = "Checking 1 of 4..."
        self.quick_scan_results.text = "Please wait. This is a short local safety check."
        self._quick_scan_step = 0
        self._quick_scan_checks = [
            "Checking Android/runtime availability...",
            "Checking app version and device information...",
            "Checking whether Android details are accessible...",
            "Preparing recommended protection actions..."
        ]
        if hasattr(self, "_quick_scan_event") and self._quick_scan_event:
            self._quick_scan_event.cancel()
        self._quick_scan_event = Clock.schedule_interval(self._advance_quick_scan, 0.65)

    def _advance_quick_scan(self, _dt):
        self._quick_scan_step += 1
        total = len(self._quick_scan_checks)
        if self._quick_scan_step < total:
            self.quick_scan_progress.text = (
                f"Checking {self._quick_scan_step + 1} of {total}...\n"
                + self._quick_scan_checks[self._quick_scan_step]
            )
            return True

        if hasattr(self, "_quick_scan_event") and self._quick_scan_event:
            self._quick_scan_event.cancel()
            self._quick_scan_event = None

        details = [
            "App version: " + APP_VERSION,
            "Platform: " + str(kivy_platform),
            "Python runtime: " + sys.version.split()[0],
        ]
        if kivy_platform == "android":
            try:
                from jnius import autoclass
                Version = autoclass("android.os.Build$VERSION")
                Build = autoclass("android.os.Build")
                details.extend([
                    "Android version: " + str(Version.RELEASE),
                    "Android SDK: " + str(Version.SDK_INT),
                    "Device: " + str(Build.MANUFACTURER) + " " + str(Build.MODEL),
                ])
                if int(Version.SDK_INT) < 29:
                    details.append("Recommendation: check whether your device has a newer Android update.")
                else:
                    details.append("Android version information is available.")
            except Exception:
                details.append("Android security details: not exposed to this app.")
        else:
            details.append("Android-only checks are unavailable on this platform.")

        details.extend([
            "",
            "RESULT: Basic information check completed.",
            "MALWARE STATUS: Not scanned by this app.",
            "NEXT STEP: Open Google Play Protect and run its app scan.",
            "This result is not a certificate that the phone is virus-free."
        ])
        self.quick_scan_status.text = "BASIC CHECK COMPLETE"
        self.quick_scan_status.color = TEAL
        self.quick_scan_progress.text = "4 of 4 checks completed."
        self.quick_scan_results.text = "\n".join(details)
        return False

    def open_play_protect(self, *_):
        if kivy_platform != "android":
            self.show_notice("Google Play Protect is available on supported Android devices.")
            return
        try:
            from jnius import autoclass
            PythonActivity = autoclass("org.kivy.android.PythonActivity")
            Intent = autoclass("android.content.Intent")
            intent = Intent("com.google.android.gms.security.settings.SECURITY_SETTINGS")
            PythonActivity.mActivity.startActivity(intent)
        except Exception:
            self.show_notice(
                "Open Google Play Store → profile icon → Play Protect → Scan. "
                "This app cannot run Play Protect itself."
            )

    def make_dashboard_screen(self):
        s = BaseScreen(name="dashboard")
        s.add_heading("SECURITY DASHBOARD", "A summary of checks performed inside this app")
        self.dashboard_stats = make_label("", 17, WHITE)
        self.dashboard_last = make_label("", 14, MUTED)
        self.dashboard_recent = make_label("", 14)
        s.body.add_widget(self.dashboard_stats)
        s.body.add_widget(self.dashboard_last)
        s.body.add_widget(make_label("RECENT CHECKS", 16, TEAL, 30, True))
        s.body.add_widget(self.dashboard_recent)
        s.body.add_widget(make_button("CHECK A MESSAGE", lambda *_: self.open_screen("scam"), TEAL))
        s.body.add_widget(make_label("These are local app activity numbers, not a measurement of your phone's overall security. A low count does not prove a message is genuine.", 13, MUTED))
        s.add_back(self)
        self.refresh_dashboard()
        return s

    def refresh_dashboard(self):
        if not hasattr(self, "dashboard_stats"):
            return
        self.dashboard_stats.text = (f"Messages checked: {self.scan_count}\nWarning signs found: {self.warning_count}\nChecks marked high risk: {self.high_risk_count}")
        self.dashboard_last.text = "Latest check: " + self.last_scan_summary
        self.dashboard_recent.text = "\n".join("• " + x for x in self.recent_scans) if self.recent_scans else "No checks yet."

    def make_device_screen(self):
        s = BaseScreen(name="device")
        s.add_heading("DEVICE INFORMATION", "Technical details available to this app")
        rows = [f"App version: {APP_VERSION}", f"Runtime platform: {kivy_platform}",
                f"Operating system: {platform.system() or 'Not reported'}", f"OS / kernel release: {platform.release() or 'Not reported'}",
                f"Device architecture: {platform.machine() or 'Not reported'}", f"Python version: {sys.version.split()[0]}",
                f"Kivy version: {kivy_version}", f"App window: {int(Window.width)} × {int(Window.height)}"]
        if kivy_platform == "android":
            try:
                from jnius import autoclass
                Build = autoclass("android.os.Build")
                Version = autoclass("android.os.Build$VERSION")
                rows += [f"Manufacturer: {Build.MANUFACTURER}", f"Device model: {Build.MODEL}",
                         f"Android version: {Version.RELEASE}", f"Android SDK level: {Version.SDK_INT}"]
            except Exception:
                rows.append("Extra Android details: Not available in this runtime.")
        s.body.add_widget(make_label("\n".join(rows), 15))
        s.body.add_widget(make_label("This page does not read contacts, SMS, call logs, photos, personal files, or passwords. Some device details may not be exposed by Android.", 13, MUTED))
        s.add_back(self)
        return s

    def make_privacy_screen(self):
        s = BaseScreen(name="privacy")
        s.add_heading("PRIVACY PROTECTION", "A practical safety checklist")
        tips = [
            ("1. OTP and verification codes", "Never share an OTP or verification code with callers, chat contacts, or anyone claiming to be support."),
            ("2. Passwords and PINs", "Use unique passwords. Never send passwords or PINs in messages."),
            ("3. Suspicious links", "Do not open unexpected links. Open the official app yourself or type the known website address."),
            ("4. Payments and prizes", "Verify fees, refunds, prize claims, and money requests independently before paying."),
            ("5. App permissions", "Android Settings → Apps → choose an app → Permissions. Remove permissions it does not need."),
            ("6. Account protection", "Enable two-step verification where available and keep Android, browsers, and apps updated."),
            ("7. If you suspect a scam", "Stop replying, do not pay, save evidence, and contact your bank through its official app or phone number."),
            ("8. If you clicked a suspicious link", "Close the page. Do not enter details. If you entered a password, change it using the official app or website."),
            ("9. Remote access safety", "Never install remote-control apps or share your screen because an unknown caller asks you to."),
            ("10. Link checking", "Check the exact spelling of a website domain. A padlock alone does not prove a site is genuine."),
            ("11. SIM and account safety", "Protect your mobile account with your network provider's official security options."),
            ("12. Backups and updates", "Keep important data backed up and install Android and app updates from trusted sources."),
        ]
        for title, detail in tips:
            s.body.add_widget(make_label(title, 16, TEAL, 30, True))
            s.body.add_widget(make_label(detail, 14))
        s.body.add_widget(make_label("This page provides guidance only. It does not automatically change Android settings, scan installed apps, or block websites.", 13, MUTED))
        s.add_back(self)
        return s

    def make_permissions_screen(self):
        s = BaseScreen(name="permissions")
        s.add_heading("APP PERMISSIONS CENTER", "Live permission status for this app")
        s.body.add_widget(make_label(
            "This page reports permissions requested by Mudassar Security Pro itself. It does not inspect permissions of other apps.",
            13, MUTED
        ))
        self.permission_status_label = make_label("Checking permissions...", 15, WHITE)
        s.body.add_widget(self.permission_status_label)
        s.body.add_widget(make_button("REFRESH PERMISSION STATUS", self.refresh_permission_status, TEAL, 54))
        s.body.add_widget(make_label("ANDROID PRIVACY GUIDANCE", 17, TEAL, 32, True))
        tips = [
            "Camera and microphone: keep denied unless a feature genuinely needs them.",
            "Location: allow only while using an app when it is necessary.",
            "Contacts, SMS and call logs: do not grant without a clear need.",
            "Photos and files: prefer Android's limited photo/file access options.",
            "Accessibility and notification access: grant only to trusted apps for a clear purpose.",
            "Install unknown apps: keep disabled unless you deliberately trust the source."
        ]
        for tip in tips:
            s.body.add_widget(make_label("• " + tip, 14))
        s.body.add_widget(make_button("OPEN ANDROID APP SETTINGS", self.open_android_app_settings, TEAL, 54))
        s.body.add_widget(make_button("OPEN THIS APP'S SETTINGS", self.open_this_app_settings, PANEL, 50))
        s.body.add_widget(make_label(
            "No permission is requested just to make this app appear secure. If Android reports that no permissions are required, that is a valid and privacy-friendly result.",
            13, MUTED
        ))
        s.add_back(self)
        Clock.schedule_once(lambda _dt: self.refresh_permission_status(), 0.2)
        return s

    def refresh_permission_status(self, *_):
        if not hasattr(self, "permission_status_label"):
            return
        if kivy_platform != "android":
            self.permission_status_label.text = "Permission status is available on Android devices only."
            return
        try:
            from jnius import autoclass
            PythonActivity = autoclass("org.kivy.android.PythonActivity")
            PackageManager = autoclass("android.content.pm.PackageManager")
            activity = PythonActivity.mActivity
            package_name = str(activity.getPackageName())
            info = activity.getPackageManager().getPackageInfo(package_name, 4096)  # GET_PERMISSIONS
            requested = info.requestedPermissions
            if requested is None or len(requested) == 0:
                self.permission_status_label.text = "APP PERMISSION STATUS\nNo runtime permissions requested by this app.\nStatus: NOT REQUIRED"
                self.permission_status_label.color = TEAL
                return
            lines = ["APP PERMISSION STATUS"]
            granted_count = 0
            for permission in requested:
                permission_name = str(permission)
                try:
                    granted = activity.checkSelfPermission(permission_name) == PackageManager.PERMISSION_GRANTED
                except Exception:
                    granted = activity.getPackageManager().checkPermission(permission_name, package_name) == PackageManager.PERMISSION_GRANTED
                state = "GRANTED" if granted else "NOT GRANTED"
                if granted:
                    granted_count += 1
                short_name = permission_name.split(".")[-1]
                lines.append(short_name + ": " + state)
            lines.append("\nGranted: " + str(granted_count) + " / " + str(len(requested)))
            self.permission_status_label.text = "\n".join(lines)
            self.permission_status_label.color = TEAL if granted_count == len(requested) else AMBER
        except Exception as exc:
            self.permission_status_label.text = (
                "Could not read permission status in this Android build.\n"
                "Open this app's Android settings to review permissions.\nDetails: " + str(exc)
            )
            self.permission_status_label.color = AMBER

    def open_android_app_settings(self, *_):
        if kivy_platform != "android":
            self.show_notice("Android settings are available only on an Android device.")
            return
        try:
            from jnius import autoclass
            PythonActivity = autoclass("org.kivy.android.PythonActivity")
            Settings = autoclass("android.provider.Settings")
            Intent = autoclass("android.content.Intent")
            activity = PythonActivity.mActivity
            intent = Intent(Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS)
            activity.startActivity(intent)
        except Exception as exc:
            self.show_notice("Could not open Android settings: " + str(exc))

    def open_this_app_settings(self, *_):
        if kivy_platform != "android":
            self.show_notice("This option is available only on Android.")
            return
        try:
            from jnius import autoclass
            PythonActivity = autoclass("org.kivy.android.PythonActivity")
            Intent = autoclass("android.content.Intent")
            Uri = autoclass("android.net.Uri")
            activity = PythonActivity.mActivity
            package_uri = Uri.parse("package:" + str(activity.getPackageName()))
            intent = Intent("android.settings.APPLICATION_DETAILS_SETTINGS")
            intent.setData(package_uri)
            activity.startActivity(intent)
        except Exception as exc:
            self.show_notice("Could not open this app's settings: " + str(exc))

    def show_notice(self, message):
        from kivy.uix.popup import Popup
        popup = Popup(title="MUDASSAR SECURITY PRO", content=make_label(message, 14),
                      size_hint=(0.88, None), height=dp(220), auto_dismiss=True)
        popup.open()

    def make_response_screen(self):
        s = BaseScreen(name="response")
        s.add_heading("SCAM EMERGENCY GUIDE", "What to do if you receive a suspicious message or think you were scammed")
        steps = [
            ("1. Stop contact", "Do not reply, click more links, share codes, install apps, or send money."),
            ("2. Protect accounts", "Use the official app or website to change exposed passwords. Sign out other sessions if the service provides that option."),
            ("3. Contact your bank", "If money or card details may be exposed, contact your bank using the number on its official card or website."),
            ("4. Secure your phone", "Remove an app only if you recognize it as unwanted; review its permissions and run Google Play Protect or a trusted security app."),
            ("5. Save evidence", "Keep screenshots, transaction IDs, phone numbers and messages. Do not publish private information."),
            ("6. Report", "Report the account, message, transaction or incident through the relevant official service or local authority."),
        ]
        for title, detail in steps:
            s.body.add_widget(make_label(title, 16, TEAL, 30, True))
            s.body.add_widget(make_label(detail, 14))
        s.body.add_widget(make_label("If you are in immediate danger or a financial crime is in progress, contact the appropriate local emergency or official support service. This app cannot freeze accounts, remove malware, or block a scammer.", 13, AMBER))
        s.add_back(self)
        return s

    def make_settings_screen(self):
        s = BaseScreen(name="settings")
        s.add_heading("SETTINGS", "App information and safe-use options")
        s.body.add_widget(make_label("THEME: MATRIX BLACK + NEON GREEN", 16, TEAL, 34, True))
        s.body.add_widget(make_label("This build uses an offline-first design. Message text entered into the checker is processed locally by the checker code.", 14))
        s.body.add_widget(make_label("SAFETY REMINDERS", 16, TEAL, 32, True))
        s.body.add_widget(make_label("• Never enter real OTPs, passwords, PINs or bank details.\n• Do not treat 'no warning signs' as proof of safety.\n• Install app updates only from a trusted source.\n• Review Android permissions periodically.", 14))
        s.body.add_widget(make_button("REVIEW APP PERMISSIONS", lambda *_: self.open_screen("permissions"), TEAL))
        s.body.add_widget(make_button("OPEN SCAM EMERGENCY GUIDE", lambda *_: self.open_screen("response"), PANEL))
        s.body.add_widget(make_label("Version " + APP_VERSION + " | No account or cloud service is required by this offline checker.", 13, MUTED))
        s.add_back(self)
        return s

    def make_about_screen(self):
        s = BaseScreen(name="about")
        s.add_heading("ABOUT MUDASSAR SECURITY PRO", "Version " + APP_VERSION)
        about = ("MUDASSAR SECURITY PRO is an offline security-awareness assistant.\n\n"
                 "FEATURES\n• Scam and phishing warning-sign checker for English, Urdu script, and common Roman Urdu phrases.\n"
                 "• Link warning checks for shortened links, numeric IP addresses, and unusual-looking domains.\n"
                 "• Local dashboard with scan totals and recent results.\n• Device and app runtime information.\n"
                 "• Practical privacy, OTP, PIN, password and account-safety guidance.\n• Android app-permission review shortcuts and a scam emergency guide.\n• Settings page and Matrix-style dark/neon-green interface.\n• Extra warning patterns for impersonation, suspicious payments, remote-access requests, and account threats.\n\nPRIVACY\n"
                 "Message text is analyzed locally by this version and is not uploaded by the checker.\n\n"
                 "LIMITATIONS\nThis app does not connect to live threat-intelligence services, verify website reputation, scan installed apps for malware, clean junk files, or block malicious websites. It may miss scams or flag harmless messages. Verify unexpected requests through official channels.")
        s.body.add_widget(make_label(about, 14))
        s.add_back(self)
        return s

    def make_scam_screen(self):
        s = BaseScreen(name="scam")
        s.add_heading("SCAM & PHISHING CHECKER", "Paste a suspicious SMS, WhatsApp message, or email text below.")
        s.body.add_widget(make_label("Do not paste real passwords, OTPs, PINs, or private account details.", 13, MUTED))
        self.message_input = TextInput(hint_text="Paste message here...", multiline=True, size_hint_y=None,
            height=dp(190), padding=[dp(12)] * 4, font_size=dp(17), background_normal="",
            background_active="", background_color=(0.012, 0.045, 0.025, 1), foreground_color=WHITE, font_name=FONT_PATH,
            hint_text_color=MUTED, cursor_color=TEAL)
        s.body.add_widget(self.message_input)
        s.body.add_widget(make_button("ANALYZE MESSAGE", self.analyze_message, TEAL, 58))
        self.result_label = make_label("Your result will appear here after analysis.", 15, MUTED)
        self.reasons_label = make_label("", 14)
        s.body.add_widget(self.result_label)
        s.body.add_widget(self.reasons_label)
        s.body.add_widget(make_button("CLEAR MESSAGE", self.clear_message, PANEL, 46))
        s.add_back(self)
        return s

    def clear_message(self, *_):
        self.message_input.text = ""
        self.result_label.text = "Your result will appear here after analysis."
        self.result_label.color = MUTED
        self.reasons_label.text = ""

    def analyze_message(self, *_):
        message = self.message_input.text.strip()
        if not message:
            self.result_label.text = "Please paste a message first."
            self.result_label.color = MUTED
            self.reasons_label.text = ""
            return
        findings, seen = [], set()
        def add_finding(item):
            low = item.lower()
            if "otp" in low or "verification code" in low:
                group = "otp"
            elif "prize" in low or "reward" in low or "gift" in low or "انعام" in low:
                group = "prize"
            elif "password" in low or "pin" in low or "پاس" in low:
                group = "credentials"
            elif "urgent" in low or "pressure" in low or "جلدی" in low:
                group = "urgency"
            elif "bank" in low or "payment" in low or "wallet" in low or "رقم" in low:
                group = "payment"
            else:
                group = item
            if group not in seen:
                findings.append(item)
                seen.add(group)
        checks = [
            (r"\b(otp|one.time.password|verification code|security code)\b", "The message mentions an OTP or verification code. Never share these codes."),
            (r"\b(pin|password|passcode|login details|account details)\b", "It mentions sensitive login information. Never send passwords or PINs in a message."),
            (r"\b(urgent|immediately|right now|within 24 hours|account.*(block|suspend|close))\b", "Urgent pressure or account-threat language can be used to rush people into scams."),
            (r"\b(prize|winner|won|lottery|giveaway|claim your reward|free gift)\b", "Unexpected prizes or rewards may be bait. Verify through the official service."),
            (r"\b(bank|wallet|easypaisa|jazzcash|payment|transfer)\b", "The message refers to banking, payments, or a wallet. Verify using official contact details."),
            (r"\b(click here|verify now|update your account|confirm your account)\b", "It urges you to click or verify an account. Avoid links in unexpected messages."),
            (r"\b(send money|pay fee|processing fee|refund|investment guaranteed)\b", "It mentions money, fees, refunds, or guaranteed returns. Check independently before paying."),
            (r"\b(police|federal|fbr|customs|courier|delivery)\b", "It uses an authority or delivery-related claim. Check directly with the official organization."),
            (r"\b(remote access|anydesk|teamviewer|screen sharing|install this app)\b", "It asks for remote access or screen sharing. Do not allow access to an unknown caller."),
            (r"\b(account.*(locked|limited|suspended)|reactivate.*account|kyc.*(update|verify))\b", "It claims an account is locked or requires urgent verification. Check only in the official app."),
            (r"\b(crypto|bitcoin|double your money|guaranteed profit|investment scheme)\b", "It mentions investment or unusually high returns. Guaranteed-profit claims are a serious warning sign."),
        ]
        for pattern, explanation in checks:
            if re.search(pattern, message, re.I): add_finding(explanation)
        urdu_checks = [
            (r"(او\s*ٹی\s*پی|تصدیقی\s*کوڈ)", "The message mentions an OTP or verification code. Never share it."),
            (r"(پن\s*کوڈ|پاس\s*ورڈ|خفیہ\s*کوڈ)", "Urdu warning: it mentions a PIN or password. Never share these details."),
            (r"(فوراً|فوری|ابھی|آخری\s*موقع|اکاؤنٹ\s*(بند|بلاک|معطل))", "Urdu warning: urgent action or an account-block threat can be a pressure tactic."),
            (r"(انعام|مبارک\s*باد|جیت\s*گئے|لاٹری|مفت\s*تحفہ)", "Urdu warning: an unexpected prize or free gift may be a scam lure."),
            (r"(بینک|ایزی\s*پیسہ|جاز\s*کیش|رقم|ادائیگی)", "Urdu warning: verify bank or payment requests through the official service."),
            (r"(لنک\s*کھولیں|کلک\s*کریں|تصدیق\s*کریں|ویریفائی)", "Urdu warning: avoid opening links in unexpected messages."),
            (r"(پیسے\s*بھیجیں|فیس\s*جمع|ریفنڈ|یقینی\s*منافع)", "Urdu warning: money, fee, or guaranteed-profit requests need independent checking."),
            (r"(ریموٹ\s*ایکسیس|اسکرین\s*شیئر|اینی\s*ڈیسک|ٹیم\s*ویور)", "Urdu warning: do not give remote access or screen sharing to an unknown person."),
        ]
        for pattern, explanation in urdu_checks:
            if re.search(pattern, message, re.I): add_finding(explanation)
        roman_checks = [
            (r"\b(for(an)?|fauran|abhi|jaldi|aakhri mauqa|akhri moka)\b", "Roman Urdu warning: pressure to act quickly can be a scam sign."),
            (r"\b(inam|inaam|mubarak ho|jeet gaye|lottery|muft tohfa)\b", "Roman Urdu warning: an unexpected prize or free gift may be a scam lure."),
            (r"\b(easypaisa|jazzcash|bank|raqam|paisa|paise|payment)\b", "Roman Urdu warning: verify bank or money requests through the official service."),
            (r"\b(link kholo|link kholen|click karo|click karein|verify karo|tasdeeq karo)\b", "Roman Urdu warning: do not open unexpected links; check through the official app."),
            (r"\b(paise bhejo|paisy bhejo|fee jama|fees jama|refund|double paisa|yaqeeni munafa)\b", "Roman Urdu warning: requests for fees, money, or guaranteed profit need independent checking."),
            (r"\b(account band|account block|account suspend|sim band|sim block)\b", "Roman Urdu warning: threats to block an account or SIM can create panic."),
        ]
        for pattern, explanation in roman_checks:
            if re.search(pattern, message, re.I): add_finding(explanation)
        urls = re.findall(r"https?://[^\s]+|www\.[^\s]+", message, re.I)
        for raw in urls:
            candidate = raw.rstrip(".,);!?]")
            if not candidate.lower().startswith(("http://", "https://")): candidate = "http://" + candidate
            try: host = (urlparse(candidate).hostname or "").lower()
            except Exception: host = ""
            if not host: continue
            if re.search(r"(bit\.ly|tinyurl\.com|t\.co|goo\.gl|cutt\.ly|is\.gd|shorturl\.at)", host):
                add_finding("A shortened link was found. It hides the final website address; verify it before opening.")
            if re.fullmatch(r"\d{1,3}(?:\.\d{1,3}){3}", host):
                add_finding("The link uses a numeric IP address instead of a familiar domain. Treat it cautiously.")
            if host.count("-") >= 2 or len(host) > 35:
                add_finding("The link has an unusual-looking domain. Check its exact spelling and official domain.")
            if host.startswith("xn--") or ".xn--" in host:
                add_finding("The link uses an encoded domain name that may disguise its appearance.")
        self.scan_count += 1
        self.warning_count += len(findings)
        level = ("HIGH RISK" if len(findings) >= 2 and any(
            "otp" in item.lower() or "remote access" in item.lower() for item in findings)
            else ("SUSPICIOUS" if findings else "NO OBVIOUS WARNING SIGNS"))
        if level == "HIGH RISK": self.high_risk_count += 1
        self.last_scan_summary = f"{len(findings)} warning sign(s) — {level}"
        self.recent_scans.insert(0, self.last_scan_summary)
        self.recent_scans = self.recent_scans[:5]
        self.save_history()
        self.refresh_dashboard()
        if findings:
            self.result_label.text = f"{level} — {len(findings)} warning sign(s)"
            self.result_label.color = RED if level == "HIGH RISK" else AMBER
            self.reasons_label.text = "\n\n".join("• " + item for item in findings)
        else:
            self.result_label.text = "NO OBVIOUS WARNING SIGNS FOUND"
            self.result_label.color = TEAL
            self.reasons_label.text = "This quick offline check did not find the patterns it looks for. That does NOT prove the message is genuine or the link is safe. Verify unexpected requests through an official channel."
        self.reasons_label.text += "\n\nIMPORTANT: This is an offline warning-sign check, not antivirus software or a live website reputation scan. It cannot prove a message is safe, inspect installed apps, remove malware, clean storage, or block websites. Never share OTPs, PINs, passwords, or allow remote access to unknown callers."


if __name__ == "__main__":
    MudassarSecurity().run()
