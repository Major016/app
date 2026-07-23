import { useState } from 'react';

const useMockSceneListData = () => {
  const [mockSceneListData, setMockSceneListData] = useState<any>({});

  return {
    mockSceneListData,
    setMockSceneListData,
  };
};

export default useMockSceneListData;
