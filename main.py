from kivy.app import App
from kivy.uix.screenmanager import ScreenManager, Screen
from kivy.uix.boxlayout import BoxLayout
from kivy.uix.label import Label
from kivy.uix.button import Button
from kivy.core.window import Window
from kivy.metrics import dp

Window.clearcolor = (0.025, 0.035, 0.075, 1)


class MudassarSecurity(App):
    def build(self):
        self.manager = ScreenManager()
        self.manager.add_widget(self.make_home())
        self.manager.add_widget(self.make_info_screen(
            "dashboard", "SECURITY DASHBOARD",
            "Your security dashboard is ready.\n\nSecurity scanning and threat detection are not enabled yet."
        ))
        self.manager.add_widget(self.make_info_screen(
            "device", "DEVICE INFORMATION",
            "Device information page.\n\nDevice details and system checks will be added in a later update."
        ))
        self.manager.add_widget(self.make_info_screen(
            "privacy", "PRIVACY PROTECTION",
            "Privacy protection page.\n\nPermission checks and privacy recommendations will be added in a later update."
        ))
        self.manager.add_widget(self.make_info_screen(
            "about", "ABOUT MUDASSAR SECURITY",
            "MUDASSAR SECURITY PRO 4.0\n\nA personal cybersecurity toolkit project.\n\nUse security testing features only on devices and networks you own or have permission to test."
        ))
        return self.manager

    def make_home(self):
        screen = Screen(name="home")
        layout = BoxLayout(
            orientation="vertical",
            padding=[dp(22), dp(35), dp(22), dp(25)],
            spacing=dp(16)
        )

        title = Label(
            text="[b]MUDASSAR SECURITY[/b]",
            markup=True,
            font_size="25sp",
            color=(0.25, 0.95, 0.72, 1),
            size_hint_y=None,
            height=dp(48)
        )
        subtitle = Label(
            text="PRO 4.0  |  SECURITY TOOLKIT",
            font_size="14sp",
            color=(0.68, 0.78, 0.9, 1),
            size_hint_y=None,
            height=dp(32)
        )
        layout.add_widget(title)
        layout.add_widget(subtitle)
        layout.add_widget(Label(
            text="Welcome\nChoose a section to continue",
            font_size="18sp",
            color=(1, 1, 1, 1)
        ))

        for text, target in [
            ("SECURITY DASHBOARD", "dashboard"),
            ("DEVICE INFORMATION", "device"),
            ("PRIVACY PROTECTION", "privacy"),
            ("ABOUT APP", "about")
        ]:
            btn = Button(
                text=text,
                size_hint_y=None,
                height=dp(58),
                font_size="16sp",
                bold=True,
                background_normal="",
                background_color=(0.08, 0.32, 0.48, 1),
                color=(1, 1, 1, 1)
            )
            btn.bind(on_release=lambda instance, name=target: self.open_screen(name))
            layout.add_widget(btn)

        layout.add_widget(Label(
            text="Protect • Learn • Test Responsibly",
            font_size="12sp",
            color=(0.55, 0.68, 0.8, 1),
            size_hint_y=None,
            height=dp(35)
        ))
        screen.add_widget(layout)
        return screen

    def make_info_screen(self, name, heading, message):
        screen = Screen(name=name)
        layout = BoxLayout(
            orientation="vertical",
            padding=dp(24),
            spacing=dp(20)
        )
        layout.add_widget(Label(
            text=f"[b]{heading}[/b]",
            markup=True,
            font_size="22sp",
            color=(0.25, 0.95, 0.72, 1),
            size_hint_y=None,
            height=dp(75)
        ))
        layout.add_widget(Label(
            text=message,
            font_size="17sp",
            color=(1, 1, 1, 1),
            halign="center",
            valign="middle"
        ))
        back = Button(
            text="BACK TO HOME",
            size_hint_y=None,
            height=dp(56),
            font_size="16sp",
            bold=True,
            background_normal="",
            background_color=(0.08, 0.32, 0.48, 1)
        )
        back.bind(on_release=lambda instance: self.open_screen("home"))
        layout.add_widget(back)
        screen.add_widget(layout)
        return screen

    def open_screen(self, name):
        self.manager.current = name


if __name__ == "__main__":
    MudassarSecurity().run()
