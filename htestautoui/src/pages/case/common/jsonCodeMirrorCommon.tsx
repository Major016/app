import React, { useEffect, useRef } from 'react'
import { Button } from 'antd'
import AceEditor from 'react-ace'
import 'ace-builds/src-noconflict/mode-json.js'
import 'ace-builds/src-noconflict/theme-xcode.js'
import 'ace-builds/src-noconflict/ext-searchbox.js'
import 'ace-builds/src-noconflict/ext-language_tools.js'

const JsonCodeMirror = (props: any) => {
  const editorInstance = useRef<any>() // 获取编辑器实例
  const { placeholder, defaultValue, onChange, completers, jsonValue, height} = props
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
      mode="json"
      theme="xcode"
      name="UNIQUE_ID_OF_DIV"
      fontSize={14}
      defaultValue={defaultValue}
      value={jsonValue}
      editorProps={{
        $blockScrolling: false,
      }}
      height={height ? height : "300px"}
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
    </>
  )
}

export default JsonCodeMirror
