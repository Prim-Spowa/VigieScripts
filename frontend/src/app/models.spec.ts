import { describe, expect, it } from 'vitest';
import { ScriptItem, alertLabel, groupByDomain } from './models';

const s = (key: string, domain: string, thirdParty: boolean): ScriptItem => ({
  key,
  domain,
  thirdParty,
  contentHash: 'h',
  firstSeen: '2026-12-01T03:00:00',
  lastSeen: '2026-12-06T03:00:00',
});

describe('groupByDomain', () => {
  it('regroupe par domaine et place les tiers en premier', () => {
    const groups = groupByDomain([
      s('https://monsite.fr/a.js', 'monsite.fr', false),
      s('https://cdn.z.com/x.js', 'cdn.z.com', true),
      s('https://cdn.a.com/y.js', 'cdn.a.com', true),
      s('https://cdn.a.com/z.js', 'cdn.a.com', true),
    ]);
    expect(groups.map((g) => g.domain)).toEqual(['cdn.a.com', 'cdn.z.com', 'monsite.fr']);
    expect(groups[0].scripts.length).toBe(2);
  });

  it('renvoie une liste vide sans script', () => {
    expect(groupByDomain([])).toEqual([]);
  });
});

describe('alertLabel', () => {
  it('traduit les types', () => {
    expect(alertLabel('NEW_DOMAIN')).toBe('Nouveau service externe');
    expect(alertLabel('CONTENT_CHANGED')).toBe('Code modifié');
  });
});
