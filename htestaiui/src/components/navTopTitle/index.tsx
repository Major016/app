import './index.less';

import { LeftOutlined } from '@ant-design/icons';
import { message, Spin, Tooltip } from 'antd';
import React, { useCallback, useEffect, useMemo, useState } from 'react';
import { history } from 'umi';
import {ScopedContext} from '@dataseed/amis';
import { ERRORTEXT } from '@/pages/TaskCenter/constant';

interface Item {
  label: string;
  value: string;
}

interface NavTopTitleProps {
  titleDesc?: string | React.ReactNode;
  firstTitle?: Item;
  secondTitle?: Item;
  thirdTitle?: Item;
  defaultUrl?: string;
  loading?: boolean;
  buttonList?: React.ReactNode;
  requestConfig?: {
    promiseFn: any;
    codeKey?: string;
    nameKey: string;
  };
  showToolTips?: boolean;
  showBackIcon?: boolean;
  handleClick?: Function;
  styleProps?: object;
}

const defaultItem = {
  label: '',
  value: '',
};

const NavTopTitle: React.FC<NavTopTitleProps> = (props) => {
  const {
    titleDesc = '',
    firstTitle = defaultItem,
    secondTitle = defaultItem,
    thirdTitle = defaultItem,
    defaultUrl = '',
    loading = false,
    buttonList = null,
    showToolTips = true,
    showBackIcon = true,
    requestConfig: { promiseFn, codeKey, nameKey } = {},
    handleClick,
    styleProps = {},
  } = props;

  const [remoteFirstTitle, setRemoteFirstTitle] = useState(firstTitle);
  const [remoteSecondTitle, setRemoteSecondTitle] = useState(secondTitle);
  const [titleLoading, setTitleLoading] = useState(false);

  useEffect(() => {
    if (JSON.stringify(remoteFirstTitle) === JSON.stringify(firstTitle)) {
      return;
    }
    setRemoteFirstTitle({
      ...firstTitle,
    });
  }, [firstTitle]);

  useEffect(() => {
    if (JSON.stringify(remoteSecondTitle) === JSON.stringify(secondTitle)) {
      return;
    }
    setRemoteSecondTitle({
      ...secondTitle,
    });
  }, [secondTitle]);

  const getTooltips = useMemo(() => {
    if (!remoteFirstTitle && !remoteSecondTitle) {
      return null;
    }
    return (
      <div>
        {remoteFirstTitle && (
          <div>
            {remoteFirstTitle.label
              ? `${remoteFirstTitle.label}：${remoteFirstTitle.value}`
              : remoteFirstTitle.value}
          </div>
        )}
        {remoteSecondTitle && (
          <div>
            {remoteSecondTitle.label
              ? `${remoteSecondTitle.label}：${remoteSecondTitle.value}`
              : remoteSecondTitle.value}
          </div>
        )}
      </div>
    );
  }, [remoteFirstTitle, remoteSecondTitle]);

  const getSourceInfoDetail = async (namekey: string, codekey: string) => {
    const res = await promiseFn();
    setTitleLoading(true);
    if (Number(res.code) === 10000) {
      if (codekey) {
        setRemoteFirstTitle({
          ...remoteFirstTitle,
          value: res?.data?.[codekey],
        });
      }
      setRemoteSecondTitle({
        ...remoteSecondTitle,
        value: res?.data?.[namekey],
      });
      setTitleLoading(false);
    } else {
      message.error(res?.message || ERRORTEXT);
      setTitleLoading(false);
    }
  };

  useEffect(() => {
    if (promiseFn && nameKey) {
      getSourceInfoDetail(nameKey, codeKey || '');
    }
  }, []);

  const onGoBack = useCallback(() => {
    // @ts-ignore
    if (history.length > 1) {
      // @ts-ignore
      history.goBack();
    } else {
      // const currentRoute = history.location.pathname;
      // history.push(defaultUrl,  { fromRoute: currentRoute });
      // window.location.href = defaultUrl;
      //@ts-ignore
      window._qk_openUrl(defaultUrl);
    }
  }, [defaultUrl]);

  const getSubTitle = useMemo(() => {
    const subTitleList = [];
    if (remoteSecondTitle.value) {
      subTitleList.push(
        <>
          <span className="titleSeparator">|</span>
          <span>{remoteSecondTitle.value}</span>
        </>,
      );
    }
    if (thirdTitle.value) {
      subTitleList.push(
        <>
          <span className="titleSeparator">|</span>
          <span>{thirdTitle.value}</span>
        </>,
      );
    }
    return subTitleList;
  }, [remoteSecondTitle, thirdTitle]);

  const getTitleContent = useMemo(() => {
    return (
      <div className="navContent">
        <span>{titleDesc}</span>
        <span>{remoteFirstTitle?.value}</span>
        {getSubTitle}
      </div>
    );
  }, [titleDesc, remoteFirstTitle, getSubTitle]);

  return (
    <div className="navTopTitle" style={styleProps}>
      {showBackIcon && (
        // @ts-ignore
        <LeftOutlined className="backIcon" onClick={handleClick ?? onGoBack} />
      )}
      {loading || titleLoading ? (
        <Spin />
      ) : (
        <div className="navContainer">
          {showToolTips ? (
            <Tooltip
              overlayStyle={{ maxWidth: '460px' }}
              title={getTooltips}
              placement="topLeft"
            >
              {getTitleContent}
            </Tooltip>
          ) : (
            getTitleContent
          )}
          <div className="navFooter">{buttonList}</div>
        </div>
      )}
    </div>
  );
};

export default NavTopTitle;
