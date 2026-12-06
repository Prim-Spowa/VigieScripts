import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { describe, expect, it, beforeEach } from 'vitest';
import { App } from './app';

describe('App', () => {
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    http = TestBed.inject(HttpTestingController);
  });

  it("affiche le titre et le nombre d'alertes à vérifier", async () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    http.expectOne('/api/sites').flush([]);
    http.expectOne('/api/alerts').flush([
      { id: 1, siteId: 1, type: 'NEW_DOMAIN', scriptKey: 'k', message: 'm', createdAt: '2026-12-06T03:00:00', acknowledged: false },
      { id: 2, siteId: 1, type: 'CONTENT_CHANGED', scriptKey: 'k2', message: 'm2', createdAt: '2026-12-06T03:00:00', acknowledged: true },
    ]);
    await fixture.whenStable();
    fixture.detectChanges();
    const el = fixture.nativeElement as HTMLElement;
    expect(el.querySelector('h1')?.textContent).toContain('VigieScripts');
    expect(el.querySelector('.badge.alert')?.textContent).toContain('1 alerte(s)');
  });

  it("affiche l'erreur si le serveur est injoignable", async () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    http.expectOne('/api/sites').error(new ProgressEvent('error'));
    http.expectOne('/api/alerts').flush([]);
    await fixture.whenStable();
    fixture.detectChanges();
    expect((fixture.nativeElement as HTMLElement).querySelector('.error')?.textContent).toContain('Impossible de joindre');
  });
});
