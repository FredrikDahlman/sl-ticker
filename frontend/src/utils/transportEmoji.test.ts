import { describe, it, expect } from 'vitest';
import { getTransportEmoji } from './transportEmoji';

describe('getTransportEmoji', () => {
  it('returns bus emoji for BUS', () => {
    expect(getTransportEmoji('BUS')).toBe('🚌');
  });

  it('returns metro emoji for METRO', () => {
    expect(getTransportEmoji('METRO')).toBe('🚇');
  });

  it('returns tram emoji for TRAM', () => {
    expect(getTransportEmoji('TRAM')).toBe('🚋');
  });

  it('returns train emoji for TRAIN', () => {
    expect(getTransportEmoji('TRAIN')).toBe('🚂');
  });

  it('returns ferry emoji for FERRY', () => {
    expect(getTransportEmoji('FERRY')).toBe('⛴️');
  });

  it('returns ferry emoji for SHIP', () => {
    expect(getTransportEmoji('SHIP')).toBe('⛴️');
  });

  it('returns fallback emoji for unknown mode', () => {
    expect(getTransportEmoji('UNKNOWN')).toBe('🚏');
  });

  it('returns fallback emoji for undefined', () => {
    expect(getTransportEmoji(undefined)).toBe('🚏');
  });

  it('handles lowercase input', () => {
    expect(getTransportEmoji('bus')).toBe('🚌');
    expect(getTransportEmoji('metro')).toBe('🚇');
  });
});
