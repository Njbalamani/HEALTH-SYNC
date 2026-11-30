import {
  useCallback,
  useEffect,
  useRef,
  useState,
  type Dispatch,
  type SetStateAction
} from 'react';
import { api, getErrorMessage } from '../services/api';

export interface UseResourceResult<T> {
  data: T[];
  loading: boolean;
  offline: boolean;
  error: string | null;
  reload: () => Promise<void>;
  setData: Dispatch<SetStateAction<T[]>>;
  setOffline: Dispatch<SetStateAction<boolean>>;
}

export function useResource<T>(endpoint: string, fallback: T[] = []): UseResourceResult<T> {
  const fallbackRef = useRef(fallback);
  fallbackRef.current = fallback;
  const [data, setData] = useState<T[]>(fallback);
  const [loading, setLoading] = useState(true);
  const [offline, setOffline] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const reload = useCallback(async () => {
    setLoading(true);
    try {
      const result = await api.get<T[]>(endpoint);
      setData(Array.isArray(result) ? result : fallbackRef.current);
      setOffline(false);
      setError(null);
    } catch (requestError) {
      setData(fallbackRef.current);
      setOffline(true);
      setError(getErrorMessage(requestError));
    } finally {
      setLoading(false);
    }
  }, [endpoint]);

  useEffect(() => {
    void reload();
  }, [reload]);

  return { data, loading, offline, error, reload, setData, setOffline };
}
