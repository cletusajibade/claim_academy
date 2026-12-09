import { useEffect, useState } from 'react';
import { aiApi } from '../api/aiApi';
import type { UsageReport } from '../types/ai';

/** Week 11 Day 5: make AI cost visible. In a real product this lives on an admin page, not for every user. */
export default function UsageBar() {
  const [usage, setUsage] = useState<UsageReport | null>(null);

  useEffect(() => {
    let active = true;
    async function load() {
      try {
        const data = await aiApi.usage();
        if (active) setUsage(data);
      } catch {
        // usage is nice-to-have: if it fails, just show nothing
      }
    }
    load();
    const timer = setInterval(load, 5000);   // refresh every 5 seconds
    return () => {
      active = false;
      clearInterval(timer);
    };
  }, []);

  if (!usage) return null;
  return (
    <p className="usage">
      AI usage: <strong>{usage.calls}</strong> calls · <strong>{usage.cacheHits}</strong> cache hits ·{' '}
      {usage.inputTokens.toLocaleString()} in / {usage.outputTokens.toLocaleString()} out tokens ·{' '}
      est. <strong>${usage.estimatedCostUsd.toFixed(4)}</strong>
    </p>
  );
}
