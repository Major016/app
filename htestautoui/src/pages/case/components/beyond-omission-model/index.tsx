import React from 'react';
import { Tooltip } from 'antd';
import { TooltipPlacement } from 'antd/es/tooltip';
import { history  } from 'umi';


// @ts-ignore
import styles from './index.less';

interface BeyondOmissionInterface {
  children: string;
  width: number | string;
  className?: string;
  placement?: TooltipPlacement;
  path?: string;
  isModalOpen: boolean;
  setIsModalOpen: (val: boolean) => void,
  record: any,
  setFormValue: (val: any) => void,
}

const BeyondOmissionModel: React.FC<BeyondOmissionInterface> = ({
  children,
  width,
  className,
  placement = 'topLeft',
  isModalOpen,
  setIsModalOpen,
  record,
  setFormValue,
}) => {
  const content = (
    <span
      style={{ width: typeof width === 'string' ? width : `${width}px`, color:'rgba(24, 132, 252, 100)', cursor: 'pointer'}}
      className={styles['beyond-omission']}
      onClick={() => {
        setIsModalOpen(true)
        setFormValue(record);
      }}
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
export default BeyondOmissionModel;
