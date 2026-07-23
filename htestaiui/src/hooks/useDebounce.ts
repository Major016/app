import { useRef } from 'react';

const useDebounce = (fn: any, delay: number) => {
  const { current } = useRef<Record<string, any>>({});
  function f(...args: any[]) {
    if (current.timer) {
      clearTimeout(current.timer);
    }
    current.timer = setTimeout(fn.bind(undefined, ...args), delay);
  }
  return f;
};

export default useDebounce;
