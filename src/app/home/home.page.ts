import { Component, OnInit } from '@angular/core';
import { Platform } from '@ionic/angular';

@Component({
  selector: 'app-home',
  templateUrl: 'home.page.html',
  styleUrls: ['home.page.scss'],
})
export class HomePage implements OnInit {
  enabled: boolean = true;

  constructor(private platform: Platform) {}

  ngOnInit() {
    // Cargar estado
    const saved = localStorage.getItem('alarmEnabled');
    this.enabled = saved !== null ? JSON.parse(saved) : true;
  }

  toggleAlarm(event: any) {
    this.enabled = event.target.checked;

    // Guardar en localStorage
    localStorage.setItem('alarmEnabled', JSON.stringify(this.enabled));

    // Guardar en SharedPreferences nativo
    this.saveToNativePreferences();

    // Mostrar mensaje
    this.showMessage(this.enabled ? '✅ Alarma ACTIVADA' : '⏸️ Alarma DESACTIVADA');

    // Si se desactiva, enviar comando para detener
    if (!this.enabled) {
      this.sendStopCommand();
    }
  }

  private saveToNativePreferences() {
    // Usar Capacitor Storage
    if (this.platform.is('android')) {
      // Guardar en localStorage que el Java leerá
      localStorage.setItem('alarm_prefs_enabled', this.enabled.toString());

      // Intentar usar Capacitor Preferences
      if (typeof (window as any).Capacitor !== 'undefined') {
        const { Preferences } = (window as any).Capacitor.Plugins;
        if (Preferences) {
          Preferences.set({
            key: 'alarm_enabled',
            value: this.enabled.toString()
          });
        }
      }
    }
  }

  private sendStopCommand() {
    // Crear notificación que el receiver puede detectar
    if ('Notification' in window && Notification.permission === 'granted') {
      new Notification('Detener Alarma', {
        body: 'stop_alarm_command',
        tag: 'stop_alarm'
      });
    }
  }

  private showMessage(message: string) {
    // Mensaje simple sin animaciones complicadas
    const div = document.createElement('div');
    div.style.cssText = `
      position: fixed;
      top: 50px;
      left: 50%;
      transform: translateX(-50%);
      background: #4CAF50;
      color: white;
      padding: 10px 20px;
      border-radius: 20px;
      z-index: 9999;
      font-weight: bold;
    `;
    div.textContent = message;
    document.body.appendChild(div);

    setTimeout(() => {
      if (document.body.contains(div)) {
        document.body.removeChild(div);
      }
    }, 2000);
  }
}
