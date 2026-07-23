import React, { useEffect, useRef } from 'react'
import { Button } from 'antd'
import AceEditor from 'react-ace'
import 'ace-builds/src-noconflict/mode-mysql.js'
import 'ace-builds/src-noconflict/theme-xcode.js'
import 'ace-builds/src-noconflict/ext-searchbox.js'
import 'ace-builds/src-noconflict/ext-language_tools.js'

const SqlCodeMirror = (props: any) => {
  const editorInstance = useRef<any>() // 获取编辑器实例
  const { placeholder, defaultValue, onChange, completers, analysisSql, sqlValue} = props
  const complete = (editor: any) => {
    editor.completers = [
      // 自己的代码提示
      // {
      //   getCompletions: function (
      //     editor: any,
      //     session: any,
      //     pos: any,
      //     prefix: any,
      //     callback: any
      //   ) {
      //     callback(null, completers)
      //   },
      // },
      // 编辑器的代码提示
      ...editor.completers,
    ]
  }


  const paramName = '${参数名}'

  useEffect(() => {
    // !动态改变编辑器的代码提示，必须重新设置
    complete(editorInstance.current.editor)
  }, [completers])


  return (
    <>
    <AceEditor
      ref={editorInstance}
      placeholder={placeholder}
      mode="mysql"
      theme="xcode"
      name="UNIQUE_ID_OF_DIV"
      fontSize={14}
      defaultValue={defaultValue}
      value={sqlValue}
      editorProps={{
        $blockScrolling: false,
      }}
      height="300px"
      width="auto"
      onChange={onChange}
      // onPaste={onChange}
      onLoad={complete}
      showPrintMargin={false}
      showGutter={true}
      highlightActiveLine={true}
      setOptions={{
        useWorker: false,
        enableBasicAutocompletion: true,
        enableLiveAutocompletion: true,
        enableSnippets: true,
        showLineNumbers: true,
        tabSize: 2,
      }}
    />
    <div className={'staticAnalysisClassName'}>
      *请点击
      <Button type="primary" size={"small"} danger onClick={analysisSql}>解析</Button>
      完成对SQL的解析(其中
      <span style={{color: '#45a5ff'}}>{paramName}</span>
      格式的字符串会被解析为输入参数，而最外层SELECT字段会被解析为输出参数)</div>
    </>
  )
}

export default SqlCodeMirror
