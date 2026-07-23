import React, { useEffect, useRef, useState } from 'react'
import {Divider, Tag} from 'antd'
import AceEditor from 'react-ace'
import 'ace-builds/src-noconflict/mode-json.js'
import 'ace-builds/src-noconflict/theme-xcode.js'
import 'ace-builds/src-noconflict/ext-searchbox.js'
import 'ace-builds/src-noconflict/ext-language_tools.js'

const ReqAndRespJson = (props: any) => {
  const editorInstance = useRef<any>() // 获取编辑器实例
  const { placeholder, defaultValue, onChange, completers, jsonValue, urlValue, type} = props

  const complete = (editor: any) => {
    editor.completers = [
      // 编辑器的代码提示
      // ...editor.completers,
    ]
  }

  useEffect(() => {
    // !动态改变编辑器的代码提示，必须重新设置
    complete(editorInstance.current.editor)
  }, [completers])


  return (
    <>
      <div>
        <Tag color="blue" style={{marginBottom: 10}}>{urlValue}</Tag>
      </div>
      <AceEditor
        ref={editorInstance}
        placeholder={placeholder}
        mode="json"
        theme="xcode"
        name="UNIQUE_ID_OF_DATA_JSON"
        fontSize={14}
        defaultValue={defaultValue}
        value={jsonValue}
        editorProps={{
          $blockScrolling: false,
        }}
        height="500px"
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
          readOnly: true
        }}
      />
    </>
  )
}

export default ReqAndRespJson
