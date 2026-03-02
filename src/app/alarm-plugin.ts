import {PluginListenerHandle, registerPlugin} from '@capacitor/core';


export interface AlarmPluginType {
  checkIfAlarmIsActive(): Promise<{ active: boolean }>;
  setAlarm(options: {
    triggerTime: number,
    audioPath: string
  }): Promise<void>;

  stopAlarm(): Promise<void>;
  echo(options: { value: string }): Promise<{ value: string }>;

  addListener(
    eventName: 'alarmTriggered',
    listenerFunc: (data: { active: boolean }) => void
  ): Promise<PluginListenerHandle> & PluginListenerHandle;


  checkDispatchTrigger(): Promise<void>;
}

const AlarmPlugin = registerPlugin<AlarmPluginType>('AlarmPlugin', {
  web: {
    async checkIfAlarmIsActive() {
      return { active: false };
    },
    async setAlarm() {
      console.warn('setAlarm not available on web');
    },
    async stopAlarm() {
      console.warn('stopAlarm not available on web');
    },
    async echo(options: { value: string }) {
      console.warn('echo not available on web');
      return { value: options.value };
    },
    addListener() {
      console.warn('addListener not available on web');
      return Promise.resolve({ remove: () => {} });
    }
  }
});

export { AlarmPlugin };
