import { useState } from 'react';

const useMockApplicationListData = () => {
  const [mockAppListData, setMockAppListData] = useState<any>({});

  return {
    mockAppListData,
    setMockAppListData,
  };
};

export default useMockApplicationListData;
