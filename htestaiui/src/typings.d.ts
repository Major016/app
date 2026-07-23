declare module '@lattebank/webadmin-http';
declare module 'antd-dayjs-webpack-plugin';
declare module '@lattebank/antd-plus';
declare module 'react-json-editor-ajrm';
declare module 'react-json-editor-ajrm/locale/en';
declare const NODE_ENV: string;
declare const UI_NAME: string;
declare const UI_RUNTIME_ENV: string;
declare const PUBLIC_PATH: string;
declare module '*.less';
declare module 'jsonlint-mod'
declare module '*.svg' {
  import * as React from 'react';

  export const ReactComponent: React.FunctionComponent<
    React.SVGProps<SVGSVGElement> & { title?: string }
  >;

  const src: string;
  export default src;
}
