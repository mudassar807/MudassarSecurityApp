import re
from urllib.parse import urlparse

from kivy.app import App
from kivy.core.window import Window
from kivy.metrics import dp
from kivy.uix.boxlayout import BoxLayout
from kivy.uix.button import Button
from kivy.uix.label import Label
from kivy.uix.screenmanager import Screen, ScreenManager
from kivy.uix.scrollview import ScrollView
from kivy.uix.textinput import TextInput
from kivy.uix.widget import Widget

Window.clearcolor = (0.025, 0.035, 0.075, 1)

BG = (0.025, 0.035, 0.075, 1)
PANEL = (0.055, 0.085, 0.14, 1)
TEAL = (0.05, 0.72, 0.68, 1)
BLUE = (0.12, 0.38, 0.78, 1)
WHITE = (0.93, 0.96, 1, 1)
MUTED = (0.68, 0.74, 0.84, 1)


def make_label(text, size=16, color=WHITE, height=None, bold=False):
    label = Label(
        text=text,
        font_size=dp(size),
        color=color,
        bold=bold,
        halign="left",
        valign="middle",
        size_hint_y=None,
    )
    if height:
        label.height = dp(height)
    label.bind(width=lambda obj, width: setattr(obj, "text_size", (width, None)))
    if not height:
        label.bind(texture_size=lambda obj, value: setattr(obj, "height", max(dp(42), value[1] + dp(12))))
    return label


