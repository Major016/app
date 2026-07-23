import { useSetState } from 'ahooks';
import { useCallback } from 'react';

const useSearchParams = () => {
  const [searchData, setSearchData] = useSetState<any>({});

  const resetSearchData = useCallback(
    (key: string) => {
      setSearchData({ [key]: {} });
    },
    [setSearchData],
  );

  return {
    searchData,
    setSearchData,
    resetSearchData,
  };
};

export default useSearchParams;
