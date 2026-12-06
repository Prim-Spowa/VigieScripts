import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from './api.service';
import { AlertItem, ScanItem, ScriptItem, Site, alertLabel, groupByDomain } from './models';

@Component({
  selector: 'app-root',
  imports: [FormsModule],
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App implements OnInit {
  private readonly api = inject(ApiService);

  readonly sites = signal<Site[]>([]);
  readonly selected = signal<Site | null>(null);
  readonly scripts = signal<ScriptItem[]>([]);
  readonly alerts = signal<AlertItem[]>([]);
  readonly csp = signal('');
  readonly report = signal('');
  readonly lastScan = signal<ScanItem | null>(null);
  readonly error = signal('');
  readonly busy = signal(false);

  readonly groups = computed(() => groupByDomain(this.scripts()));
  readonly openAlerts = computed(() => this.alerts().filter((a) => !a.acknowledged));
  readonly siteAlerts = computed(() => {
    const s = this.selected();
    return this.alerts().filter((a) => s !== null && a.siteId === s.id);
  });

  name = '';
  baseUrl = '';
  pagesText = '';

  readonly label = alertLabel;

  ngOnInit(): void {
    this.refresh();
  }

  refresh(): void {
    this.api.sites().subscribe({
      next: (s) => this.sites.set(s),
      error: () => this.error.set('Impossible de joindre le serveur.'),
    });
    this.api.alerts().subscribe({ next: (a) => this.alerts.set(a) });
  }

  addSite(): void {
    this.error.set('');
    const pages = this.pagesText
      .split('\n')
      .map((p) => p.trim())
      .filter(Boolean);
    this.api.createSite(this.name.trim(), this.baseUrl.trim(), pages).subscribe({
      next: (site) => {
        this.name = '';
        this.baseUrl = '';
        this.pagesText = '';
        this.refresh();
        this.select(site);
      },
      error: (e) => this.error.set(e?.error?.error ?? 'Création impossible.'),
    });
  }

  select(site: Site): void {
    this.selected.set(site);
    this.csp.set('');
    this.report.set('');
    this.lastScan.set(null);
    this.api.scripts(site.id).subscribe((s) => this.scripts.set(s));
  }

  scanNow(): void {
    const site = this.selected();
    if (!site) return;
    this.busy.set(true);
    this.error.set('');
    this.api.scan(site.id).subscribe({
      next: (scan) => {
        this.lastScan.set(scan);
        this.busy.set(false);
        this.select(site);
        this.lastScan.set(scan);
        this.refresh();
      },
      error: () => {
        this.busy.set(false);
        this.error.set('Le scan a échoué.');
      },
    });
  }

  showCsp(): void {
    const site = this.selected();
    if (site) this.api.csp(site.id).subscribe((c) => this.csp.set(c));
  }

  showReport(): void {
    const site = this.selected();
    if (site) this.api.report(site.id).subscribe((r) => this.report.set(r));
  }

  acknowledge(alert: AlertItem): void {
    this.api.ack(alert.id).subscribe(() => this.refresh());
  }
}
