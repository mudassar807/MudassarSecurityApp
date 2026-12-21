import re
import platform
import sys
from urllib.parse import urlparse

from kivy import __version__ as kivy_version
from kivy.app import App
from kivy.core.window import Window
from kivy.metrics import dp
from kivy.uix.boxlayout import BoxLayout
from kivy.uix.button import Button
from kivy.uix.label import Label
from kivy.uix.screenmanager import Screen, ScreenManager
from kivy.uix.scrollview import ScrollView
from kivy.uix.textinput import TextInput
from kivy.utils import platform as kivy_platform

Window.clearcolor = (0.025, 0.035, 0.075, 1)

PANEL = (0.055, 0.085, 0.14, 1)
TEAL = (0.05, 0.72, 0.68, 1)
BLUE = (0.12, 0.38, 0.78, 1)
WHITE = (0.93, 0.96, 1, 1)
MUTED = (0.68, 0.74, 0.84, 1)


def make_label(text, size=16, color=WHITE, height=None, bold=False):
    label = Label(
        text=text, font_size=dp(size), color=color, bold=bold,
        halign="left", valign="middle", size_hint_y=None,
    )
    if height:
        label.height = dp(height)
    label.bind(width=lambda obj, width: setattr(obj, "text_size", (width, None)))
    if not height:
        label.bind(texture_size=lambda obj, value: setattr(obj, "height", max(dp(42), value[1] + dp(12))))
    return label


def make_button(text, callback, color=BLUE, height=54):
    button = Button(
        text=text, size_hint_y=None, height=dp(height),
        background_normal="", background_down="", background_color=color,
        color=WHITE, font_size=dp(15), bold=True,
    )
    button.bind(on_release=callback)
    return button


class BaseScreen(Screen):
    def __init__(self, **kwargs):
        super().__init__(**kwargs)
        self.outer = BoxLayout(orientation="vertical", padding=dp(16), spacing=dp(12))
        self.add_widget(self.outer)

    def add_heading(self, title, subtitle=None):
        self.outer.add_widget(make_label(title, 23, TEAL, 42, True))
        if subtitle:
            self.outer.add_widget(make_label(subtitle, 14, MUTED))

    def add_back(self, app):
        self.outer.add_widget(make_button("←  BACK TO HOME", lambda *_: app.go_home(), PANEL, 48))


