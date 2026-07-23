import React from 'react';

import img from './default.png';

const DefaultPage = () => (
  <div
    style={{
      height: '100%',
      display: 'flex',
      justifyContent: 'center',
      alignItems: 'center',
      alignContent: 'center',
    }}
  >
    <img style={{ width: 600 }} src={img} alt="默认页" />
  </div>
);

export default DefaultPage;
