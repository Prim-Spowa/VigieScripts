import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { AlertItem, ScanItem, ScriptItem, Site } from './models';

@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);

  sites(): Observable<Site[]> {
    return this.http.get<Site[]>('/api/sites');
  }
  createSite(name: string, baseUrl: string, pages: string[]): Observable<Site> {
    return this.http.post<Site>('/api/sites', { name, baseUrl, pages });
  }
  scan(id: number): Observable<ScanItem> {
    return this.http.post<ScanItem>(`/api/sites/${id}/scan`, {});
  }
  scripts(id: number): Observable<ScriptItem[]> {
    return this.http.get<ScriptItem[]>(`/api/sites/${id}/scripts`);
  }
  csp(id: number): Observable<string> {
    return this.http.get(`/api/sites/${id}/csp`, { responseType: 'text' });
  }
  report(id: number): Observable<string> {
    return this.http.get(`/api/sites/${id}/report`, { responseType: 'text' });
  }
  alerts(): Observable<AlertItem[]> {
    return this.http.get<AlertItem[]>('/api/alerts');
  }
  ack(id: number): Observable<AlertItem> {
    return this.http.post<AlertItem>(`/api/alerts/${id}/ack`, {});
  }
}