class MudassarSecurity(App):
    def build(self):
        self.scan_count = 0
        self.warning_count = 0
        self.last_scan_summary = "No messages checked yet."
        self.manager = ScreenManager()
        self.manager.add_widget(self.make_home())
        self.manager.add_widget(self.make_scam_screen())
        self.manager.add_widget(self.make_dashboard_screen())
        self.manager.add_widget(self.make_device_screen())
        self.manager.add_widget(self.make_privacy_screen())
        self.manager.add_widget(self.make_about_screen())
        return self.manager

    def go_home(self):
        self.manager.current = "home"

    def open_screen(self, name):
        self.manager.current = name

    def make_home(self):
        screen = BaseScreen(name="home")
        screen.add_heading("MUDASSAR SECURITY PRO", "Your personal security awareness assistant")
        scroll = ScrollView()
        content = BoxLayout(orientation="vertical", spacing=dp(12), size_hint_y=None)
        content.bind(minimum_height=content.setter("height"))
        content.add_widget(make_label(
            "Protect yourself from suspicious messages, fake links, and common online scams.",
            16, WHITE
        ))
        content.add_widget(make_button("SCAM MESSAGE CHECKER", lambda *_: self.open_screen("scam"), TEAL, 62))
        content.add_widget(make_button("SECURITY DASHBOARD", lambda *_: self.open_screen("dashboard")))
        content.add_widget(make_button("DEVICE INFORMATION", lambda *_: self.open_screen("device")))
        content.add_widget(make_button("PRIVACY PROTECTION", lambda *_: self.open_screen("privacy")))
        content.add_widget(make_button("ABOUT APP", lambda *_: self.open_screen("about")))
        content.add_widget(make_label(
            "Safety note: This app gives guidance based on warning signs. It cannot guarantee that a message or link is safe.",
            13, MUTED
        ))
        scroll.add_widget(content)
        screen.outer.add_widget(scroll)
        return screen

    def make_dashboard_screen(self):
        screen = BaseScreen(name="dashboard")
        screen.add_heading("SECURITY DASHBOARD", "Your activity summary on this device")
        self.dashboard_stats = make_label("", 17, WHITE)
        self.dashboard_last = make_label("", 14, MUTED)
        screen.outer.add_widget(self.dashboard_stats)
        screen.outer.add_widget(self.dashboard_last)
        screen.outer.add_widget(make_button(
            "OPEN SCAM MESSAGE CHECKER",
            lambda *_: self.open_screen("scam"), TEAL, 56
        ))
        screen.outer.add_widget(make_label(
            "A low warning count does not prove a message is genuine. Verify unexpected requests through official channels.",
            13, MUTED
        ))
        screen.add_back(self)
        self.refresh_dashboard()
        return screen

    def refresh_dashboard(self):
        if hasattr(self, "dashboard_stats"):
            self.dashboard_stats.text = (
                "Messages checked: " + str(self.scan_count) +
                "\nWarning signs found: " + str(self.warning_count)
            )
            self.dashboard_last.text = "Latest check: " + self.last_scan_summary

    def make_device_screen(self):
        screen = BaseScreen(name="device")
        screen.add_heading("DEVICE INFORMATION", "Basic technical details available to this app")
        details = (
            "Device platform: " + str(kivy_platform) +
            "\nOperating system: " + str(platform.system() or "Not reported") +
            "\nOS / kernel release: " + str(platform.release() or "Not reported") +
            "\nDevice architecture: " + str(platform.machine() or "Not reported") +
            "\nPython version: " + str(sys.version.split()[0]) +
            "\nKivy version: " + str(kivy_version) +
            "\nApp window size: " + str(int(Window.width)) + " x " + str(int(Window.height)) +
            "\n\nSome Android device details may not be exposed by the app runtime."
        )
        screen.outer.add_widget(make_label(details, 15, WHITE))
        screen.outer.add_widget(make_label(
            "This screen does not read contacts, messages, call logs, or personal files.",
            13, MUTED
        ))
        screen.add_back(self)
        return screen

    def make_privacy_screen(self):
        screen = BaseScreen(name="privacy")
        screen.add_heading("PRIVACY PROTECTION", "Practical steps to protect your accounts")
        tips = [
            ("OTP and verification codes", "Never share an OTP with callers, chat contacts, or anyone claiming to be support."),
            ("Passwords and PINs", "Use unique passwords. Never send passwords or PINs in messages."),
            ("Suspicious links", "Avoid unexpected links. Open the official app or type the known website address yourself."),
            ("Payments and prizes", "Verify fees, refunds, prize claims, and money requests independently before paying."),
            ("App permissions", "Review permissions in Android Settings and remove access an app does not need."),
            ("Account security", "Enable two-step verification where available and keep your phone and apps updated."),
            ("If you suspect a scam", "Stop replying, do not pay, save evidence, and contact your bank through its official channel."),
        ]
        for title, detail in tips:
            screen.outer.add_widget(make_label(title, 16, TEAL, 30, True))
            screen.outer.add_widget(make_label(detail, 14, WHITE))
        screen.outer.add_widget(make_label(
            "This is a guidance page; it does not automatically change device settings or secure accounts.",
            13, MUTED
        ))
        screen.add_back(self)
        return screen

    def make_about_screen(self):
        screen = BaseScreen(name="about")
        screen.add_heading("ABOUT MUDASSAR SECURITY PRO", "Version 1.1.0")
        about_text = (
            "MUDASSAR SECURITY PRO is an offline security-awareness app.\n\n"
            "Features in this version:\n"
            "• Scam and phishing warning-sign checker (English and Urdu-script patterns)\n"
            "• Local scan activity summary\n"
            "• Basic device and app runtime information\n"
            "• Privacy and account-safety guidance\n\n"
            "The checker does not use live threat intelligence, verify website reputation, "
            "or guarantee that a message or link is safe. Results may be incomplete or flag harmless messages.\n\n"
            "The checker does not upload message text."
        )
        screen.outer.add_widget(make_label(about_text, 14, WHITE))
        screen.add_back(self)
        return screen

    def make_scam_screen(self):
        screen = BaseScreen(name="scam")
        screen.add_heading(
            "SCAM & PHISHING CHECKER",
            "Paste a suspicious SMS, WhatsApp message, or email text below."
        )
        screen.outer.add_widget(make_label(
            "Do not paste real passwords, OTPs, PINs, or private account details.",
            13, MUTED
        ))
        self.message_input = TextInput(
            hint_text="Paste message here...", multiline=True, size_hint_y=None,
            height=dp(180), padding=[dp(12), dp(12), dp(12), dp(12)],
            font_size=dp(16), background_normal="", background_active="",
            background_color=(0.09, 0.12, 0.19, 1), foreground_color=WHITE,
            hint_text_color=MUTED, cursor_color=TEAL,
        )
        screen.outer.add_widget(self.message_input)
        screen.outer.add_widget(make_button("ANALYZE MESSAGE", self.analyze_message, TEAL, 58))
        self.result_label = make_label("Your result will appear here after analysis.", 15, MUTED)
        screen.outer.add_widget(self.result_label)
        scroll = ScrollView(size_hint=(1, 1))
        self.reasons_label = make_label("", 14, WHITE)
        scroll.add_widget(self.reasons_label)
        screen.outer.add_widget(scroll)
        screen.outer.add_widget(make_button("CLEAR MESSAGE", self.clear_message, PANEL, 46))
        screen.add_back(self)
        return screen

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

        lower = message.lower()
        findings = []
        checks = [
            (r"\b(otp|one.time.password|verification code|security code)\b", "The message mentions an OTP or verification code. Never share these codes."),
            (r"\b(pin|password|passcode|login details|account details)\b", "It asks about sensitive login information. Legitimate services should not ask you to send passwords or PINs in a message."),
            (r"\b(urgent|immediately|right now|within 24 hours|account.*(block|suspend|close))\b", "Urgent pressure or account-threat language can be used to rush people into scams."),
            (r"\b(prize|winner|won|lottery|giveaway|claim your reward|free gift)\b", "Unexpected prizes or rewards may be bait. Verify through the company's official app or website."),
            (r"\b(bank|wallet|easypaisa|jazzcash|payment|transfer)\b", "The message refers to banking, payments, or a wallet. Verify requests using the official service contact details."),
            (r"\b(click here|verify now|update your account|confirm your account)\b", "It urges you to click or verify an account. Avoid links in unexpected messages."),
            (r"\b(send money|pay fee|processing fee|refund|investment guaranteed)\b", "It mentions sending money, fees, refunds, or guaranteed returns. Check independently before paying."),
            (r"\b(police|federal|fbr|customs|courier|delivery)\b", "It uses an authority or delivery-related claim. Check directly with the official organization."),
        ]
        for pattern, explanation in checks:
            if re.search(pattern, lower):
                findings.append(explanation)

        urdu_checks = [
            (r"(otp|او\s*ٹی\s*پی|تصدیقی\s*کوڈ)", "اپنا OTP کسی کے ساتھ شیئر نہ کریں۔"),
            (r"(پن\s*کوڈ|پاس\s*ورڈ|خفیہ\s*کوڈ)", "اپنا PIN یا پاس ورڈ کسی کو نہ دیں۔"),
            (r"(فوراً|فوری|ابھی|آخری\s*موقع|اکاؤنٹ\s*(بند|بلاک|معطل))", "فوری کارروائی یا اکاؤنٹ بند ہونے کی دھمکی خطرے کی علامت ہے۔"),
            (r"(انعام|مبارک\s*باد|جیت\s*گئے|لاٹری|مفت\s*تحفہ)", "غیر متوقع انعام دھوکے کا لالچ ہو سکتا ہے۔"),
            (r"(بینک|ایزی\s*پیسہ|جاز\s*کیش|رقم|ادائیگی)", "بینک یا ادائیگی کی درخواست کی سرکاری ذریعے سے تصدیق کریں۔"),
            (r"(لنک\s*کھولیں|کلک\s*کریں|تصدیق\s*کریں|ویریفائی)", "غیر متوقع پیغام کے لنکس نہ کھولیں۔"),
            (r"(پیسے\s*بھیجیں|فیس\s*جمع|ریفنڈ|یقینی\s*منافع)", "رقم یا فیس مانگنا خطرے کی علامت ہو سکتا ہے۔"),
        ]
        for pattern, explanation in urdu_checks:
            if re.search(pattern, message, re.IGNORECASE):
                findings.append(explanation)

        urls = re.findall(r"https?://[^\s]+|www\.[^\s]+", message, flags=re.IGNORECASE)
        for raw_url in urls:
            cleaned = raw_url.rstrip(".,);!?]")
            candidate = cleaned if cleaned.lower().startswith(("http://", "https://")) else "http://" + cleaned
            try:
                host = urlparse(candidate).hostname or ""
            except Exception:
                host = ""
            if host:
                if re.search(r"(bit\.ly|tinyurl\.com|t\.co|goo\.gl|cutt\.ly|is\.gd|shorturl\.at)", host, re.I):
                    findings.append("A shortened link was found. It hides the final website address; do not open it unless independently verified.")
                if re.search(r"\d{1,3}(?:\.\d{1,3}){3}", host):
                    findings.append("The link uses a numeric IP address instead of a familiar domain. Treat it cautiously.")
                if host.count("-") >= 2 or len(host) > 35:
                    findings.append("The link has an unusual-looking domain. Check the exact spelling and official domain before opening it.")
                if host.startswith("xn--"):
                    findings.append("The link uses an encoded domain name that may disguise its appearance.")

        self.scan_count += 1
        self.warning_count += len(findings)
        self.last_scan_summary = (
            str(len(findings)) + " warning sign(s) found"
            if findings else "No obvious warning patterns found"
        )
        self.refresh_dashboard()

        if not findings:
            self.result_label.text = "NO OBVIOUS WARNING SIGNS FOUND"
            self.result_label.color = TEAL
            self.reasons_label.text = (
                "This quick check did not find the warning patterns it looks for. "
                "That does NOT prove the message is genuine or the link is safe. "
                "Verify unexpected requests through an official channel."
            )
        else:
            level = "HIGH RISK" if len(findings) >= 3 else "SUSPICIOUS"
            self.result_label.text = level + " — " + str(len(findings)) + " warning sign(s)"
            self.result_label.color = (1, 0.35, 0.3, 1) if level == "HIGH RISK" else (1, 0.68, 0.2, 1)
            self.reasons_label.text = "\n\n".join("• " + item for item in findings)

        self.reasons_label.text += (
            "\n\nImportant: This is an offline warning-sign checker, not a guarantee or a live website reputation scan. "
            "It may miss scams or flag harmless messages. Do not click suspicious links or share sensitive codes."
        )


if __name__ == "__main__":
    MudassarSecurity().run()
