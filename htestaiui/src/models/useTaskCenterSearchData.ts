import { useState } from 'react';

const useTaskCenterSearchData = () => {
  const [taskCenterSearchData, setTaskCenterSearchData] = useState<any>({});

  return {
    taskCenterSearchData,
    setTaskCenterSearchData,
  };
};

export default useTaskCenterSearchData;

