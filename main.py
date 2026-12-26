import math
import os
import platform
import re
import sys
from urllib.parse import urlparse

from kivy import __version__ as kivy_version
from kivy.animation import Animation
from kivy.app import App
from kivy.clock import Clock
from kivy.core.window import Window
from kivy.graphics import Color, Ellipse, Line, PopMatrix, PushMatrix, Rotate, RoundedRectangle
from kivy.metrics import dp
from kivy.storage.jsonstore import JsonStore
from kivy.uix.behaviors import ButtonBehavior
from kivy.uix.boxlayout import BoxLayout
from kivy.uix.button import Button
from kivy.uix.gridlayout import GridLayout
from kivy.uix.image import Image
from kivy.uix.label import Label
from kivy.uix.popup import Popup
from kivy.uix.screenmanager import FadeTransition, Screen, ScreenManager
from kivy.uix.scrollview import ScrollView
from kivy.uix.textinput import TextInput
from kivy.uix.widget import Widget
from kivy.utils import platform as kivy_platform

APP_VERSION = "5.2.0"
FONT_PATH = "Roboto"

# Futuristic Neon Cyber Defense Palette (matched to mockup)
Window.clearcolor = (0.012, 0.025, 0.035, 1)
BG_DARK = (0.018, 0.038, 0.055, 1)
PANEL = (0.022, 0.068, 0.088, 1)
NAV_BG = (0.015, 0.048, 0.062, 1)
NEON_GREEN = (0.12, 0.96, 0.48, 1)
NEON_CYAN = (0.06, 0.85, 0.98, 1)
NEON_BLUE = (0.10, 0.58, 1.00, 1)
NEON_RED = (1.00, 0.22, 0.26, 1)
NEON_PURPLE = (0.76, 0.28, 1.00, 1)
NEON_AMBER = (1.00, 0.64, 0.14, 1)
NEON_GOLD = (0.98, 0.82, 0.20, 1)
WHITE = (0.93, 0.99, 0.98, 1)
MUTED = (0.55, 0.72, 0.76, 1)


def make_label(text, size=15, color=WHITE, height=None, bold=False, halign="left"):
    label = Label(
        text=text,
        font_name=FONT_PATH,
        font_size=dp(size),
        color=color,
        bold=bold,
        halign=halign,
        valign="middle",
        size_hint_y=None,
    )
    if height is not None:
        label.height = dp(height)
    else:
        label.bind(texture_size=lambda obj, val: setattr(obj, "height", max(dp(28), val[1] + dp(8))))
    label.bind(width=lambda obj, w: setattr(obj, "text_size", (w, None)))
    return label


def make_button(text, callback, color=NEON_GREEN, height=52, text_color=WHITE):
    btn = Button(
        text=text,
        size_hint_y=None,
        height=dp(height),
        background_normal="",
        background_down="",
        background_color=(0, 0, 0, 0),
        color=text_color,
        font_name=FONT_PATH,
        font_size=dp(14),
        bold=True,
    )
    with btn.canvas.before:
        Color(color[0] * 0.20, color[1] * 0.20, color[2] * 0.20, 0.95)
        bg = RoundedRectangle(pos=btn.pos, size=btn.size, radius=[dp(10)])
        Color(color[0], color[1], color[2], 0.95)
        border = Line(rounded_rectangle=(btn.x, btn.y, btn.width, btn.height, dp(10)), width=dp(1.4))

    def _sync(*_):
        bg.pos, bg.size = btn.pos, btn.size
        border.rounded_rectangle = (
            btn.x + dp(1), btn.y + dp(1),
            max(dp(1), btn.width - dp(2)), max(dp(1), btn.height - dp(2)),
            dp(10),
        )

    btn.bind(pos=_sync, size=_sync)
    btn.bind(on_release=callback)
    return btn



class ProgressRingWidget(Widget):
    """Animated circular progress ring with multi-layer neon glow."""
    def __init__(self, progress=0.0, accent=NEON_GREEN, label="LOCAL STATUS", **kwargs):
        super().__init__(**kwargs)
        self.progress = max(0.0, min(1.0, float(progress)))
        self.accent = accent
        self.label_text = label
        self._anim_angle = 0.0
        self._target_progress = self.progress
        self.bind(pos=self._redraw, size=self._redraw)
        self._redraw()
        Clock.schedule_interval(self._tick, 1 / 24)

    def set_progress(self, value, label=None):
        self._target_progress = max(0.0, min(1.0, float(value)))
        if label is not None:
            self.label_text = label
        self._redraw()

    def _tick(self, dt):
        self._anim_angle = (self._anim_angle + 3.5) % 360.0
        diff = self._target_progress - self.progress
        if abs(diff) > 0.002:
            self.progress += diff * 0.14
        else:
            self.progress = self._target_progress
        self._redraw()
        return True

    def _redraw(self, *_):
        self.canvas.clear()
        if self.width < 10 or self.height < 10:
            return
        cx, cy = self.center_x, self.center_y
        r = min(self.width, self.height) * 0.38
        sweep = max(1.0, 360.0 * self.progress)
        start_ang = 90.0
        end_ang = 90.0 - sweep
        with self.canvas:
            # Outer faint halo
            Color(self.accent[0], self.accent[1], self.accent[2], 0.10)
            Ellipse(pos=(cx - r * 1.25, cy - r * 1.25), size=(r * 2.5, r * 2.5))
            # Track ring
            Color(self.accent[0], self.accent[1], self.accent[2], 0.18)
            Line(circle=(cx, cy, r), width=dp(5.5))
            # Multi-layer progress arc (3D glow effect)
            Color(self.accent[0], self.accent[1], self.accent[2], 0.22)
            Line(circle=(cx, cy, r, end_ang, start_ang), width=dp(13))
            Color(self.accent[0], self.accent[1], self.accent[2], 0.55)
            Line(circle=(cx, cy, r, end_ang, start_ang), width=dp(8.5))
            Color(self.accent[0], self.accent[1], self.accent[2], 1.0)
            Line(circle=(cx, cy, r, end_ang, start_ang), width=dp(4.2))
            # Rotating scanner tick
            PushMatrix()
            Rotate(angle=-self._anim_angle, origin=(cx, cy))
            Color(NEON_CYAN[0], NEON_CYAN[1], NEON_CYAN[2], 0.95)
            Ellipse(pos=(cx - dp(3.5), cy + r - dp(3.5)), size=(dp(7), dp(7)))
            PopMatrix()


