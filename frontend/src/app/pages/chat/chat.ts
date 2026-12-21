import { Component, signal, inject, AfterViewChecked, ViewChild, ElementRef } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';

interface ChatMessage {
  role: 'user' | 'bot';
  text: string;
}

@Component({
    selector: 'app-chat',
    standalone: true,
    imports: [FormsModule],
    templateUrl: './chat.html',
    styleUrl: './chat.scss'
})
export class Chat implements AfterViewChecked {
    private http = inject(HttpClient);

    @ViewChild('messageBox') messageBox!: ElementRef;


    messages = signal<ChatMessage[]>([
        { role: 'bot', text: "Hello! I'm the SwasthyaQueue Assistant. How can I help you today?" }
    ]);
    loading = signal(false);
    userInput = '';

    ngAfterViewChecked() {
    this.scrollToBottom();
  }
    scrollToBottom() {
    const el = this.messageBox?.nativeElement;
    if (el) {
      el.scrollTop = el.scrollHeight;
    }
  }

    send() {
        const text = this.userInput.trim();
        if (!text) return;

        this.messages.update(msgs => [...msgs, { role: 'user', text }]);
        this.userInput = '';
        
        this.loading.set(true);

        this.http.post<{ reply: string }>('http://localhost:5000/chat', { message: text })
            .subscribe({
                next: (res) => {
                this.messages.update(msgs => [...msgs, { role: 'bot', text: res.reply }]);
                this.loading.set(false);
                },
                error: () => {
                this.messages.update(msgs => [...msgs, { role: 'bot', text: 'Sorry, something went wrong. Please try again.' }]);
                this.loading.set(false);
                }
            });
    }

}
