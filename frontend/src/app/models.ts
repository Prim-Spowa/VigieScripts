export interface Site {
  id: number;
  name: string;
  baseUrl: string;
  pages: string[];
}

export interface ScriptItem {
  key: string;
  domain: string;
  thirdParty: boolean;
  contentHash: string;
  firstSeen: string;
  lastSeen: string;
}

export interface AlertItem {
  id: number;
  siteId: number;
  type: 'NEW_DOMAIN' | 'CONTENT_CHANGED';
  scriptKey: string;
  message: string;
  createdAt: string;
  acknowledged: boolean;
}

export interface ScanItem {
  id: number;
  startedAt: string;
  pageCount: number;
  scriptCount: number;
  errorCount: number;
}

export interface DomainGroup {
  domain: string;
  thirdParty: boolean;
  scripts: ScriptItem[];
}

/** Regroupe les scripts par domaine : tiers d'abord, puis ordre alphabétique. */
export function groupByDomain(scripts: ScriptItem[]): DomainGroup[] {
  const map = new Map<string, DomainGroup>();
  for (const s of scripts) {
    const g = map.get(s.domain) ?? { domain: s.domain, thirdParty: s.thirdParty, scripts: [] };
    g.scripts.push(s);
    map.set(s.domain, g);
  }
  return [...map.values()].sort(
    (a, b) => Number(b.thirdParty) - Number(a.thirdParty) || a.domain.localeCompare(b.domain),
  );
}

export function alertLabel(type: AlertItem['type']): string {
  return type === 'NEW_DOMAIN' ? 'Nouveau service externe' : 'Code modifié';
}
