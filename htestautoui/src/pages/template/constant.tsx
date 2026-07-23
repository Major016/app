





// 执行引擎
export const ADD_ENTITY_EXEC_ENGINE_OBJ: Record<any, any> = {
  selenium: 'selenium',
  playwright: 'playwright',
  python: 'python',
}

// 脚本语言
export const ADD_ENTITY_SCRIPT_LANG_OBJ = {
  python: 'python',
  sql: 'sql',
}

// 用例-前后置动作-函数类型-枚举
export const TMPL_STEP_TYPE_ENUM = [
  {
    label: '引用关键字',
    value: 0,
  },
  // {
  //   label: '调用函数',
  //   value: 1,
  // },
  {
    label: '自定义脚本',
    value: 2,
  },
];

export const TMPL_STEP_TYPE_OBJ: Record<any, any> = {
  0: '引用关键字',
  1: '调用函数',
  2: '自定义脚本',
};

export const TMPL_ASSERT_TYPE_ENUM = [
  {
    label: '一般',
    value: 0,
  },
  {
    label: '传值',
    value: 1,
  },
  {
    label: '断言',
    value: 2,
  },
];

export const TMPL_ASSERT_TYPE_OBJ: Record<any, any> = {
  0: '一般',
  1: '传值',
  2: '断言',
};

