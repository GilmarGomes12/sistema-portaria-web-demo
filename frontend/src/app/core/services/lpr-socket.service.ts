import { Injectable, OnDestroy } from '@angular/core';
import { Client, Message } from '@stomp/stompjs';
import SockJS from 'sockjs-client';
import { BehaviorSubject, Observable } from 'rxjs';
import { AlertaLpr } from '../models/lpr.model';

@Injectable({
  providedIn: 'root'
})
export class LprSocketService implements OnDestroy {
  private stompClient: Client | null = null;
  private alertSubject = new BehaviorSubject<AlertaLpr | null>(null);

  constructor() {
    // Conexão iniciada explicitamente via connect()
  }

  connect(): void {
    if (this.stompClient?.active) return;
    this.initWebSocket();
  }

  private initWebSocket() {
    const socket = new SockJS('http://localhost:8080/ws-portaria');
    this.stompClient = new Client({
      webSocketFactory: () => socket,
      debug: (msg) => console.log('STOMP: ' + msg),
      reconnectDelay: 5000,
      heartbeatIncoming: 4000,
      heartbeatOutgoing: 4000,
    });

    this.stompClient.onConnect = () => {
      console.log('Conectado ao WebSocket de Portaria');
      this.stompClient?.subscribe('/topic/lpr-alert', (message: Message) => {
        if (message.body) {
          const alerta: AlertaLpr = JSON.parse(message.body);
          this.alertSubject.next(alerta);
        }
      });
    };

    this.stompClient.onStompError = (frame) => {
      console.error('Erro no Broker: ' + frame.headers['message']);
      console.error('Detalhes: ' + frame.body);
    };

    this.stompClient.activate();
  }

  getAlerts(): Observable<AlertaLpr | null> {
    return this.alertSubject.asObservable();
  }

  ngOnDestroy() {
    this.stompClient?.deactivate();
  }
}