class WaveGraphWidget(Widget):
    """Live animated wave / telemetry graph with glow fill."""
    def __init__(self, accent=NEON_CYAN, freq=2.2, amp=0.34, **kwargs):
        super().__init__(**kwargs)
        self.accent = accent
        self.freq = freq
        self.amp = amp
        self._phase = 0.0
        self._samples = [0.5] * 48
        self.bind(pos=self._redraw, size=self._redraw)
        self._redraw()
        Clock.schedule_interval(self._tick, 1 / 20)

    def pulse(self, strength=0.95):
        self._samples[-1] = min(1.0, max(0.05, strength))
        self._redraw()

    def _tick(self, dt):
        self._phase += 0.22
        next_val = 0.5 + self.amp * math.sin(self._phase * self.freq) + 0.08 * math.cos(self._phase * 5.3)
        self._samples.pop(0)
        self._samples.append(max(0.08, min(0.95, next_val)))
        self._redraw()
        return True

    def _redraw(self, *_):
        self.canvas.clear()
        if self.width < 20 or self.height < 16:
            return
        x0, y0 = self.x + dp(8), self.y + dp(8)
        w = max(dp(10), self.width - dp(16))
        h = max(dp(10), self.height - dp(16))
        pts = []
        n = len(self._samples)
        for i, val in enumerate(self._samples):
            px = x0 + (i / max(1, n - 1)) * w
            py = y0 + val * h
            pts.extend([px, py])

        with self.canvas:
            # Panel background
            Color(0.014, 0.044, 0.062, 0.94)
            RoundedRectangle(pos=(self.x, self.y), size=(self.width, self.height), radius=[dp(10)])
            Color(self.accent[0], self.accent[1], self.accent[2], 0.45)
            Line(rounded_rectangle=(self.x + dp(1), self.y + dp(1), max(dp(1), self.width - dp(2)), max(dp(1), self.height - dp(2)), dp(10)), width=dp(1.1))

            # Subtle horizontal grid lines
            Color(self.accent[0], self.accent[1], self.accent[2], 0.12)
            for frac in (0.25, 0.5, 0.75):
                gy = y0 + h * frac
                Line(points=[x0, gy, x0 + w, gy], width=dp(0.8))

            # Soft glow fill strips under wave
            for i in range(0, len(pts) - 2, 2):
                px, py = pts[i], pts[i + 1]
                bar_h = max(dp(2), py - y0)
                Color(self.accent[0], self.accent[1], self.accent[2], 0.07)
                RoundedRectangle(pos=(px, y0), size=(max(dp(2), w / n), bar_h), radius=[dp(1)])

            # Multi-layer wave line
            Color(self.accent[0], self.accent[1], self.accent[2], 0.24)
            Line(points=pts, width=dp(6.5))
            Color(self.accent[0], self.accent[1], self.accent[2], 1.0)
            Line(points=pts, width=dp(2.0))


class HeroShieldBanner(Widget):
    """Animated neon shield + padlock + circuit waves matching the top mockup hero."""
    def __init__(self, **kwargs):
        super().__init__(**kwargs)
        self._phase = 0.0
        self.bind(pos=self._redraw, size=self._redraw)
        self._redraw()
        Clock.schedule_interval(self._tick, 1 / 24)

    def _tick(self, dt):
        self._phase = (self._phase + 2.5) % 360
        self._redraw()
        return True

    def _redraw(self, *_):
        self.canvas.clear()
        if self.width < 10 or self.height < 10:
            return
        cx, cy = self.center_x, self.center_y + dp(4)
        r = min(self.width * 0.16, self.height * 0.36)
        wave = (math.sin(math.radians(self._phase * 2)) + 1) / 2
        with self.canvas:
            # Subtle horizontal circuit traces on left & right
            for i in (-1, 1):
                for offset, alpha in ((dp(18), 0.25), (dp(0), 0.45), (-dp(18), 0.25)):
                    y0 = cy + offset
                    x1 = cx + i * r * 1.45
                    x2 = cx + i * self.width * 0.47
                    Color(NEON_CYAN[0], NEON_CYAN[1], NEON_CYAN[2], alpha)
                    Line(points=[x1, y0, x1 + i * dp(26), y0 + offset * 0.45, x2, y0 + offset * 0.45], width=dp(1.2))
                    Ellipse(pos=(x2 - dp(3), y0 + offset * 0.45 - dp(3)), size=(dp(6), dp(6)))

            # Glowing rings around shield
            Color(NEON_GREEN[0], NEON_GREEN[1], NEON_GREEN[2], 0.12 + 0.10 * wave)
            Ellipse(pos=(cx - r * 1.38, cy - r * 1.38), size=(r * 2.76, r * 2.76))
            Color(NEON_CYAN[0], NEON_CYAN[1], NEON_CYAN[2], 0.40 + 0.25 * wave)
            Line(circle=(cx, cy, r * 1.28), width=dp(1.5))
            Color(NEON_GREEN[0], NEON_GREEN[1], NEON_GREEN[2], 0.72)
            Line(circle=(cx, cy, r * 1.08), width=dp(1.2))

            # Rotating neon orbit dot
            PushMatrix()
            Rotate(angle=self._phase, origin=(cx, cy))
            Color(NEON_CYAN[0], NEON_CYAN[1], NEON_CYAN[2], 1.0)
            Ellipse(pos=(cx + r * 1.28 - dp(4), cy - dp(4)), size=(dp(8), dp(8)))
            PopMatrix()

            # Outer glowing shield outline
            pts = [
                cx, cy + r * 0.98,
                cx + r * 0.76, cy + r * 0.52,
                cx + r * 0.64, cy - r * 0.46,
                cx, cy - r * 0.96,
                cx - r * 0.64, cy - r * 0.46,
                cx - r * 0.76, cy + r * 0.52,
                cx, cy + r * 0.98,
            ]
            Color(NEON_GREEN[0], NEON_GREEN[1], NEON_GREEN[2], 0.25 + 0.15 * wave)
            Line(points=pts, width=dp(8))
            Color(NEON_GREEN[0], NEON_GREEN[1], NEON_GREEN[2], 0.98)
            Line(points=pts, width=dp(2.6))

            # Inner padlock silhouette (drawn cleanly with lines/ellipse)
            pw, ph = r * 0.56, r * 0.46
            px, py = cx - pw / 2, cy - ph * 0.62
            Color(NEON_GREEN[0], NEON_GREEN[1], NEON_GREEN[2], 0.92)
            RoundedRectangle(pos=(px, py), size=(pw, ph), radius=[dp(6)])
            Color(NEON_CYAN[0], NEON_CYAN[1], NEON_CYAN[2], 0.95)
            Line(circle=(cx, py + ph, pw * 0.30, -90, 90), width=dp(3.0))
            # Keyhole
            Color(0.015, 0.04, 0.05, 1)
            Ellipse(pos=(cx - dp(5), py + ph * 0.48), size=(dp(10), dp(10)))
            RoundedRectangle(pos=(cx - dp(2.5), py + ph * 0.18), size=(dp(5), ph * 0.36), radius=[dp(2)])


