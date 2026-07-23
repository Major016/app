import React from 'react';
import { Tooltip } from 'antd';
import { TooltipPlacement } from 'antd/es/tooltip';
import { history  } from 'umi';


// @ts-ignore
import styles from './index.less';

interface BeyondOmissionInterface {
  children: any;
  width: number | string;
  className?: string;
  placement?: TooltipPlacement;
  path?: string;
  entityVersion?: string
}

const BeyondOmissionOpen: React.FC<BeyondOmissionInterface> = ({
  children,
  width,
  className,
  placement = 'topLeft',
  path
}) => {
  const content = (
    <span
      style={{ width: typeof width === 'string' ? width : `${width}px`, color: path ? 'rgba(24, 132, 252, 100)' : '', cursor: 'pointer' }}
      className={styles['beyond-omission']}
      onClick={path ? () => {
        // window.location.href = path;
        //@ts-ignore
        window.open(path, "_blank")
      } : () => {}}
    >
      {children}
    </span>
  );
  return (
    <Tooltip
      mouseLeaveDelay={0}
      placement={placement}
      className={className}
      title={children}
    >
      {content}
    </Tooltip>
  );
};
export default BeyondOmissionOpen;
