const TRANSPORT_EMOJIS: Record<string, string> = {
  BUS: '🚌',
  METRO: '🚇',
  TRAM: '🚋',
  TRAIN: '🚂',
  FERRY: '⛴️',
  SHIP: '⛴️',
};

const FALLBACK_EMOJI = '🚏';

export function getTransportEmoji(transportMode: string | undefined): string {
  if (!transportMode) {
    return FALLBACK_EMOJI;
  }
  return TRANSPORT_EMOJIS[transportMode.toUpperCase()] ?? FALLBACK_EMOJI;
}
