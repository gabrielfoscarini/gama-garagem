import { Component } from '@angular/core';
import { bootstrapApplication } from '@angular/platform-browser';
import { RouterOutlet } from '@angular/router';
import { appConfig } from './app/app.config';
@Component({selector:'app-root',imports:[RouterOutlet],template:'<router-outlet />'})
class Raiz {}
bootstrapApplication(Raiz, appConfig).catch(erro=>console.error(erro));
