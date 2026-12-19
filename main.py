from kivy.app import App
from kivy.uix.boxlayout import BoxLayout
from kivy.uix.label import Label
from kivy.uix.button import Button
from kivy.core.window import Window

Window.clearcolor = (0.03, 0.03, 0.08, 1)

class MudassarSecurity(App):
    def build(self):
        layout = BoxLayout(
            orientation='vertical',
            padding=20,
            spacing=15
        )

        title = Label(
            text='MUDASSAR SECURITY PRO 4.0',
            font_size=25,
            bold=True
        )
        layout.add_widget(title)

        layout.add_widget(Button(
            text='Security Dashboard',
            font_size=20
        ))

        layout.add_widget(Button(
            text='Device Information',
            font_size=20
        ))

        layout.add_widget(Button(
            text='Privacy Protection',
            font_size=20
        ))

        layout.add_widget(Button(
            text='About App',
            font_size=20
        ))

        return layout

MudassarSecurity().run()
