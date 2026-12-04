import { ApplicationConfig } from '@angular/core';
import { provideHttpClient } from '@angular/common/http';
import { UrlSegment, UrlMatcher, provideRouter, withComponentInputBinding } from '@angular/router';
import { App } from './app';
import { PropostaPublica } from './ordens/proposta-publica';
const areaOficina: UrlMatcher = segmentos => {
  if (!segmentos.length) return { consumed: [] };
  const [base, secao, documento] = segmentos;
  if (base.path !== 'oficina' || !secao || segmentos.length > 3) return null;
  const posParams: Record<string, UrlSegment> = { secao };
  if(documento) posParams["documento"] = documento;
  return { consumed: segmentos, posParams };
};
export const appConfig: ApplicationConfig = { providers: [provideHttpClient(),provideRouter([
  {path:'orcamento/:token',component:PropostaPublica},
  {matcher:areaOficina,component:App},{path:'recepcao',component:App,data:{secao:'recepcao'}},
  {path:'**',redirectTo:''}
],withComponentInputBinding())] };