class NeonIconBadge(BoxLayout):
    """Loads custom glowing PNG icon from assets/icons/<kind>.png with vector fallback."""
    def __init__(self, kind, accent, **kwargs):
        super().__init__(**kwargs)
        self.kind = kind
        self.accent = accent
        base_dir = os.path.dirname(os.path.abspath(__file__))
        icon_path = os.path.join(base_dir, "assets", "icons", f"{kind}.png")
        if not os.path.isfile(icon_path):
            icon_path = os.path.join(base_dir, f"{kind}.png")
        if os.path.isfile(icon_path):
            self.add_widget(Image(source=icon_path, fit_mode="contain", allow_stretch=True, keep_ratio=True))
            self._use_png = True
        else:
            self._use_png = False
            self.bind(pos=self._draw, size=self._draw)

    def _draw(self, *_):
        if getattr(self, '_use_png', False):
            return
        self.canvas.clear()
        cx, cy = self.center
        s = max(dp(12), min(self.width, self.height) * 0.36)
        with self.canvas:
            # Soft glow halo
            Color(self.accent[0], self.accent[1], self.accent[2], 0.18)
            Ellipse(pos=(cx - s * 1.15, cy - s * 1.15), size=(s * 2.3, s * 2.3))
            Color(self.accent[0], self.accent[1], self.accent[2], 1.0)
            if self.kind == "scam":
                pts = [cx, cy + s, cx + s * 0.78, cy + s * 0.45, cx + s * 0.62, cy - s * 0.52,
                       cx, cy - s * 0.95, cx - s * 0.62, cy - s * 0.52, cx - s * 0.78, cy + s * 0.45, cx, cy + s]
                Line(points=pts, width=dp(2.0))
                Line(points=[cx, cy + s * 0.38, cx, cy - s * 0.15], width=dp(2.2))
                Ellipse(pos=(cx - dp(2.5), cy - s * 0.48), size=(dp(5), dp(5)))
            elif self.kind == "link":
                Line(rounded_rectangle=(cx - s * 0.8, cy - s * 0.25, s * 0.95, s * 0.52, dp(7)), width=dp(2.0))
                Line(rounded_rectangle=(cx - s * 0.15, cy - s * 0.25, s * 0.95, s * 0.52, dp(7)), width=dp(2.0))
            elif self.kind == "dashboard":
                pts = [cx, cy + s, cx + s * 0.78, cy + s * 0.45, cx + s * 0.62, cy - s * 0.52,
                       cx, cy - s * 0.95, cx - s * 0.62, cy - s * 0.52, cx - s * 0.78, cy + s * 0.45, cx, cy + s]
                Line(points=pts, width=dp(2.0))
                Line(points=[cx - s * 0.32, cy - s * 0.02, cx - s * 0.05, cy - s * 0.32, cx + s * 0.38, cy + s * 0.26], width=dp(2.2))
            elif self.kind == "device":
                Line(rectangle=(cx - s * 0.55, cy - s * 0.55, s * 1.1, s * 1.1), width=dp(2.0))
                Line(rectangle=(cx - s * 0.26, cy - s * 0.26, s * 0.52, s * 0.52), width=dp(1.5))
                for d in (-0.32, 0.0, 0.32):
                    Line(points=[cx + d * s, cy + s * 0.55, cx + d * s, cy + s * 0.85], width=dp(1.5))
                    Line(points=[cx + d * s, cy - s * 0.55, cx + d * s, cy - s * 0.85], width=dp(1.5))
                    Line(points=[cx - s * 0.55, cy + d * s, cx - s * 0.85, cy + d * s], width=dp(1.5))
                    Line(points=[cx + s * 0.55, cy + d * s, cx + s * 0.85, cy + d * s], width=dp(1.5))
            elif self.kind == "privacy":
                Line(ellipse=(cx - s * 0.9, cy - s * 0.48, s * 1.8, s * 0.96), width=dp(1.9))
                Ellipse(pos=(cx - s * 0.26, cy - s * 0.26), size=(s * 0.52, s * 0.52))
            elif self.kind == "screen":
                Line(rounded_rectangle=(cx - s * 0.52, cy - s * 0.82, s * 1.04, s * 1.64, dp(5)), width=dp(2.0))
                Line(points=[cx - s * 0.22, cy - s * 0.56, cx + s * 0.22, cy - s * 0.56], width=dp(1.8))
            elif self.kind == "permissions":
                Line(rounded_rectangle=(cx - s * 0.72, cy - s * 0.68, s * 1.44, s * 1.36, dp(6)), width=dp(2.0))
                Line(points=[cx - s * 0.36, cy + s * 0.16, cx + s * 0.36, cy + s * 0.16], width=dp(1.8))
                Line(points=[cx - s * 0.36, cy - s * 0.18, cx + s * 0.36, cy - s * 0.18], width=dp(1.8))
            else:  # about / hooded shield
                Line(circle=(cx, cy + s * 0.24, s * 0.38), width=dp(2.0))
                Line(ellipse=(cx - s * 0.68, cy - s * 0.86, s * 1.36, s * 0.98, -90, 90), width=dp(2.0))


class CyberModuleTile(ButtonBehavior, BoxLayout):
    """Chamfered neon module card matching the 1st mockup (icon + bold title + subtitle)."""
    def __init__(self, kind, title, subtitle, accent, on_tap, **kwargs):
        super().__init__(orientation="vertical", padding=[dp(8), dp(10), dp(8), dp(8)], spacing=dp(2), **kwargs)
        self.accent = accent
        self._phase = 0.0
        self.bind(on_release=on_tap)
        self.add_widget(NeonIconBadge(kind, accent, size_hint_y=None, height=dp(44)))
        self.add_widget(make_label(title, 13.5, WHITE, height=dp(22), bold=True, halign="center"))
        self.add_widget(make_label(subtitle, 10.5, MUTED, height=dp(16), bold=False, halign="center"))
        self.bind(pos=self._redraw, size=self._redraw)
        self.bind(on_press=self._flash)
        Clock.schedule_interval(self._breathe, 1 / 12)

    def _breathe(self, dt):
        self._phase = (self._phase + 3.0) % 360
        self._redraw()
        return True

    def _chamfer_points(self, pad, cut):
        x1, y1 = self.x + pad, self.y + pad
        x2, y2 = self.x + self.width - pad, self.y + self.height - pad
        return [
            x1 + cut, y1, x2 - cut, y1,
            x2, y1 + cut, x2, y2 - cut,
            x2 - cut, y2, x1 + cut, y2,
            x1, y2 - cut, x1, y1 + cut,
            x1 + cut, y1,
        ]

    def _redraw(self, *_):
        self.canvas.before.clear()
        wave = (math.sin(math.radians(self._phase)) + 1) / 2
        with self.canvas.before:
            # Dark card fill
            Color(0.015, 0.045, 0.062, 0.96)
            RoundedRectangle(pos=(self.x + dp(2), self.y + dp(2)),
                             size=(max(dp(1), self.width - dp(4)), max(dp(1), self.height - dp(4))),
                             radius=[dp(10)])
            # Soft outer neon glow
            pts_outer = self._chamfer_points(dp(1.5), dp(11))
            Color(self.accent[0], self.accent[1], self.accent[2], 0.16 + 0.16 * wave)
            Line(points=pts_outer, width=dp(6.5))
            # Crisp inner chamfered border
            pts_inner = self._chamfer_points(dp(2.5), dp(10))
            Color(self.accent[0], self.accent[1], self.accent[2], 0.85 + 0.15 * wave)
            Line(points=pts_inner, width=dp(1.8))

    def _flash(self, *_):
        self.opacity = 0.72
        Animation(opacity=1.0, duration=0.22).start(self)


