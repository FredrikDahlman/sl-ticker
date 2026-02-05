import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest';
import { renderHook, act } from '@testing-library/react';
import { useAutoRefresh } from './useAutoRefresh';

describe('useAutoRefresh', () => {
  beforeEach(() => {
    vi.useFakeTimers();
  });

  afterEach(() => {
    vi.useRealTimers();
  });

  it('calls callback immediately on mount', () => {
    const callback = vi.fn();

    renderHook(() => useAutoRefresh(callback, 30000));

    expect(callback).toHaveBeenCalledTimes(1);
  });

  it('calls callback after interval', () => {
    const callback = vi.fn();

    renderHook(() => useAutoRefresh(callback, 30000));

    expect(callback).toHaveBeenCalledTimes(1);

    act(() => {
      vi.advanceTimersByTime(30000);
    });

    expect(callback).toHaveBeenCalledTimes(2);
  });

  it('calls callback multiple times after multiple intervals', () => {
    const callback = vi.fn();

    renderHook(() => useAutoRefresh(callback, 30000));

    act(() => {
      vi.advanceTimersByTime(90000); // 3 intervals
    });

    expect(callback).toHaveBeenCalledTimes(4); // 1 initial + 3 intervals
  });

  it('clears interval on unmount', () => {
    const callback = vi.fn();

    const { unmount } = renderHook(() => useAutoRefresh(callback, 30000));

    unmount();

    act(() => {
      vi.advanceTimersByTime(60000);
    });

    expect(callback).toHaveBeenCalledTimes(1); // Only initial call
  });

  it('does not call when enabled is false', () => {
    const callback = vi.fn();

    renderHook(() => useAutoRefresh(callback, 30000, false));

    expect(callback).not.toHaveBeenCalled();

    act(() => {
      vi.advanceTimersByTime(60000);
    });

    expect(callback).not.toHaveBeenCalled();
  });
});
