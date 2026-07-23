

export const transformEnvValues = (data: any) => {
  return data.map((item: any) => {
    if (item.envValues && item.envValues.length > 0) {
      const newObj = { ...item };
      item.envValues.forEach((envObj: any) => {
        newObj[envObj.env] = envObj.value;
      });
      delete newObj.envValues;
      return newObj;
    } else {
      return item;
    }
  });
}

export const transformPassword = (data: any) => {
  return data.map((item: any) => {
    if (item?.password) {
      const newObj = {...item};
      newObj.passwordString = '******'
      return newObj;
    }
  });
}

export const replacePassword = (data: any) => {
  if (data?.passwordString === '******') {
    return {...data, password: undefined}
  } else {
    return {...data, password: data?.passwordString}
  }
}

export const replaceDevAndSitWithData = (data: any) => {
  const newObj = { ...data };
  if (newObj.DEV && newObj.SIT) {
    newObj.envValues = [
      { env: "DEV", value: newObj.DEV },
      { env: "SIT", value: newObj.SIT }
    ];
  } else if (newObj.DEV) {
    newObj.envValues = [
      { env: "DEV", value: newObj.DEV }
    ];
  } else if (newObj.SIT) {
    newObj.envValues = [
      { env: "SIT", value: newObj.SIT }
    ];
  }
  return newObj;
}

const commonConfig = {
  type: 'alert',
  showIcon: true,
};

const AMISALERT = {
  INFO: {
    // className: 'alertInfo',
    // iconClassName: 'alertInfoIcon',
    // level: 'info',
  },
  WARNING: {
    level: 'warning',
    className: 'alertWarning',
  },
  ERROR: {
    className: 'alertErrorBox',
    iconClassName: 'alertErrorIcon',
    level: 'warning',
  },
};

export const getAlert = (type: 'INFO' | 'WARNING' | 'ERROR'): object => {
  return {
    ...commonConfig,
    ...AMISALERT[type],
  };
};

export const buildDebugParam = (paramNum: any) => {
  const childrenList: any[] = [];
  if (paramNum && paramNum > 0) {
    for (let i = 1; i <= paramNum; i++) {
      childrenList.push({paramName: '参数' + i, paramValue: ''})
    }
    return childrenList;
  } else {
    return childrenList;
  }
}
