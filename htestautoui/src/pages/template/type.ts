/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  模板模块-TYPE
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-08-19 11:39:07
 */
import type {SyntheticListenerMap} from '@dnd-kit/core/dist/hooks/utilities';

export interface DataType {
  key: string;
  name: string;
  age: number;
  address: string;
}

export interface RowContextProps {
  setActivatorNodeRef?: (element: HTMLElement | null) => void;
  listeners?: SyntheticListenerMap;
}
