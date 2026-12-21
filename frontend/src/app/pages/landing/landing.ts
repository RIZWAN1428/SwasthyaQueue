import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Chat } from '../chat/chat';

@Component({
  selector: 'app-landing',
  standalone: true,
  imports: [RouterLink, Chat],
  templateUrl: './landing.html',
  styleUrl: './landing.scss'
})
export class Landing {}