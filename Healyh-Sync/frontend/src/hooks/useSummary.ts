import { useCallback, useEffect, useState } from 'react';
import { api, getErrorMessage } from '../services/api';
import { mockAnalytics } from '../services/mockData';
import type { AnalyticsSummary } from '../types';

export interface UseSummaryResult {
  data: AnalyticsSummary;
  loading: boolean;
  offline: boolean;
  error: string | null;
  reload: () => Promise<void>;
}

export function useSummary(): UseSummaryResult {
  const [data, setData] = useState<AnalyticsSummary>(mockAnalytics);
  const [loading, setLoading] = useState(true);
  const [offline, setOffline] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const reload = useCallback(async () => {
    setLoading(true);
    try {
      const result = await api.get<AnalyticsSummary>('/analytics/summary');
      setData(result);
      setOffline(false);
      setError(null);
    } catch (requestError) {
      setData(mockAnalytics);
      setOffline(true);
      setError(getErrorMessage(requestError));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    void reload();
  }, [reload]);

  return { data, loading, offline, error, reload };
}
