import { useState } from 'react';

const useMockInterfaceListData = () => {
  const [mockInterfaceListData, setMockInterfaceListData] = useState<any>({});

  return {
    mockInterfaceListData,
    setMockInterfaceListData,
  };
};

export default useMockInterfaceListData;