def make_button(text, callback, color=BLUE, height=54):
    button = Button(
        text=text,
        size_hint_y=None,
        height=dp(height),
        background_normal="",
        background_down="",
        background_color=color,
        color=WHITE,
        font_size=dp(15),
        bold=True,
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
        self.manager = ScreenManager()
        self.manager.add_widget(self.make_home())
        self.manager.add_widget(self.make_scam_screen())
        self.manager.add_widget(self.make_info_screen(
            "dashboard", "SECURITY DASHBOARD",
            "Your security dashboard is ready.\n\nUse Scam Message Checker to examine suspicious SMS or WhatsApp messages."
        ))
        self.manager.add_widget(self.make_info_screen(
            "device", "DEVICE INFORMATION",
            "Device information screen.\n\nThis version does not collect or upload your personal device data."
        ))
        self.manager.add_widget(self.make_info_screen(
            "privacy", "PRIVACY PROTECTION",
            "Privacy protection guide.\n\nNever share your OTP, PIN, password, or banking details with anyone."
        ))
        self.manager.add_widget(self.make_info_screen(
            "about", "ABOUT MUDASSAR SECURITY",
            "MUDASSAR SECURITY PRO\n\nA security-awareness app designed to help users recognize common scam and phishing warning signs."
        ))
        return self.manager

    def go_home(self):
        self.manager.current = "home"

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

    def make_info_screen(self, name, title, message):
        screen = BaseScreen(name=name)
        screen.add_heading(title)
        screen.outer.add_widget(make_label(message, 16, WHITE))
        screen.add_back(self)
        return screen

    def open_screen(self, name):
        self.manager.current = name

    def make_scam_screen(self):
        screen = BaseScreen(name="scam")
        screen.add_heading(
            "SCAM & PHISHING CHECKER",
            "Paste a suspicious SMS, WhatsApp message, or email text below."
        )

        instructions = make_label(
            "Do not paste real passwords, OTPs, PINs, or private account details.",
            13, MUTED
        )
        screen.outer.add_widget(instructions)

        self.message_input = TextInput(
            hint_text="Paste message here...",
            multiline=True,
            size_hint_y=None,
            height=dp(180),
            padding=[dp(12), dp(12), dp(12), dp(12)],
            font_size=dp(16),
            background_normal="",
            background_active="",
            background_color=(0.09, 0.12, 0.19, 1),
            foreground_color=WHITE,
            hint_text_color=MUTED,
            cursor_color=TEAL,
        )
        screen.outer.add_widget(self.message_input)

        screen.outer.add_widget(make_button("ANALYZE MESSAGE", self.analyze_message, TEAL, 58))
        self.result_label = make_label(
            "Your result will appear here after analysis.",
            15, MUTED
        )
        screen.outer.add_widget(self.result_label)

        scroll = ScrollView(size_hint=(1, 1))
        self.reasons_label = make_label("", 14, WHITE)
        scroll.add_widget(self.reasons_label)
        screen.outer.add_widget(scroll)
        screen.outer.add_widget(self.make_clear_button())
        screen.add_back(self)
        return screen

    def make_clear_button(self):
        return make_button("CLEAR MESSAGE", self.clear_message, PANEL, 46)

    def clear_message(self, *_):
        self.message_input.text = ""
        self.result_label.text = "Your result will appear here after analysis."
        self.result_label.color = MUTED
        self.reasons_label.text = ""

    def analyze_message(self, *_):
        text = self.message_input.text.strip()
        if not text:
            self.result_label.text = "Please paste a message first."
            self.result_label.color = MUTED
            self.reasons_label.text = ""
            return

        lower = text.lower()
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

        urls = re.findall(r"https?://[^\s]+|www\.[^\s]+", text, flags=re.IGNORECASE)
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
 re
from urllib.parse import urlparse

from kivy.app import App
from kivy.core.window import Window
from kivy.metrics import dp
from kivy.uix.boxlayout import BoxLayout
from kivy.uix.button import Button
from kivy.uix.label import Label
from kivy.uix.screenmanager import Screen, ScreenManager
from kivy.uix.scrollview import ScrollView
from kivy.uix.textinput import TextInput
from kivy.uix.widget import Widget

Window.clearcolor = (0.025, 0.035, 0.075, 1)

BG = (0.025, 0.035, 0.075, 1)
PANEL = (0.055, 0.085, 0.14, 1)
TEAL = (0.05, 0.72, 0.68, 1)
BLUE = (0.12, 0.38, 0.78, 1)
WHITE = (0.93, 0.96, 1, 1)
MUTED = (0.68, 0.74, 0.84, 1)


def make_label(text, size=16, color=WHITE, height=None, bold=False):
    label = Label(
        text=text,
        font_size=dp(size),
        color=color,
        bold=bold,
        halign="left",
        valign="middle",
        size_hint_y=None if height else 1,
        height=dp(height) if height else None,
    )
    label.bind(width=lambda obj, width: setattr(obj, "text_size", (width, None)))
    if not height:
        label.bind(texture_size=lambda obj, value: setattr(obj, "height", max(dp(42), value[1] + dp(12))))
        label.size_hint_y = None
    return label


def make_button(text, callback, color=BLUE, height=54):
    button = Button(
        text=text,
        size_hint_y=None,
        height=dp(height),
        background_normal="",
        background_down="",
        background_color=color,
        color=WHITE,
        font_size=dp(15),
        bold=True,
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
        self.manager = ScreenManager()
        self.manager.add_widget(self.make_home())
        self.manager.add_widget(self.make_scam_screen())
        self.manager.add_widget(self.make_info_screen(
            "dashboard", "SECURITY DASHBOARD",
            "Your security dashboard is ready.\n\nUse Scam Message Checker to examine suspicious SMS or WhatsApp messages."
        ))
        self.manager.add_widget(self.make_info_screen(
            "device", "DEVICE INFORMATION",
            "Device information screen.\n\nThis version does not collect or upload your personal device data."
        ))
        self.manager.add_widget(self.make_info_screen(
            "privacy", "PRIVACY PROTECTION",
            "Privacy protection guide.\n\nNever share your OTP, PIN, password, or banking details with anyone."
        ))
        self.manager.add_widget(self.make_info_screen(
            "about", "ABOUT MUDASSAR SECURITY",
            "MUDASSAR SECURITY PRO\n\nA security-awareness app designed to help users recognize common scam and phishing warning signs."
        ))
        return self.manager

    def go_home(self):
        self.manager.current = "home"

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

    def make_info_screen(self, name, title, message):
        screen = BaseScreen(name=name)
        screen.add_heading(title)
        screen.outer.add_widget(make_label(message, 16, WHITE))
        screen.add_back(self)
        return screen

    def open_screen(self, name):
        self.manager.current = name

    def make_scam_screen(self):
        screen = BaseScreen(name="scam")
        screen.add_heading(
            "SCAM & PHISHING CHECKER",
            "Paste a suspicious SMS, WhatsApp message, or email text below."
        )

        instructions = make_label(
            "Do not paste real passwords, OTPs, PINs, or private account details.",
            13, MUTED
        )
        screen.outer.add_widget(instructions)

        self.message_input = TextInput(
            hint_text="Paste message here...",
            multiline=True,
            size_hint_y=None,
            height=dp(180),
            padding=[dp(12), dp(12), dp(12), dp(12)],
            font_size=dp(16),
            background_normal="",
            background_active="",
            background_color=(0.09, 0.12, 0.19, 1),
            foreground_color=WHITE,
            hint_text_color=MUTED,
            cursor_color=TEAL,
        )
        screen.outer.add_widget(self.message_input)

        screen.outer.add_widget(make_button("ANALYZE MESSAGE", self.analyze_message, TEAL, 58))
        self.result_label = make_label(
            "Your result will appear here after analysis.",
            15, MUTED
        )
        screen.outer.add_widget(self.result_label)

        scroll = ScrollView(size_hint=(1, 1))
        self.reasons_label = make_label("", 14, WHITE)
        scroll.add_widget(self.reasons_label)
        screen.outer.add_widget(scroll)
        screen.outer.add_widget(self.make_clear_button())
        screen.add_back(self)
        return screen

    def make_clear_button(self):
        return make_button("CLEAR MESSAGE", self.clear_message, PANEL, 46)

    def clear_message(self, *_):
        self.message_input.text = ""
        self.result_label.text = "Your result will appear here after analysis."
        self.result_label.color = MUTED
        self.reasons_label.text = ""

    def analyze_message(self, *_):
        text = self.message_input.text.strip()
        if not text:
            self.result_label.text = "Please paste a message first."
            self.result_label.color = MUTED
            self.reasons_label.text = ""
            return

        lower = text.lower()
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

        urls = re.findall(r"https?://[^\s]+|www\.[^\s]+", text, flags=re.IGNORECASE)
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
