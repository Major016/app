import React, { useEffect } from 'react';


const NotFound = () => {
  useEffect(() => {
    const notFoundeEvent = new CustomEvent('mainui:notFound');
    window.dispatchEvent(notFoundeEvent);
  }, []);

  return <></>;
};

export default NotFound;
