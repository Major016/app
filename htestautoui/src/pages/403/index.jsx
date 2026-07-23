import React, { useEffect } from 'react';


const Forbbiden = () => {
  useEffect(() => {
    const forbbidenEvent = new CustomEvent('mainui:forbbiden');
    window.dispatchEvent(forbbidenEvent);
  }, []);

  return <></>;
};

export default Forbbiden;
