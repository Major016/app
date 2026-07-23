export * from './regExp';
export const MAX_TEXT_LENGTH = 100;
export const MAX_TEXT_LENGTH_S = 64;
export const MY_UI_NAME = UI_NAME || 'htestautoui';
export const JOIN_TOKEN = '$_$';
export const SPLIT_STRING_TOKEN = '|';
export const IS_FORM_EDITABLE = 'isFormEditable';
export const MILLISECOND_DAY7 = 1000 * 60 * 60 * 24 * 7;
export const FORM_EXTRA_CONFIG = 'formExtraConfig';
export const Z_INDEX_BASE = 9;
export const ONE_DAY = 24 * 60 * 60 * 1000;
export const ONE_MONTH = 30 * ONE_DAY;
export const HIGHLIGHT_ROW_CLASS_NAME = 'highlight-row';
export const DATE_FORMAT_S = 'YYYY-MM-DD HH:mm:ss';
export const DATE_FORMAT_M = 'YYYY-MM-DD HH:mm';
export const DATE_FORMAT_D = 'YYYY-MM-DD';
export const DATE_FORMAT_D2 = 'YYYYMMDD';
// 毫秒转为时分秒毫秒
export const formatTime = (msTime: number) => {
  if (Number.isNaN(msTime)) return null;
  const time = msTime / 1000;
  //   const day = Math.floor(time / 60 / 60 / 24);
  const hour = Math.floor(time / 60 / 60) % 24;
  const minute = Math.floor(time / 60) % 60;
  const second = Math.floor(time) % 60;
  const tempMs = String(msTime);
  const millSecond = tempMs.substring(tempMs.length - 3);
  //   return `${day}天${hour}时${minute}分${second}秒${millSecond}毫秒`;
  return `${hour}时 ${minute}分 ${second}秒 ${millSecond}毫秒`;
};
export const ERROR_MESSAGE = '服务端错误，请稍后重试';
// 返回图标 tpl
export const BACK_TPL =
  '<span class="flex text-blue-500 hover:text-blue-400"><svg viewBox="64 64 896 896" focusable="false" data-icon="left" width="1em" height="1em" fill="currentColor" aria-hidden="true"><path d="M724 218.3V141c0-6.7-7.7-10.4-12.9-6.3L260.3 486.8a31.86 31.86 0 000 50.3l450.8 352.1c5.3 4.1 12.9.4 12.9-6.3v-77.3c0-4.9-2.3-9.6-6.1-12.6l-360-281 360-281.1c3.8-3 6.1-7.7 6.1-12.6z"></path></svg></span>';
// 特征组SQL规范
export const FEATURE_SQL_GUIDE =
  'http://wiki.caijj.net/pages/viewpage.action?pageId=255777007';
