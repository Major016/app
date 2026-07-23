import './index.less';

import { Tooltip } from 'antd';
import React from 'react';

import zeQuestion from '@/assets/svg/zeQuestion.svg';

interface PropsType {
  content?: any;
  isTooltip?: boolean;
  placement?: string;
  property?: any;
  style?: any;
}

const IconComponent = (props: PropsType) => {
  const {
    content,
    isTooltip = false,
    placement = 'top',
    property = {},
    style = {},
  } = props;
  return (
    <div className="icon-component-style" style={style}>
      {isTooltip ? (
        <Tooltip
          {...property}
          placement={placement}
          // eslint-disable-next-line react/no-danger
          title={() => <div dangerouslySetInnerHTML={{ __html: content }} />}
        >
          <span className="icon-style">
            <img src={zeQuestion} />
          </span>
        </Tooltip>
      ) : (
        <span className="icon-style">
          <img src={zeQuestion} />
        </span>
      )}
    </div>
  );
};
export default IconComponent;
