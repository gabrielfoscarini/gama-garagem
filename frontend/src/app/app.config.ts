import { ApplicationConfig } from '@angular/core';
import { provideHttpClient } from '@angular/common/http';
import { provideRouter, withComponentInputBinding } from '@angular/router';
import { App } from './app';
import { PropostaPublica } from './ordens/proposta-publica';
export const appConfig: ApplicationConfig = { providers: [provideHttpClient(),provideRouter([
  {path:'orcamento/:token',component:PropostaPublica},
  {path:'oficina/:secao/:documento',component:App},
  {path:'oficina/:secao',component:App},{path:'recepcao',component:App,data:{secao:'recepcao'}},
  {path:'',component:App},{path:'**',redirectTo:''}
],withComponentInputBinding())] };
