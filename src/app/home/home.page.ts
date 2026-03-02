import {Component, NgZone, OnInit} from '@angular/core';
import {AlarmPlugin} from "../alarm-plugin";

interface Alarm {
  id: number;
  time: string;
}

@Component({
  selector: 'app-home',
  templateUrl: 'home.page.html',
  styleUrls: ['home.page.scss'],
  standalone: false,
})


export class HomePage implements OnInit {

  alarmActive: boolean = false;

  alarmTime: string = '';
  alarms: Alarm[] = [];
  nextId = 0;

  alarmAudio = '/assets/audio/alarm_d.mp3';
  intervalId: any;

  constructor(private zone: NgZone) {}

  async ngOnInit() {
    await AlarmPlugin.echo({value: 'Hello'})
    const saved = localStorage.getItem('alarms');
    if (saved) {
      this.alarms = JSON.parse(saved);
    }

    //for when app in foreground i guess?

    AlarmPlugin.addListener('alarmTriggered', (data: any) => {
      this.zone.run(() => {
        this.alarmActive = data?.active === true;
      });
    });

    setTimeout(() => {
      AlarmPlugin.checkDispatchTrigger();
    }, 200); // short delay to ensure listener is in place

    this.checkAlarmStatus()

  }


  ionViewDidEnter() {
    this.checkAlarmStatus();

    // Start polling checkDispatchTrigger every 10s
    this.intervalId = setInterval(() => {
      void AlarmPlugin.checkDispatchTrigger();
    }, 10000); // adjust the interval if needed
  }

  ionViewWillLeave() {
    if (this.intervalId) {
      clearInterval(this.intervalId);
    }
  }


  private checkAlarmStatus() {
    setTimeout(() => {
      AlarmPlugin.checkIfAlarmIsActive().then(({ active }) => {
        this.zone.run(() => {
          this.alarmActive = active;
        });
      });
    }, 300);
  }



  async stopAlarm() {
    try {
      await AlarmPlugin.stopAlarm();
      this.alarmActive = false;
    } catch (error) {
      console.error('Failed to stop alarm:', error);
    }
  }

  onTimeChange(event: any) {
    this.alarmTime = event.detail.value;
    console.log('Picked time:', this.alarmTime);
  }

  formatTime(isoString: string) {
    const date = new Date(isoString);
    return date.toLocaleTimeString([], {hour: '2-digit', minute: '2-digit'});

  }

  formatDate(isoString: string) {
    const date = new Date(isoString);
    return date.toLocaleDateString()
  }

  async setAlarm2() {
    if (!this.alarmTime) return;

    const alarmDate = new Date(this.alarmTime);
    const now = new Date();

    if (alarmDate < now) {
      alarmDate.setDate(alarmDate.getDate() + 1);
    }

    const triggerTime = alarmDate.getTime();

    try {

      await AlarmPlugin.setAlarm({
        triggerTime: triggerTime,
        audioPath: this.alarmAudio
      });

      this.alarms.push({id: Date.now(), time: alarmDate.toISOString()});
      localStorage.setItem('alarms', JSON.stringify(this.alarms));

    } catch (err) {
    }
  }


}