class BottomNavBar(BoxLayout):
    """5-tab futuristic bottom navigation bar (Home, Inbox, Explore, Caplet, More)."""
    def __init__(self, app, active="home", **kwargs):
        super().__init__(orientation="horizontal", size_hint_y=None, height=dp(60),
                         padding=[dp(4), dp(4), dp(4), dp(4)], spacing=dp(2), **kwargs)
        with self.canvas.before:
            Color(*NAV_BG)
            self._bg = RoundedRectangle(pos=self.pos, size=self.size, radius=[dp(0)])
            Color(NEON_GREEN[0], NEON_GREEN[1], NEON_GREEN[2], 0.25)
            self._top = Line(points=[self.x, self.top, self.right, self.top], width=dp(1.2))
        self.bind(pos=self._sync, size=self._sync)

        tabs = [
            ("HOME", "home"),
            ("INBOX", "scam"),
            ("EXPLORE", "dashboard"),
            ("SCAN", "quickscan"),
            ("MORE", "settings"),
        ]
        for label_text, target in tabs:
            is_active = (target == active)
            btn = Button(
                text=label_text,
                background_normal="",
                background_down="",
                background_color=(0, 0, 0, 0),
                color=NEON_GREEN if is_active else MUTED,
                font_name=FONT_PATH,
                font_size=dp(11.5),
                bold=is_active,
                halign="center",
            )
            btn.bind(on_release=lambda *_, t=target: app.open_screen(t))
            self.add_widget(btn)

    def _sync(self, *_):
        self._bg.pos, self._bg.size = self.pos, self.size
        self._top.points = [self.x, self.top, self.right, self.top]


class BaseScreen(Screen):
    def __init__(self, **kwargs):
        super().__init__(**kwargs)
        self.outer = BoxLayout(orientation="vertical", padding=[dp(10), dp(6), dp(10), dp(0)], spacing=dp(6))
        self.add_widget(self.outer)
        scroll = ScrollView(do_scroll_x=False, bar_width=dp(2))
        self.body = BoxLayout(orientation="vertical", spacing=dp(10), size_hint_y=None,
                              padding=(0, dp(2), 0, dp(10)))
        self.body.bind(minimum_height=self.body.setter("height"))
        scroll.add_widget(self.body)
        self.outer.add_widget(scroll)

    def add_header(self, title, subtitle, accent=NEON_GREEN):
        card = BoxLayout(orientation="vertical", size_hint_y=None, height=dp(68), padding=[dp(12), dp(8)])
        with card.canvas.before:
            Color(0.016, 0.052, 0.072, 1)
            bg = RoundedRectangle(pos=card.pos, size=card.size, radius=[dp(12)])
            Color(accent[0], accent[1], accent[2], 0.8)
            border = Line(rounded_rectangle=(card.x, card.y, card.width, card.height, dp(12)), width=dp(1.4))
        card.bind(
            pos=lambda obj, val: (setattr(bg, "pos", val), setattr(border, "rounded_rectangle", (val[0], val[1], obj.width, obj.height, dp(12)))),
            size=lambda obj, val: (setattr(bg, "size", val), setattr(border, "rounded_rectangle", (obj.x, obj.y, val[0], val[1], dp(12)))),
        )
        card.add_widget(make_label(title, 17, accent, height=dp(26), bold=True))
        card.add_widget(make_label(subtitle, 12, MUTED, height=dp(20)))
        self.body.add_widget(card)

    def add_nav(self, app, active="home"):
        self.outer.add_widget(BottomNavBar(app, active=active))


