import { bootstrapApplication } from '@angular/platform-browser';
import { appConfig } from './app/app.config';
import { App } from './app/app';
import { applyTheme } from './app/theme';

// Project the single source-of-truth theme onto :root before the app renders
// so every stylesheet resolves its var(--…) tokens from one place (theme.ts).
applyTheme();

bootstrapApplication(App, appConfig)
  .catch((err) => console.error(err));