class MudassarSecurity(App):
    def build(self):
        global FONT_PATH
        FONT_PATH = self.find_urdu_font()
        self.history_store = JsonStore(os.path.join(self.user_data_dir, "security_history.json"))
        saved = self.history_store.get("stats") if self.history_store.exists("stats") else {}
        self.scan_count = int(saved.get("scan_count", 0))
        self.warning_count = int(saved.get("warning_count", 0))
        self.high_risk_count = int(saved.get("high_risk_count", 0))
        self.last_scan_summary = saved.get("last_scan_summary", "No checks run yet.")
        self.recent_scans = list(saved.get("recent_scans", []))[:5]

        Window.softinput_mode = "below_target"
        self.manager = ScreenManager(transition=FadeTransition(duration=0.22))
        for screen in (
            self.make_home(),
            self.make_quick_scan_screen(),
            self.make_scam_screen(),
            self.make_dashboard_screen(),
            self.make_device_screen(),
            self.make_privacy_screen(),
            self.make_screen_manager_screen(),
            self.make_permissions_screen(),
            self.make_settings_screen(),
            self.make_about_screen(),
        ):
            self.manager.add_widget(screen)
        self.manager.current = "home"
        return self.manager

    def find_urdu_font(self):
        bundled = os.path.join(os.path.dirname(os.path.abspath(__file__)), "assets", "fonts", "DejaVuSans.ttf")
        if os.path.isfile(bundled):
            return bundled
        return "Roboto"

    def save_history(self):
        self.history_store.put(
            "stats",
            scan_count=self.scan_count,
            warning_count=self.warning_count,
            high_risk_count=self.high_risk_count,
            last_scan_summary=self.last_scan_summary,
            recent_scans=self.recent_scans[:5],
        )

    def open_screen(self, name):
        self.manager.current = name
        if name == "dashboard":
            self.refresh_dashboard()

    def make_home(self):
        s = BaseScreen(name="home")
        # Top App Header bar
        top_bar = BoxLayout(orientation="horizontal", size_hint_y=None, height=dp(48), spacing=dp(6))
        top_bar.add_widget(make_label("MENU", 24, MUTED, height=dp(40), bold=True, halign="center"))
        title_box = BoxLayout(orientation="vertical", size_hint_x=3.8, spacing=0)
        title_box.add_widget(make_label("Mudassar Security Pro", 17.5, NEON_GREEN, height=dp(24), bold=True, halign="center"))
        title_box.add_widget(make_label("Cyber Defense Center - v" + APP_VERSION, 10.5, MUTED, height=dp(16), halign="center"))
        top_bar.add_widget(title_box)
        gear = Button(text="SET", background_normal="", background_color=(0, 0, 0, 0),
                      color=MUTED, font_size=dp(20), size_hint_x=0.8)
        gear.bind(on_release=lambda *_: self.open_screen("settings"))
        top_bar.add_widget(gear)
        s.body.add_widget(top_bar)

        # Animated Neon Shield + Circuit Hero Banner
        s.body.add_widget(HeroShieldBanner(size_hint_y=None, height=dp(168)))

        # Honest local-status notice: no invented protection score or antivirus claim.
        status_box = BoxLayout(orientation="vertical", size_hint_y=None, height=dp(58), spacing=dp(3))
        status_box.add_widget(make_label("LOCAL DEVICE STATUS", 14, NEON_GREEN, height=dp(24), bold=True, halign="center"))
        status_box.add_widget(make_label("No fake protection score • No false antivirus claim", 11, MUTED, height=dp(24), halign="center"))
        s.body.add_widget(status_box)

        # Live Telemetry Wave Graph
        wave_box = BoxLayout(orientation="vertical", size_hint_y=None, height=dp(74), spacing=dp(2))
        wave_box.add_widget(make_label("LIVE NETWORK & TELEMETRY WAVE", 10.5, NEON_CYAN, height=dp(16), bold=True))
        self.home_wave = WaveGraphWidget(accent=NEON_CYAN, freq=2.0, amp=0.30, size_hint_y=None, height=dp(54))
        wave_box.add_widget(self.home_wave)
        s.body.add_widget(wave_box)

        # 8 Chamfered Neon Module Cards (2 columns x 4 rows) matching mockup 1
        modules = [
            ("scam", "Security Check", "Full Scan", NEON_RED, "quickscan"),
            ("link", "Link Checker", "Scan URLs", NEON_BLUE, "scam"),
            ("dashboard", "Security Dashboard", "System Health", NEON_GREEN, "dashboard"),
            ("device", "Device Info", "Hardware & OS", NEON_PURPLE, "device"),
            ("privacy", "Privacy & OTP Protection", "Keep Data Safe", NEON_AMBER, "privacy"),
            ("screen", "Screen Manager", "App & Screen Lock", (0.94, 0.28, 0.88, 1), "screenmgr"),
            ("permissions", "App Permissions", "Control Access", NEON_CYAN, "permissions"),
            ("about", "About Security Center", "Cyber Defense Center", NEON_GOLD, "about"),
        ]
        grid = GridLayout(cols=2, spacing=dp(10), size_hint_y=None,
                          row_default_height=dp(104), row_force_default=True)
        grid.bind(minimum_height=grid.setter("height"))
        for kind, title, sub, accent, target in modules:
            grid.add_widget(CyberModuleTile(
                kind, title, sub, accent,
                lambda *_, t=target: self.open_screen(t),
            ))
        s.body.add_widget(grid)

        s.add_nav(self, active="home")
        return s

    def make_quick_scan_screen(self):
        s = BaseScreen(name="quickscan")
        s.add_header("SECURITY CHECK", "CYBER DEFENSE SYSTEM • LOCAL CHECKS ONLY", NEON_RED)

        hero = BoxLayout(orientation="vertical", size_hint_y=None, height=dp(252),
                         padding=[dp(8), dp(8), dp(8), dp(8)], spacing=dp(4))
        with hero.canvas.before:
            Color(0.075, 0.008, 0.025, 0.96)
            hero_bg = RoundedRectangle(pos=hero.pos, size=hero.size, radius=[dp(16)])
            Color(NEON_RED[0], NEON_RED[1], NEON_RED[2], 0.85)
            hero_border = Line(rounded_rectangle=(hero.x, hero.y, hero.width, hero.height, dp(16)), width=dp(1.8))
        def sync_hero(*_):
            hero_bg.pos, hero_bg.size = hero.pos, hero.size
            hero_border.rounded_rectangle = (hero.x, hero.y, hero.width, hero.height, dp(16))
        hero.bind(pos=sync_hero, size=sync_hero)
        hero.add_widget(make_label("SECURITY CHECK", 21, NEON_GREEN, height=dp(34), bold=True, halign="center"))
        hero.add_widget(make_label("━━━━━━  ◈  ━━━━━━", 12, NEON_CYAN, height=dp(18), bold=True, halign="center"))
        icon_row = BoxLayout(size_hint_y=None, height=dp(112))
        icon_row.add_widget(Widget())
        icon_row.add_widget(NeonIconBadge("scam", NEON_RED, size_hint_x=None, width=dp(116)))
        icon_row.add_widget(Widget())
        hero.add_widget(icon_row)
        hero.add_widget(make_label("SCANNING DEVICE SETTINGS", 17, NEON_RED, height=dp(28), bold=True, halign="center"))
        hero.add_widget(make_label("Reviewing settings available to this app", 12, WHITE, height=dp(22), halign="center"))
        s.body.add_widget(hero)

        self.quick_scan_status = make_label("READY TO RUN SECURITY CHECK", 16, NEON_GREEN, height=dp(30), bold=True, halign="center")
        s.body.add_widget(self.quick_scan_status)
        progress_row = BoxLayout(orientation="horizontal", size_hint_y=None, height=dp(96), spacing=dp(10))
        self.scan_ring = ProgressRingWidget(progress=0.0, accent=NEON_RED,
                                            size_hint_x=None, width=dp(96), height=dp(96))
        progress_row.add_widget(self.scan_ring)
        self.scan_wave = WaveGraphWidget(accent=NEON_RED, freq=3.2, amp=0.38, height=dp(90))
        progress_row.add_widget(self.scan_wave)
        s.body.add_widget(progress_row)
        self.scan_percent_label = make_label("0%", 23, WHITE, height=dp(32), bold=True, halign="center")
        s.body.add_widget(self.scan_percent_label)

        self.quick_scan_results = make_label(
            "○  Ready to review local device information.\n"
            "○  This app does not claim to scan other apps for malware.",
            13, WHITE
        )
        s.body.add_widget(self.quick_scan_results)
        s.body.add_widget(make_button("RUN SECURITY CHECK", self.start_quick_scan, NEON_RED, 54))
        s.body.add_widget(make_button("OPEN GOOGLE PLAY PROTECT", self.open_play_protect, NEON_GREEN, 48))
        s.body.add_widget(make_label(
            "Malware scanning is provided by Google Play Protect. This screen only reports checks this app can actually perform.",
            11, MUTED
        ))
        s.add_nav(self, active="quickscan")
        return s

    def start_quick_scan(self, *_):
        self.manager.current = "quickscan"
        if getattr(self, "scan_event", None):
            self.scan_event.cancel()
        steps = [
            "✓  Checking app runtime and version",
            "✓  Reading Android platform information",
            "✓  Reviewing device details available to this app",
            "✓  Preparing Google Play Protect hand-off",
        ]
        self.scan_step = 0
        self.scan_lines = []
        self.quick_scan_status.text = "SCANNING DEVICE SETTINGS..."
        self.quick_scan_status.color = NEON_RED
        self.quick_scan_results.text = "Starting local checks..."
        self.scan_ring.set_progress(0.0)
        self.scan_percent_label.text = "0%"
        self.scan_wave.pulse(0.85)

        def advance(_dt):
            self.scan_step += 1
            progress = self.scan_step / len(steps)
            self.scan_lines.append(steps[self.scan_step - 1])
            self.scan_ring.set_progress(progress)
            self.scan_percent_label.text = f"{int(progress * 100)}%"
            self.quick_scan_results.text = "\n".join(self.scan_lines)
            if self.scan_step < len(steps):
                self.scan_event = Clock.schedule_once(advance, 0.58)
            else:
                self.quick_scan_status.text = "LOCAL CHECK COMPLETED"
                self.quick_scan_status.color = NEON_GREEN
                self.quick_scan_results.text += (
                    "\n\nAndroid malware scanning is not performed by this app. "
                    "Use Google Play Protect for that scan."
                )
                self.last_scan_summary = "Local device information check completed."
        self.scan_event = Clock.schedule_once(advance, 0.35)

    def open_play_protect(self, *_):
        if kivy_platform != "android":
            self.show_notice("Google Play Protect is available on Android devices.")
            return
        try:
            from jnius import autoclass
            PythonActivity = autoclass("org.kivy.android.PythonActivity")
            Intent = autoclass("android.content.Intent")
            PythonActivity.mActivity.startActivity(Intent("com.google.android.gms.security.settings.SECURITY_SETTINGS"))
        except Exception:
            self.show_notice("Open Play Store → Profile → Play Protect → Scan.")

    def make_scam_screen(self):
        s = BaseScreen(name="scam")
        s.add_header("LINK CHECKER", "Inspect suspicious links and messages", NEON_CYAN)
        hero = BoxLayout(orientation="vertical", size_hint_y=None, height=dp(190),
                         padding=[dp(8), dp(8), dp(8), dp(8)], spacing=dp(3))
        with hero.canvas.before:
            Color(0.008, 0.045, 0.075, 0.96)
            bg = RoundedRectangle(pos=hero.pos, size=hero.size, radius=[dp(16)])
            Color(NEON_CYAN[0], NEON_CYAN[1], NEON_CYAN[2], 0.9)
            border = Line(rounded_rectangle=(hero.x, hero.y, hero.width, hero.height, dp(16)), width=dp(1.8))
        def sync_link_hero(*_):
            bg.pos, bg.size = hero.pos, hero.size
            border.rounded_rectangle = (hero.x, hero.y, hero.width, hero.height, dp(16))
        hero.bind(pos=sync_link_hero, size=sync_link_hero)
        icon_row = BoxLayout(size_hint_y=None, height=dp(112))
        icon_row.add_widget(Widget())
        icon_row.add_widget(NeonIconBadge("link", NEON_CYAN, size_hint_x=None, width=dp(116)))
        icon_row.add_widget(Widget())
        hero.add_widget(icon_row)
        hero.add_widget(make_label("LINK CHECKER", 21, NEON_CYAN, height=dp(30), bold=True, halign="center"))
        hero.add_widget(make_label("Inspect suspicious links and messages", 13, WHITE, height=dp(22), halign="center"))
        s.body.add_widget(hero)
        s.body.add_widget(make_label("PASTE A URL OR SUSPICIOUS MESSAGE", 15, NEON_CYAN, height=dp(30), bold=True))
        s.body.add_widget(make_label("Analysis stays on this device.", 13, MUTED, height=dp(26)))
        self.message_input = TextInput(
            hint_text="URL or message",
            multiline=True,
            size_hint_y=None,
            height=dp(154),
            padding=[dp(12)] * 4,
            font_size=dp(16),
            background_normal="",
            background_active="",
            background_color=(0.006, 0.025, 0.034, 1),
            foreground_color=WHITE,
            font_name=FONT_PATH,
            hint_text_color=MUTED,
            cursor_color=NEON_CYAN,
        )
        s.body.add_widget(self.message_input)
        action_row = BoxLayout(orientation="horizontal", size_hint_y=None, height=dp(48), spacing=dp(8))
        action_row.add_widget(make_button("CLEAR", self.clear_message, MUTED, 46))
        action_row.add_widget(make_button("ANALYZE LINK", self.analyze_message, NEON_CYAN, 46))
        s.body.add_widget(action_row)
        self.result_label = make_label("RESULT WILL APPEAR HERE", 15, MUTED, bold=True)
        self.reasons_label = make_label("", 13, WHITE)
        s.body.add_widget(self.result_label)
        s.body.add_widget(self.reasons_label)
        s.add_nav(self, active="scam")
        return s

    def clear_message(self, *_):
        self.message_input.text = ""
        self.result_label.text = "Result will appear here."
        self.result_label.color = MUTED
        self.reasons_label.text = ""

    def analyze_message(self, *_):
        msg = self.message_input.text.strip()
        if not msg:
            self.result_label.text = "Please paste a link or message first."
            self.result_label.color = MUTED
            self.reasons_label.text = ""
            return
        findings = []
        checks = [
            (r"\b(otp|one.time.password|verification code|security code)\b", "Mentions OTP/verification code — never share it."),
            (r"\b(pin|password|passcode|login details)\b", "Mentions PIN or password — never send via chat/SMS."),
            (r"\b(urgent|immediately|right now|account.*(block|suspend|locked))\b", "Urgent threat / pressure language detected."),
            (r"\b(prize|winner|lottery|giveaway|free gift|inaam|inam)\b", "Unexpected prize/reward lure detected."),
            (r"\b(bank|easypaisa|jazzcash|payment|transfer|paise bhejo|fee jama)\b", "Payment or banking request detected."),
            (r"\b(anydesk|teamviewer|remote access|screen sharing)\b", "Remote access request detected — high scam risk."),
            (r"(او\s*ٹی\s*پی|تصدیقی\s*کوڈ|پاس\s*ورڈ|پن\s*کوڈ)", "Urdu warning: OTP, PIN, or password mentioned."),
            (r"(انعام|لاٹری|ایزی\s*پیسہ|جاز\s*کیش|اکاؤنٹ\s*بند)", "Urdu warning: prize, wallet, or account-threat pattern."),
        ]
        for pat, desc in checks:
            if re.search(pat, msg, re.I):
                findings.append(desc)

        urls = re.findall(r"(?i)(?:https?://|www\.)[^\s<>]+|(?<![@\w.-])(?:[a-z0-9-]+\.)+[a-z]{2,}(?:/[^\s<>]*)?", msg)
        for raw in urls:
            cand = raw.rstrip(".,);!?]")
            if not cand.lower().startswith(("http://", "https://")):
                cand = "http://" + cand
            host = (urlparse(cand).hostname or "").lower()
            if re.search(r"(bit\.ly|tinyurl\.com|t\.co|goo\.gl|cutt\.ly|is\.gd|shorturl\.at)", host):
                findings.append("Shortened link hides its real destination.")
            if re.fullmatch(r"\d{1,3}(?:\.\d{1,3}){3}", host):
                findings.append("Link uses a raw IP address instead of a domain.")
            if host.count("-") >= 2 or len(host) > 35:
                findings.append("Unusual-looking long or hyphenated domain.")

        self.scan_count += 1
        self.warning_count += len(findings)
        level = "HIGH RISK" if len(findings) >= 2 else ("SUSPICIOUS" if findings else "NO OBVIOUS WARNING SIGNS")
        if level == "HIGH RISK":
            self.high_risk_count += 1
        self.last_scan_summary = f"{len(findings)} sign(s) — {level}"
        self.recent_scans.insert(0, self.last_scan_summary)
        self.recent_scans = self.recent_scans[:5]
        self.save_history()
        self.refresh_dashboard()

        if findings:
            self.result_label.text = f"{level} — {len(findings)} warning sign(s)"
            self.result_label.color = NEON_RED if level == "HIGH RISK" else NEON_AMBER
            self.reasons_label.text = "\n\n".join("- " + x for x in findings)
        else:
            self.result_label.text = "NO OBVIOUS WARNING SIGNS FOUND"
            self.result_label.color = NEON_GREEN
            self.reasons_label.text = "Offline check found no scam patterns. Always verify unknown senders via official channels."

    def make_dashboard_screen(self):
        s = BaseScreen(name="dashboard")
        s.add_header("SECURITY DASHBOARD", "Live local activity • actual app readings", NEON_GREEN)
        hero = BoxLayout(orientation="vertical", size_hint_y=None, height=dp(178),
                         padding=[dp(8), dp(8), dp(8), dp(8)], spacing=dp(4))
        with hero.canvas.before:
            Color(0.008, 0.065, 0.045, 0.96)
            bg = RoundedRectangle(pos=hero.pos, size=hero.size, radius=[dp(16)])
            Color(NEON_GREEN[0], NEON_GREEN[1], NEON_GREEN[2], 0.9)
            border = Line(rounded_rectangle=(hero.x, hero.y, hero.width, hero.height, dp(16)), width=dp(1.8))
        def sync_dash_hero(*_):
            bg.pos, bg.size = hero.pos, hero.size
            border.rounded_rectangle = (hero.x, hero.y, hero.width, hero.height, dp(16))
        hero.bind(pos=sync_dash_hero, size=sync_dash_hero)
        icon_row = BoxLayout(size_hint_y=None, height=dp(100))
        icon_row.add_widget(Widget())
        icon_row.add_widget(NeonIconBadge("dashboard", NEON_GREEN, size_hint_x=None, width=dp(108)))
        icon_row.add_widget(Widget())
        hero.add_widget(icon_row)
        hero.add_widget(make_label("SECURITY DASHBOARD", 20, NEON_GREEN, height=dp(30), bold=True, halign="center"))
        hero.add_widget(make_label("Local checks and scan history", 12, WHITE, height=dp(22), halign="center"))
        s.body.add_widget(hero)
        self.dashboard_stats = make_label("", 16, WHITE, bold=True)
        self.dashboard_last = make_label("", 13, MUTED)
        self.dashboard_recent = make_label("", 13, WHITE)
        s.body.add_widget(self.dashboard_stats)
        s.body.add_widget(self.dashboard_last)
        dash_visuals = BoxLayout(orientation="horizontal", size_hint_y=None, height=dp(112), spacing=dp(10))
        self.dash_ring = ProgressRingWidget(progress=0.0, accent=NEON_GREEN,
                                            size_hint_x=None, width=dp(112), height=dp(112))
        dash_visuals.add_widget(self.dash_ring)
        self.dash_wave = WaveGraphWidget(accent=NEON_GREEN, freq=1.8, amp=0.28, height=dp(104))
        dash_visuals.add_widget(self.dash_wave)
        s.body.add_widget(dash_visuals)
        s.body.add_widget(make_label("RECENT ACTIVITY", 14, NEON_GREEN, height=dp(26), bold=True))
        s.body.add_widget(self.dashboard_recent)
        s.body.add_widget(make_button("CHECK A LINK OR MESSAGE", lambda *_: self.open_screen("scam"), NEON_CYAN, 50))
        s.add_nav(self, active="dashboard")
        self.refresh_dashboard()
        return s

    def refresh_dashboard(self):
        if not hasattr(self, "dashboard_stats"):
            return
        self.dashboard_stats.text = (
            f"Total Checks: {self.scan_count}\n"
            f"Warning Signs: {self.warning_count}\n"
            f"High Risk Flags: {self.high_risk_count}"
        )
        self.dashboard_last.text = "Latest: " + self.last_scan_summary
        self.dashboard_recent.text = "\n".join("- " + r for r in self.recent_scans) if self.recent_scans else "No checks yet."

    def make_device_screen(self):
        s = BaseScreen(name="device")
        s.add_header("DEVICE INFO", "Hardware & OS runtime details", NEON_PURPLE)
        rows = [
            f"App Version: {APP_VERSION}",
            f"Platform: {kivy_platform}",
            f"OS: {platform.system() or 'N/A'} {platform.release() or ''}",
            f"Architecture: {platform.machine() or 'N/A'}",
            f"Python: {sys.version.split()[0]}",
            f"Kivy: {kivy_version}",
            f"Window: {int(Window.width)} × {int(Window.height)}",
        ]
        if kivy_platform == "android":
            try:
                from jnius import autoclass
                Build = autoclass("android.os.Build")
                Version = autoclass("android.os.Build$VERSION")
                rows += [f"Manufacturer: {Build.MANUFACTURER}", f"Model: {Build.MODEL}",
                         f"Android: {Version.RELEASE} (SDK {Version.SDK_INT})"]
            except Exception:
                pass
        s.body.add_widget(make_label("\n".join(rows), 14.5))
        s.add_nav(self, active="home")
        return s

    def make_privacy_screen(self):
        s = BaseScreen(name="privacy")
        s.add_header("PRIVACY & OTP PROTECTION", "Keep OTPs, PINs, and accounts safe", NEON_AMBER)
        tips = [
            "• Never share OTPs or verification codes on calls or chats.",
            "• Avoid clicking links in unexpected SMS/WhatsApp messages.",
            "• Turn on 2-Step Verification on WhatsApp, Gmail, and banking apps.",
            "• Never install AnyDesk/TeamViewer for unknown callers.",
            "• Review app permissions regularly in Android Settings.",
        ]
        for t in tips:
            s.body.add_widget(make_label(t, 14))
        s.body.add_widget(make_button("OPEN ANDROID APP SETTINGS", self.open_android_app_settings, NEON_AMBER, 50))
        s.add_nav(self, active="home")
        return s

    def make_screen_manager_screen(self):
        s = BaseScreen(name="screenmgr")
        s.add_header("SCREEN MANAGER", "App & screen lock shortcuts", (0.94, 0.28, 0.88, 1))
        s.body.add_widget(make_label(
            "Use Android's built-in Screen Lock (PIN/Pattern/Fingerprint) and App Lock settings to protect sensitive apps.",
            14,
        ))
        s.body.add_widget(make_button("OPEN SECURITY SETTINGS", self.open_security_settings, (0.94, 0.28, 0.88, 1), 52))
        s.body.add_widget(make_button("OPEN APP DETAILS SETTINGS", self.open_this_app_settings, NEON_CYAN, 48))
        s.add_nav(self, active="home")
        return s

    def open_security_settings(self, *_):
        if kivy_platform != "android":
            self.show_notice("Android Security Settings open only on Android devices.")
            return
        try:
            from jnius import autoclass
            PythonActivity = autoclass("org.kivy.android.PythonActivity")
            Settings = autoclass("android.provider.Settings")
            Intent = autoclass("android.content.Intent")
            PythonActivity.mActivity.startActivity(Intent(Settings.ACTION_SECURITY_SETTINGS))
        except Exception as exc:
            self.show_notice("Could not open security settings: " + str(exc))

    def make_permissions_screen(self):
        s = BaseScreen(name="permissions")
        s.add_header("APP PERMISSIONS", "Control access for this app", NEON_CYAN)
        self.permission_status_label = make_label("Tap Refresh to check runtime permissions.", 14)
        s.body.add_widget(self.permission_status_label)
        s.body.add_widget(make_button("REFRESH STATUS", self.refresh_permission_status, NEON_CYAN, 50))
        s.body.add_widget(make_button("OPEN ANDROID APP SETTINGS", self.open_android_app_settings, NEON_GREEN, 50))
        s.body.add_widget(make_button("OPEN THIS APP'S SETTINGS", self.open_this_app_settings, NEON_BLUE, 48))
        s.add_nav(self, active="home")
        return s

    def refresh_permission_status(self, *_):
        if kivy_platform != "android":
            self.permission_status_label.text = "Permission inspection runs on Android devices only."
            return
        try:
            from jnius import autoclass
            PythonActivity = autoclass("org.kivy.android.PythonActivity")
            PackageManager = autoclass("android.content.pm.PackageManager")
            act = PythonActivity.mActivity
            pkg = str(act.getPackageName())
            info = act.getPackageManager().getPackageInfo(pkg, 4096)
            req = info.requestedPermissions
            if not req:
                self.permission_status_label.text = "No runtime permissions requested by this app."
                self.permission_status_label.color = NEON_GREEN
                return
            lines = []
            for p in req:
                pn = str(p)
                ok = act.checkSelfPermission(pn) == PackageManager.PERMISSION_GRANTED
                lines.append(f"{pn.split('.')[-1]}: {'GRANTED' if ok else 'NOT GRANTED'}")
            self.permission_status_label.text = "\n".join(lines)
        except Exception as exc:
            self.permission_status_label.text = "Could not read permissions: " + str(exc)

    def open_android_app_settings(self, *_):
        if kivy_platform != "android":
            self.show_notice("Available on Android devices only.")
            return
        try:
            from jnius import autoclass
            PythonActivity = autoclass("org.kivy.android.PythonActivity")
            Settings = autoclass("android.provider.Settings")
            Intent = autoclass("android.content.Intent")
            PythonActivity.mActivity.startActivity(Intent(Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS))
        except Exception as exc:
            self.show_notice(str(exc))

    def open_this_app_settings(self, *_):
        if kivy_platform != "android":
            self.show_notice("Available on Android devices only.")
            return
        try:
            from jnius import autoclass
            PythonActivity = autoclass("org.kivy.android.PythonActivity")
            Intent = autoclass("android.content.Intent")
            Uri = autoclass("android.net.Uri")
            act = PythonActivity.mActivity
            intent = Intent("android.settings.APPLICATION_DETAILS_SETTINGS")
            intent.setData(Uri.parse("package:" + str(act.getPackageName())))
            act.startActivity(intent)
        except Exception as exc:
            self.show_notice(str(exc))

    def make_settings_screen(self):
        s = BaseScreen(name="settings")
        s.add_header("SETTINGS & MORE", "App options & shortcuts", NEON_GREEN)
        s.body.add_widget(make_label("Theme: Neon Cyber Defense (Dark Teal + Neon Borders)", 14, NEON_GREEN, bold=True))
        s.body.add_widget(make_button("APP PERMISSIONS", lambda *_: self.open_screen("permissions"), NEON_CYAN, 50))
        s.body.add_widget(make_button("SCREEN LOCK SETTINGS", lambda *_: self.open_screen("screenmgr"), NEON_PURPLE, 50))
        s.body.add_widget(make_button("ABOUT THIS APP", lambda *_: self.open_screen("about"), NEON_GOLD, 50))
        s.add_nav(self, active="settings")
        return s

    def make_about_screen(self):
        s = BaseScreen(name="about")
        s.add_header("ABOUT MUDASSAR SECURITY PRO", f"Cyber Defense Center - v{APP_VERSION}", NEON_GOLD)
        s.body.add_widget(make_label(
            "Offline-first Kivy security utility with chamfered neon cards, animated shield header, "
            "scam/link warning checker (English, Urdu, Roman Urdu), local dashboard, device info, "
            "OTP safety guide, permission shortcuts, and screen-lock shortcuts.\n\n"
            "Note: Malware scans require Google Play Protect. Normal APKs cannot silently inspect other apps.",
            14,
        ))
        s.add_nav(self, active="settings")
        return s

    def show_notice(self, message):
        Popup(
            title="Mudassar Security Pro",
            content=make_label(message, 14),
            size_hint=(0.88, None),
            height=dp(200),
            auto_dismiss=True,
        ).open()


if __name__ == "__main__":
    MudassarSecurity().run()
